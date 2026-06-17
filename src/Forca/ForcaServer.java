package Forca;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class ForcaServer {
    private static final int PORT = 12347;
    private static final int MAX_ERROS = 6;
    private static final Random random = new Random();

    // Base de dados com várias palavras
    private static final String[] BANCO_DE_PALAVRAS = {
        "DESENVOLVIMENTO",
        "JAVA",
        "SOCKETS",
        "PROGRAMACAO",
        "COMPUTADOR",
        "INTERNET",
        "SERVIDOR",
        "CLIENTE",
        "SISTEMAS",
        "ALGORITMO"
    };

    public static void main(String[] args) {
        System.out.println("Servidor do Jogo da Forca iniciado na porta " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                System.out.println("\nAguardando jogador...");
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    System.out.println("Jogador conectado de: " + clientSocket.getRemoteSocketAddress());
                    
                    // SORTEIO DA PALAVRA: Escolhe um índice aleatório do vetor
                    String palavraSorteada = BANCO_DE_PALAVRAS[random.nextInt(BANCO_DE_PALAVRAS.length)];
                    System.out.println("Palavra sorteada para esta partida: " + palavraSorteada);

                    // Passa a palavra sorteada como parâmetro para a partida
                    jogar(in, out, palavraSorteada);

                } catch (Exception e) {
                    System.err.println("Erro durante a partida: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    // Agora o método receber a palavraSecreta dinamicamente
    private static void jogar(BufferedReader in, PrintWriter out, String palavraSecreta) throws Exception {
        Set<Character> letrasAcertadas = new HashSet<>();
        Set<Character> letrasTentadas = new HashSet<>();
        int erros = 0;

        // Mensagem inicial: Envia o tamanho da palavra e o desenho inicial
        out.println("BEM-VINDO AO JOGO DA FORCA REMOTO!");
        out.println("A palavra secreta tem " + palavraSecreta.length() + " letras.");
        out.println(desenharForca(erros));
        out.println(exibirPalavraMascarada(palavraSecreta, letrasAcertadas));
        out.println("FIM_BLOCO"); 

        String linha;
        while ((linha = in.readLine()) != null) {
            linha = linha.trim().toUpperCase();
            if (linha.isEmpty()) continue;

            char palpite = linha.charAt(0);

            if (!Character.isLetter(palpite)) {
                out.println("Por favor, digite apenas letras!");
                enviarEstadoAtual(out, erros, palavraSecreta, letrasAcertadas);
                continue;
            }

            if (letrasTentadas.contains(palpite)) {
                out.println("Você já tentou a letra '" + palpite + "'. Tente outra!");
                enviarEstadoAtual(out, erros, palavraSecreta, letrasAcertadas);
                continue;
            }

            letrasTentadas.add(palpite);

            if (palavraSecreta.indexOf(palpite) >= 0) {
                letrasAcertadas.add(palpite);
                out.println("Boa! A letra '" + palpite + "' está na palavra.");
            } else {
                erros++;
                out.println("Ops! A letra '" + palpite + "' NÃO está na palavra.");
            }

            if (erros >= MAX_ERROS) {
                out.println(desenharForca(erros));
                out.println("GAME OVER! Você foi enforcado. A palavra era: " + palavraSecreta);
                out.println("FIM_JOGO");
                break;
            }

            if (verificarVitoria(palavraSecreta, letrasAcertadas)) {
                out.println(exibirPalavraMascarada(palavraSecreta, letrasAcertadas));
                out.println("PARABÉNS! Você adivinhou a palavra: " + palavraSecreta);
                out.println("FIM_JOGO");
                break;
            }

            enviarEstadoAtual(out, erros, palavraSecreta, letrasAcertadas);
        }
    }

    private static void enviarEstadoAtual(PrintWriter out, int erros, String palavraSecreta, Set<Character> letrasAcertadas) {
        out.println(desenharForca(erros));
        out.println(exibirPalavraMascarada(palavraSecreta, letrasAcertadas));
        out.println("FIM_BLOCO");
    }

    private static String exibirPalavraMascarada(String palavraSecreta, Set<Character> letrasAcertadas) {
        StringBuilder sb = new StringBuilder("Palavra: ");
        for (char c : palavraSecreta.toCharArray()) {
            if (letrasAcertadas.contains(c)) {
                sb.append(c).append(" ");
            } else {
                sb.append("_ ");
            }
        }
        return sb.toString();
    }

    private static boolean verificarVitoria(String palavraSecreta, Set<Character> letrasAcertadas) {
        for (char c : palavraSecreta.toCharArray()) {
            if (!letrasAcertadas.contains(c)) {
                return false;
            }
        }
        return true;
    }

    private static String desenharForca(int erros) {
        String cabeca = (erros >= 1) ? "O" : " ";
        String tronco = (erros >= 2) ? "|" : " ";
        String bracoE = (erros >= 3) ? "/" : " ";
        String bracoD = (erros >= 4) ? "\\" : " ";
        String pernaE = (erros >= 5) ? "/" : " ";
        String pernaD = (erros >= 6) ? "\\" : " ";

        String linhaCorpo = bracoE + tronco + bracoD;
        String linhaPernas = pernaE + " " + pernaD;

        return "  +---+\n" +
               "  |   |\n" +
               "  " + cabeca + "   |\n" +
               " " + linhaCorpo + "  |\n" +
               " " + linhaPernas + "  |\n" +
               "     =======";
    }
}