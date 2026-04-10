import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.net.InetAddress;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class CalculatorServer {
    private static final String HOST = "0.0.0.0";
    private static final int PORT = 5000;
    private static final String CLIENT_NAME_PREFIX = "NOME:";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final AtomicInteger CLIENT_SEQUENCE = new AtomicInteger(0);
    private static final AtomicInteger ACTIVE_CLIENTS = new AtomicInteger(0);
    private static volatile long processingDelayMs = 0L;

    public static void main(String[] args) {
        processingDelayMs = parseProcessingDelay(args);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            log("[SERVIDOR] Escutando em " + HOST + ":" + PORT);
            log("[SERVIDOR] Para outro computador da rede, use o IP: " + discoverLocalIp() + ":" + PORT);
            log("[SERVIDOR] Atraso artificial por requisicao: " + processingDelayMs + " ms");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientNumber = CLIENT_SEQUENCE.incrementAndGet();
                Thread clientThread = new Thread(
                    () -> handleClient(clientSocket, clientNumber),
                    "client-handler-" + clientNumber
                );
                clientThread.start();
            }
        } catch (IOException error) {
            log("[ERRO] Nao foi possivel iniciar o servidor: " + error.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket, int clientNumber) {
        String defaultClientId = "Cliente-" + clientNumber + " " + clientSocket.getRemoteSocketAddress();
        String clientId = defaultClientId;

        try (
            Socket socket = clientSocket;
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String firstLine = reader.readLine();
            if (firstLine == null) {
                return;
            }

            if (firstLine.startsWith(CLIENT_NAME_PREFIX)) {
                String informedName = firstLine.substring(CLIENT_NAME_PREFIX.length()).trim();
                if (!informedName.isEmpty()) {
                    clientId = informedName + " " + clientSocket.getRemoteSocketAddress();
                }
                int activeClients = ACTIVE_CLIENTS.incrementAndGet();
                log("[NOVA CONEXAO] " + clientId + " conectado em [" + Thread.currentThread().getName() + "]. Clientes ativos: " + activeClients);
            } else {
                int activeClients = ACTIVE_CLIENTS.incrementAndGet();
                log("[NOVA CONEXAO] " + clientId + " conectado em [" + Thread.currentThread().getName() + "]. Clientes ativos: " + activeClients);
                processRequest(firstLine, clientId, writer);
            }

            String request;
            while ((request = reader.readLine()) != null) {
                String expression = request.trim();
                if ("sair".equalsIgnoreCase(expression)) {
                    String response = "Conexao encerrada.";
                    logRequest(clientId, "sair");
                    writer.println(response);
                    logResponse(clientId, response);
                    break;
                }
                processRequest(request, clientId, writer);
            }
        } catch (SocketException error) {
            log("[ERRO] " + clientId + " desconectou abruptamente: " + error.getMessage());
        } catch (IOException error) {
            log("[ERRO] Falha ao atender " + clientId + ": " + error.getMessage());
        } finally {
            int remainingClients = ACTIVE_CLIENTS.decrementAndGet();
            log("[DESCONECTADO] " + clientId + " desconectado. Clientes ativos: " + Math.max(remainingClients, 0));
        }
    }

    private static String discoverLocalIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException error) {
            return "127.0.0.1";
        }
    }

    private static void log(String message) {
        String timestamp = LocalTime.now().format(TIME_FORMAT);
        System.out.println("[" + timestamp + "] " + message);
    }

    private static long parseProcessingDelay(String[] args) {
        if (args.length == 0) {
            return 0L;
        }

        try {
            return Math.max(Long.parseLong(args[0]), 0L);
        } catch (NumberFormatException error) {
            log("[AVISO] Atraso invalido informado. Usando 0 ms.");
            return 0L;
        }
    }

    private static void applyProcessingDelay() throws InterruptedException {
        if (processingDelayMs > 0L) {
            Thread.sleep(processingDelayMs);
        }
    }

    private static void logRequest(String clientId, String expression) {
        log("[REQUISICAO] [" + Thread.currentThread().getName() + "] " + clientId + " -> " + expression);
    }

    private static void logResponse(String clientId, String response) {
        log("[RESPOSTA] [" + Thread.currentThread().getName() + "] " + clientId + " <- " + response);
    }

    private static void logProcessingStart(String clientId, String expression) {
        log("[PROCESSANDO-INICIO] [" + Thread.currentThread().getName() + "] " + clientId + " => " + expression);
    }

    private static void logProcessingEnd(String clientId, String expression, long elapsedMs) {
        log("[PROCESSANDO-FIM] [" + Thread.currentThread().getName() + "] " + clientId + " => " + expression + " em " + elapsedMs + " ms");
    }

    private static void processRequest(String request, String clientId, PrintWriter writer) {
        String expression = request.trim();
        String shownExpression = expression.isEmpty() ? "<vazia>" : expression;
        String response;

        if (expression.isEmpty()) {
            response = "ERRO: envie uma expressao.";
        } else {
            long startedAt = System.currentTimeMillis();
            logProcessingStart(clientId, shownExpression);
            try {
                applyProcessingDelay();
                double result = ExpressionEvaluator.evaluate(expression);
                response = "RESULTADO: " + ExpressionEvaluator.formatResult(result);
            } catch (IllegalArgumentException error) {
                response = "ERRO: " + error.getMessage();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                response = "ERRO: processamento interrompido.";
            }
            long elapsedMs = System.currentTimeMillis() - startedAt;
            logProcessingEnd(clientId, shownExpression, elapsedMs);
        }

        logRequest(clientId, shownExpression);
        writer.println(response);
        logResponse(clientId, response);
    }
}
