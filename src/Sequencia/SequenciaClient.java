package Sequencia;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class SequenciaClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12346;

    public static void main(String[] args) {
        System.out.println("--- Cliente de Sequência Numérica ---");
        
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor.");
            System.out.println("Insira os números inteiros um por um (pressione Enter após cada um).");
            System.out.println("Para encerrar e calcular, digite a operação (+ ou *):\n");

            while (true) {
                System.out.print("Entrada: ");
                String entrada = scanner.nextLine().trim();

                if (entrada.isEmpty()) continue;

                // Envia a linha digitada para o servidor (seja número ou operador)
                out.println(entrada);

                // Se for um operador, encerra o envio de dados
                if (entrada.equals("+") || entrada.equals("*")) {
                    System.out.println("\nOperação informada. Fechando fluxo de saída (Enviando EOF)...");
                    
                    // CRUCIAL: Envia o sinal de End of File (EOF) para o servidor
                    // Isso avisa ao servidor que não enviaremos mais nada, mas mantém o canal de entrada aberto para ler a resposta.
                    socket.shutdownOutput();
                    break;
                }
            }

            // Agora o cliente aguarda a resposta que o servidor processará após o EOF
            String resposta = in.readLine();
            System.out.println("Resposta do Servidor: " + resposta);

        } catch (Exception e) {
            System.err.println("Erro no cliente: " + e.getMessage());
        }
        
        System.out.println("Conexão encerrada.");
    }
}