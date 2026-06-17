package Sequencia;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class SequenciaServer {
    private static final int PORT = 12346;

    public static void main(String[] args) {
        System.out.println("Servidor de Sequências iniciado na porta " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            // O loop principal aceita um cliente de cada vez de forma sequencial
            while (true) {
                System.out.println("\nAguardando próxima conexão...");
                
                // O accept() bloqueia até que UM cliente se conecte
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
                    
                    System.out.println("Cliente conectado: " + clientSocket.getRemoteSocketAddress());
                    
                    List<Integer> numeros = new ArrayList<>();
                    String operacao = "";
                    String line;

                    // Lê a stream até detectar a situação de End of File (EOF), ou seja, line == null
                    while ((line = in.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;

                        // Se for um operador válido, guarda temporariamente
                        if (line.equals("+") || line.equals("*")) {
                            operacao = line;
                        } else {
                            try {
                                numeros.add(Integer.parseInt(line));
                            } catch (NumberFormatException e) {
                                System.out.println("Texto ignorado ou inválido: " + line);
                            }
                        }
                    }

                    // Fora do loop: o EOF foi detectado! Agora processamos o resultado.
                    System.out.println("EOF detectado. Processando dados...");
                    String resultado = calcularResultado(numeros, operacao);
                    
                    // Envia o resultado de volta para o cliente
                    out.println(resultado);
                    System.out.println("Resultado enviado: " + resultado);
                    
                } catch (Exception e) {
                    System.err.println("Erro ao tratar cliente: " + e.getMessage());
                }
                // Ao sair do bloco try interno, o clientSocket é fechado,
                // e o servidor volta para o início do while(true) esperando o PRÓXIMO cliente.
            }
        } catch (Exception e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    private static String calcularResultado(List<Integer> numeros, String operacao) {
        if (numeros.isEmpty()) {
            return "ERRO: Nenhum número foi enviado.";
        }
        if (operacao.isEmpty()) {
            return "ERRO: Nenhuma operação válida (+ ou *) foi especificada no final.";
        }

        if (operacao.equals("+")) {
            int soma = 0;
            for (int num : numeros) soma += num;
            return "RESULTADO DA SOMA: " + soma;
        } else if (operacao.equals("*")) {
            int produto = 1;
            for (int num : numeros) produto *= num;
            return "RESULTADO DA MULTIPLICAÇÃO: " + produto;
        }

        return "ERRO: Operação desconhecida.";
    }
}