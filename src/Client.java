import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 1338);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter your name: ");
            String name = scanner.nextLine();

            System.out.print("Enter your email: ");
            String email = scanner.nextLine();

            System.out.print("Enter drawing slot (yyyy-MM-dd HH:mm): ");
            String slot = scanner.nextLine();

            boolean moreNumbers = true;
            while (moreNumbers) {
                System.out.print("Enter a lucky number (0-255): ");
                String number = scanner.nextLine();

                String request = name + "," + email + "," + slot + "," + number;
                out.println(request);

                String reply = in.readLine();
                System.out.println("Server replied: " + reply);

                System.out.print("Do you want to register another number for this slot? (y/n): ");
                String answer = scanner.nextLine().trim().toLowerCase();
                if (!answer.equals("y")) {
                    moreNumbers = false;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}