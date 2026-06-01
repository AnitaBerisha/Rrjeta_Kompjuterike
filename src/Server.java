import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private static final String IP_ADDRESS = "10.180.71.213";
    private static final int PORT = 9997;

    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(10);

        try (ServerSocket serverSocket =
                     new ServerSocket(PORT, 50, InetAddress.getByName(IP_ADDRESS))) {

            System.out.println("Serveri u nis ne IP: " + IP_ADDRESS +
                    " dhe Port: " + PORT);
            System.out.println("Duke pritur kerkesat...");

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("Lidhje e re nga: "
                        + clientSocket.getRemoteSocketAddress());

                executor.execute(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.out.println("Gabim ne server: " + e.getMessage());
        }
    }
}

class ClientHandler implements Runnable {

    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true)
        ) {

            String loginInfo = in.readLine();

            System.out.println("Klienti: " + loginInfo);

            boolean isAdmin =
                    loginInfo.toLowerCase().contains("admin");

            if (isAdmin) {
                out.println("STATUS: ADMIN (RWX)");
            } else {
                out.println("STATUS: USER (R)");
            }

            String command;

            while ((command = in.readLine()) != null) {

                System.out.println("Komanda: " + command);

                // EXIT
                if (command.equalsIgnoreCase("exit")) {
                    out.println("Lidhja u mbyll me sukses.");
                    break;
                }

                // READ
                else if (command.equalsIgnoreCase("read")) {

                    File file = new File("data.txt");

                    if (!file.exists()) {
                        out.println("File eshte bosh.");
                    } else {

                        StringBuilder content = new StringBuilder();

                        BufferedReader fileReader =
                                new BufferedReader(new FileReader(file));

                        String line;

                        while ((line = fileReader.readLine()) != null) {
                            content.append(line).append(" ");
                        }

                        fileReader.close();

                        out.println("READ -> " + content);
                    }
                }

                // WRITE
                else if (command.toLowerCase().startsWith("write")) {

                    if (isAdmin) {

                        String text = command.substring(5).trim();

                        FileWriter fw =
                                new FileWriter("data.txt", true);

                        fw.write(text + "\n");
                        fw.close();

                        out.println("WRITE OK -> " + text);

                    } else {
                        out.println("ERROR: Nuk keni privilegje WRITE.");
                    }
                }

                // EXECUTE
                else if (command.equalsIgnoreCase("execute")) {

                    if (isAdmin) {
                        out.println("EXECUTE OK");
                    } else {
                        out.println("ERROR: Nuk keni privilegje EXECUTE.");
                    }
                }

                // KOMANDA E PANJOHUR
                else {
                    out.println("Komande e panjohur.");
                }
            }

        } catch (IOException e) {
            System.out.println("Gabim me klientin: " + e.getMessage());
        } finally {

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
