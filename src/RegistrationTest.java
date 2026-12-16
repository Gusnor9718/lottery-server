import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegistrationTest {

    private static final int THREAD_COUNT = 10;
    private static final String HOST = "localhost";
    private static final int PORT = 1338;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[THREAD_COUNT];

        for (int i = 0; i < THREAD_COUNT; i++) {
            int number = i * 5; // Each thread gets a different lucky number

            threads[i] = new Thread(() -> {
                try (Socket socket = new Socket(HOST, PORT);
                     PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                    String message = "Joel,joel@test.com," +
                            LocalDateTime.now().plusMinutes(1).format(formatter) + 
                            "," + number;

                    out.println(message);
                    System.out.println("Server replied: " + in.readLine());

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        // Start all threads at the same time
        for (Thread t : threads) { t.start(); }

        // Wait for them all to finish
        for (Thread t : threads) { t.join(); }

        System.out.println("\n=== Test Completed ===");
    }
}