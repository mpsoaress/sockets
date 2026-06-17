package Fortune;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FortuneServer {
    private static final int PORT = 12345;
    
    private static final List<String> fortunes = new ArrayList<>();
    private static final Random random = new Random();

    public static void main(String[] args) {
        fortunes.add("A sua paciência na adversidade trará grandes recompensas.");
        fortunes.add("Um amigo fiel é uma forte proteção.");
        fortunes.add("Grandes jornadas começam com um único passo.");

        System.out.println("Servidor de Fortunes iniciado na porta " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                // Aguarda cliente
                Socket clientSocket = serverSocket.accept();
                System.out.println("Cliente conectado: " + clientSocket.getRemoteSocketAddress());

                // Processa a requisição do cliente em uma thread separada (opcional, mas boa prática)
                handleClient(clientSocket);
            }
        } catch (Exception e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String request = in.readLine();
            if (request == null) return;

            System.out.println("Comando recebido: " + request);
            String response = processCommand(request);
            
            // Envia a resposta de volta para o cliente
            out.println(response);

        } catch (Exception e) {
            System.err.println("Erro ao processar cliente: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (Exception e) {
                // Ignora falhas no fechamento
            }
        }
    }

    private static synchronized String processCommand(String request) {
        request = request.trim();

        // 1. GET-FORTUNE
        if (request.equals("GET-FORTUNE")) {
            if (fortunes.isEmpty()) {
                return "ERRO: Nenhuma frase disponível no momento.";
            }
            int index = random.nextInt(fortunes.size());
            return "FORTUNE: " + fortunes.get(index);
        }

        // 2. LST-FORTUNE
        if (request.equals("LST-FORTUNE")) {
            if (fortunes.isEmpty()) {
                return "ERRO: Banco de dados vazio.";
            }
            StringBuilder sb = new StringBuilder("LISTA:\n");
            for (int i = 0; i < fortunes.size(); i++) {
                sb.append(i).append(" - ").append(fortunes.get(i)).append("\n");
            }
            return sb.toString().trim(); // Remove a última quebra de linha
        }

        // 3. ADD-FORTUNE <frase>
        if (request.startsWith("ADD-FORTUNE ")) {
            String newFortune = request.substring("ADD-FORTUNE ".length()).trim();
            if (newFortune.isEmpty()) {
                return "ERRO: A frase não pode ser vazia.";
            }
            fortunes.add(newFortune);
            return "OK: Frase adicionada com sucesso no índice " + (fortunes.size() - 1) + ".";
        }

        // 4. UPD-FORTUNE <id> <nova_frase>
        if (request.startsWith("UPD-FORTUNE ")) {
            try {
                // Remove o comando e divide os parâmetros por espaço
                String payload = request.substring("UPD-FORTUNE ".length()).trim();
                int firstSpace = payload.indexOf(" ");
                
                if (firstSpace == -1) {
                    return "ERRO: Sintaxe incorreta. Use: UPD-FORTUNE <id> <nova_frase>";
                }

                int index = Integer.parseInt(payload.substring(0, firstSpace));
                String updatedFortune = payload.substring(firstSpace + 1).trim();

                if (index >= 0 && index < fortunes.size()) {
                    fortunes.set(index, updatedFortune);
                    return "OK: Frase do índice " + index + " atualizada.";
                } else {
                    return "ERRO: Índice inválido.";
                }
            } catch (NumberFormatException e) {
                return "ERRO: O ID informado deve ser um número inteiro.";
            }
        }

        return "ERRO: Comando desconhecido.";
    }
}