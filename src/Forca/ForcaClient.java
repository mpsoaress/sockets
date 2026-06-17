package Forca;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ForcaClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12347;

    public static void main(String[] args) {
        System.out.println("Conectando ao servidor do Jogo da Forca...");

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            String linhaServidor;
            boolean jogoAtivo = true;

            while (jogoAtivo) {
                // Loop para ler o bloco de texto enviado pelo servidor (Desenho + Palavra)
                while ((linhaServidor = in.readLine()) != null) {
                    if (linhaServidor.equals("FIM_BLOCO")) {
                        // O servidor terminou de enviar o estado atual, hora do jogador palpitar
                        System.out.print("Digite uma letra: ");
                        String palpite = scanner.nextLine();
                        out.println(palpite);
                        break; // Sai do loop de leitura para voltar a enviar dados
                    } 
                    
                    if (linhaServidor.equals("FIM_JOGO")) {
                        jogoAtivo = false;
                        break;
                    }

                    // Exibe a linha textual enviada pelo servidor (incluindo o boneco)
                    System.out.println(linhaServidor);
                }
            }

        } catch (Exception e) {
            System.err.println("Conexão encerrada ou erro no cliente: " + e.getMessage());
        }
        
        System.out.println("\nObrigado por jogar!");
    }
}