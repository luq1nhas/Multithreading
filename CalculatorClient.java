import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class CalculatorClient {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 5000;
    private static final String DEFAULT_CLIENT_NAME = "Cliente-Manual";

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        String clientName = args.length > 2 ? args[2] : DEFAULT_CLIENT_NAME;

        try (
            Socket socket = new Socket(host, port);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            writer.println("NOME:" + clientName);
            System.out.println("Conectado ao servidor em " + host + ":" + port);
            System.out.println("Nome do cliente: " + clientName);
            System.out.println("Digite uma expressao matematica por vez.");
            System.out.println("Exemplos: 2 + 3, 10 / 2, (4 + 6) * 3");
            System.out.println("Digite 'sair' para encerrar.");

            while (true) {
                System.out.print(">>> ");
                String expression = scanner.nextLine();
                writer.println(expression);

                String response = reader.readLine();
                if (response == null) {
                    System.out.println("Servidor encerrou a conexao.");
                    break;
                }

                System.out.println(response);

                if ("sair".equalsIgnoreCase(expression.trim())) {
                    break;
                }
            }
        } catch (IOException error) {
            System.out.println("Falha ao conectar ou trocar mensagens: " + error.getMessage());
        }
    }
}
