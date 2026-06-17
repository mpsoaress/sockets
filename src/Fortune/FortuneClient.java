package Fortune;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class FortuneClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("--- Cliente Fortune Cookie ---");
        System.out.println("Comandos disponíveis:");
        System.out.println("1 - GET-FORTUNE");
        System.out.println("2 - ADD-FORTUNE <frase>");
        System.out.println("3 - UPD-FORTUNE <id> <nova_frase>");
        System.out.println("4 - LST-FORTUNE");
        System.out.println("Digite 'sair' para encerrar.\n");

        while (true) {
            System.out.print("Digite o comando completo: ");
            String command = scanner.nextLine();

            if (command.equalsIgnoreCase("sair")) {
                System.out.println("Encerrando o cliente.");
                break;
            }

            if (command.trim().isEmpty()) {
                continue;
            }

            // CHAMA O SERVIDOR
            try (
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                // Envia o comando para o servidor
                out.println(command);

                // Lê a resposta (pode conter múltiplas linhas, como no LST-FORTUNE)
                String line;
                System.out.println("\n--- Resposta do Servidor ---");
                while ((line = in.readLine()) != null) {
                    System.out.println(line);
                }
                System.out.println("----------------------------\n");

            } catch (Exception e) {
                System.err.println("Erro ao se conectar ao servidor: " + e.getMessage());
            }
        }
        
        scanner.close();
    }
}