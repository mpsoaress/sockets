package FileServer;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class FileServer {
    private static final int PORT = 12348;
    private static final String BASE_DIR = "arquivos_servidor/";
    
    
    private static final Map<String, String> USUARIOS = new HashMap<>();

    static {
        USUARIOS.put("admin", "1234");
        USUARIOS.put("marcos", "marcos");
    }

    public static void main(String[] args) {
        System.out.println("Servidor de Arquivos iniciado na porta " + PORT + "...");
        
        // cria pasta
        new File(BASE_DIR).mkdirs();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                System.out.println("\nAguardando conexão...");
                Socket clientSocket = serverSocket.accept();
                System.out.println("Cliente conectado: " + clientSocket.getRemoteSocketAddress());
                
                // Processa o cliente um de cada vez
                handleClient(clientSocket);
            }
        } catch (Exception e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
            //comando e autenticacao
            BufferedReader inText = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter outText = new PrintWriter(socket.getOutputStream(), true);

            // Streams de arquivos
            DataInputStream inData = new DataInputStream(socket.getInputStream());
            DataOutputStream outData = new DataOutputStream(socket.getOutputStream())
        ) {
            //Processo de Autenticação
            outText.println("LOGIN_REQ"); 
            String user = inText.readLine();
            String password = inText.readLine();

            if (!USUARIOS.containsKey(user) || !USUARIOS.get(user).equals(password)) {
                outText.println("ERRO: Usuário ou senha inválidos.");
                return;
            }

            outText.println("OK_AUTH");
            System.out.println("Usuário '" + user + "' logado com sucesso.");

            // Cria uma pasta para o usuario
            String userDir = BASE_DIR + user + "/";
            new File(userDir).mkdirs();

            //Loop de Comandos pós-login
            String comando;
            while ((comando = inText.readLine()) != null) {
                if (comando.equalsIgnoreCase("SAIR")) {
                    break;
                }

                if (comando.startsWith("UPLOAD ")) {
                    String nomeArquivo = comando.substring(7);
                    long tamanho = inData.readLong(); // Lê o tamanho que o cliente vai enviar
                    
                    File arquivoDestino = new File(userDir + nomeArquivo);
                    try (FileOutputStream fos = new FileOutputStream(arquivoDestino)) {
                        byte[] buffer = new byte[4096];
                        long bytesLidosTotal = 0;
                        int lidos;
                        
                        // Lê exatamente a quantidade de bytes do arquivo
                        while (bytesLidosTotal < tamanho && 
                              (lidos = inData.read(buffer, 0, (int)Math.min(buffer.length, tamanho - bytesLidosTotal))) != -1) {
                            fos.write(buffer, 0, lidos);
                            bytesLidosTotal += lidos;
                        }
                    }
                    outText.println("OK: Upload concluído.");
                    System.out.println("Arquivo '" + nomeArquivo + "' recebido de " + user);

                } else if (comando.startsWith("DOWNLOAD ")) {
                    String nomeArquivo = comando.substring(9);
                    File arquivoOrigem = new File(userDir + nomeArquivo);

                    if (!arquivoOrigem.exists() || arquivoOrigem.isDirectory()) {
                        outData.writeLong(-1); // Sinaliza erro (arquivo não existe)
                        outText.println("ERRO: Arquivo não encontrado no servidor.");
                    } else {
                        outData.writeLong(arquivoOrigem.length()); // Envia o tamanho primeiro
                        
                        try (FileInputStream fis = new FileInputStream(arquivoOrigem)) {
                            byte[] buffer = new byte[4096];
                            int lidos;
                            while ((lidos = fis.read(buffer)) != -1) {
                                outData.write(buffer, 0, lidos);
                            }
                        }
                        outData.flush();
                        outText.println("OK: Download concluído.");
                    }
                } else {
                    outText.println("ERRO: Comando desconhecido.");
                }
            }

        } catch (Exception e) {
            System.err.println("Erro na sessão do cliente: " + e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.println("Conexão com o cliente encerrada.");
            } catch (IOException e) {
                System.err.println("Erro ao fechar conexão com cliente: " + e.getMessage());
            }
        }
    }
}
