import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Klienti {

    public static void main(String[] args) {

        String serverIP = "10.180.71.213";
        int serverPort = 9997;

        try (
                Socket socket = new Socket(serverIP, serverPort);

                PrintWriter out =
                        new PrintWriter(socket.getOutputStream(), true);

                BufferedReader in =
                        new BufferedReader(
                                new InputStreamReader(socket.getInputStream()));

                Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("Lidhja me serverin u arrit me sukses!");

            System.out.print("Shkruani emrin dhe statusin (admin/user): ");
            String loginInfo = scanner.nextLine();

            out.println(loginInfo);

            String status = in.readLine();
            System.out.println("Serveri: " + status);

            while (true) {

                System.out.println("\n===== MENY =====");
                System.out.println("read");
                System.out.println("write");
                System.out.println("execute");
                System.out.println("exit");

                System.out.print("Shkruaj komanden: ");
                String command = scanner.nextLine();

                out.println(command);

                String response = in.readLine();
                System.out.println("Serveri: " + response);

                if (command.equalsIgnoreCase("exit")) {
                    break;
                }
            }

        } catch (IOException e) {

            System.out.println("Nuk u arrit lidhja me serverin.");
        }
    }
}
