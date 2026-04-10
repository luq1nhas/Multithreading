import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ClientSimulator {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 5000;
    private static final long DEFAULT_DELAY_MS = 500L;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        long delayMs = args.length > 2 ? Long.parseLong(args[2]) : DEFAULT_DELAY_MS;

        Map<String, List<String>> scenarios = new LinkedHashMap<>();
        scenarios.put("Cliente-1", List.of("2 + 3", "10 / 2", "sair"));
        scenarios.put("Cliente-2", List.of("(4 + 6) * 3", "8 / 0", "sair"));
        scenarios.put("Cliente-3", List.of("2 ** 5", "10 % 3", "sair"));
        scenarios.put("Cliente-4", List.of("7 - 9", "", "3 + 11", "sair"));
        scenarios.put("Cliente-5", List.of("20 // 3", "(8 + 2) / 5", "sair"));

        System.out.println("Simulando " + scenarios.size() + " clientes em paralelo contra " + host + ":" + port);

        try (ExecutorService executor = Executors.newFixedThreadPool(scenarios.size())) {
            for (Map.Entry<String, List<String>> entry : scenarios.entrySet()) {
                executor.submit(() -> runClient(entry.getKey(), host, port, delayMs, entry.getValue()));
            }
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            System.out.println("Simulacao interrompida.");
        }

        System.out.println("Simulacao finalizada.");
    }

    private static void runClient(String clientName, String host, int port, long delayMs, List<String> expressions) {
        try (
            Socket socket = new Socket(host, port);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            writer.println("NOME:" + clientName);
            log(clientName, "conectado em " + host + ":" + port);

            for (String expression : expressions) {
                String shownExpression = expression.isEmpty() ? "<vazia>" : expression;
                log(clientName, "enviando: " + shownExpression);
                writer.println(expression);

                String response = reader.readLine();
                log(clientName, "resposta: " + response);

                Thread.sleep(delayMs);
            }

            log(clientName, "desconectado");
        } catch (IOException error) {
            log(clientName, "falha: " + error.getMessage());
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            log(clientName, "interrompido");
        }
    }

    private static void log(String clientName, String message) {
        System.out.println("[" + clientName + "] " + message);
    }
}
