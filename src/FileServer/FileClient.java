package FileServer;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class FileClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12348;
    private static final String LOCAL_DIR = "arquivos_cliente/";

    public static void main(String[] args) {
        // Cria a pasta local do cliente para testes
        new File(LOCAL_DIR).mkdirs();

        Scanner scanner = new Scanner(System.in);

        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            BufferedReader inText = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter outText = new PrintWriter(socket.getOutputStream(), true);
            DataOutputStream outData = new DataOutputStream(socket.getOutputStream());
            DataInputStream inData = new DataInputStream(socket.getInputStream())
        ) {
            // 1. Autenticação
            String msgServidor = inText.readLine();
            if ("LOGIN_REQ".equals(msgServidor)) {
                System.out.println("--- Login no Servidor de Arquivos ---");
                System.out.print("Usuário: ");
                String user = scanner.nextLine();
                System.out.print("Senha: ");
                String pass = scanner.nextLine();

                outText.println(user);
                outText.println(pass);

                String statusAuth = inText.readLine();
                if (!"OK_AUTH".equals(statusAuth)) {
                    System.out.println("Falha no login: " + statusAuth);
                    return;
                }
                System.out.println("Autenticado com sucesso!\n");
            }

            // 2. Menu de Operações
            while (true) {
                System.out.println("Comandos: ");
                System.out.println("-> UPLOAD <nome_do_arquivo>");
                System.out.println("-> DOWNLOAD <nome_do_arquivo>");
                System.out.println("-> SAIR");
                System.out.print("Digite o comando: ");
                String comando = scanner.nextLine().trim();

                if (comando.equalsIgnoreCase("SAIR")) {
                    outText.println("SAIR");
                    break;
                }

                if (comando.toUpperCase().startsWith("UPLOAD ")) {
                    String nomeArquivo = comando.substring(7);
                    File arquivoLocal = new File(LOCAL_DIR + nomeArquivo);

                    if (!arquivoLocal.exists() || arquivoLocal.isDirectory()) {
                        System.out.println("Erro: Arquivo local não encontrado em '" + LOCAL_DIR + "'\n");
                        continue;
                    }

                    // Envia o comando textual
                    outText.println(comando);
                    // Envia o tamanho binário
                    outData.writeLong(arquivoLocal.length());

                    // Transmite os bytes do arquivo
                    try (FileInputStream fis = new FileInputStream(arquivoLocal)) {
                        byte[] buffer = new byte[4096];
                        int lidos;
                        while ((lidos = fis.read(buffer)) != -1) {
                            outData.write(buffer, 0, lidos);
                        }
                    }
                    outData.flush();

                    // Aguarda confirmação de texto do servidor
                    System.out.println(inText.readLine() + "\n");

                } else if (comando.toUpperCase().startsWith("DOWNLOAD ")) {
                    // Envia o comando textual de requisição
                    outText.println(comando);

                    // Lê o tamanho que o servidor vai enviar
                    long tamanho = inData.readLong();

                    if (tamanho == -1) {
                        // Se for -1, o servidor vai mandar uma mensagem de ERRO por texto logo em seguida
                        System.out.println(inText.readLine() + "\n");
                    } else {
                        String nomeArquivo = comando.substring(9);
                        File arquivoDestino = new File(LOCAL_DIR + nomeArquivo);

                        try (FileOutputStream fos = new FileOutputStream(arquivoDestino)) {
                            byte[] buffer = new byte[4096];
                            long bytesLidosTotal = 0;
                            int lidos;

                            while (bytesLidosTotal < tamanho && 
                                  (lidos = inData.read(buffer, 0, (int)Math.min(buffer.length, tamanho - bytesLidosTotal))) != -1) {
                                fos.write(buffer, 0, lidos);
                                bytesLidosTotal += lidos;
                            }
                        }
                        System.out.println(inText.readLine() + "\n"); // Lê o "OK: Download concluído."
                    }
                } else {
                    System.out.println("Comando inválido.\n");
                }
            }

        } catch (Exception e) {
            System.err.println("Erro no cliente: " + e.getMessage());
        }
    }
}