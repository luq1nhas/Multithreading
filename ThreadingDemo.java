import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class ThreadingDemo {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 5000;
    private static final int DEFAULT_CLIENTS = 5;
    private static final long DEFAULT_SERVER_DELAY_MS = 2000L;

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        int clientCount = args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_CLIENTS;
        long serverDelayMs = args.length > 3 ? Long.parseLong(args[3]) : DEFAULT_SERVER_DELAY_MS;

        CountDownLatch readyLatch = new CountDownLatch(clientCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(clientCount);
        List<Thread> threads = new ArrayList<>();

        System.out.println("Preparando demo com " + clientCount + " clientes.");
        System.out.println("Cada cliente fara uma requisicao ao mesmo tempo.");
        System.out.println("Atraso esperado no servidor por requisicao: " + serverDelayMs + " ms");
        System.out.println("Se fosse sequencial, o total ficaria perto de " + (clientCount * serverDelayMs) + " ms");

        for (int i = 1; i <= clientCount; i++) {
            final String clientName = "Cliente-Demo-" + i;
            final String expression = i + " * " + i;
            Thread thread = new Thread(() -> runClient(host, port, clientName, expression, readyLatch, startLatch, finishLatch));
            thread.start();
            threads.add(thread);
        }

        readyLatch.await();
        long startedAt = System.currentTimeMillis();
        System.out.println("Todos os clientes estao prontos. Disparando ao mesmo tempo...");
        startLatch.countDown();
        finishLatch.await();
        long elapsedMs = System.currentTimeMillis() - startedAt;

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Tempo total observado: " + elapsedMs + " ms");
        if (elapsedMs < (clientCount * serverDelayMs) - (serverDelayMs / 2)) {
            System.out.println("Conclusao: houve atendimento concorrente com multiplas threads.");
        } else {
            System.out.println("Conclusao: o tempo ficou proximo do sequencial. Vale revisar a execucao.");
        }
    }

    private static void runClient(
        String host,
        int port,
        String clientName,
        String expression,
        CountDownLatch readyLatch,
        CountDownLatch startLatch,
        CountDownLatch finishLatch
    ) {
        try (
            Socket socket = new Socket(host, port);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            writer.println("NOME:" + clientName);
            readyLatch.countDown();
            startLatch.await();

            System.out.println("[" + clientName + "] enviando: " + expression);
            writer.println(expression);
            System.out.println("[" + clientName + "] resposta: " + reader.readLine());

            writer.println("sair");
            reader.readLine();
        } catch (Exception error) {
            System.out.println("[" + clientName + "] falha: " + error.getMessage());
        } finally {
            finishLatch.countDown();
        }
    }
}
