import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;

public class Server {

    private static List<DrawingRegistration> registrations = new ArrayList<>();
    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static Map<LocalDateTime, Integer> moneyPool = new HashMap<>();
    private static Timer timer = new Timer(true);
    private static Set<LocalDateTime> activeSlots = new HashSet<>();


    public static void main(String[] args) {
        
        
        scheduleHourlyDraws();
    
        try (ServerSocket serverSocket = new ServerSocket(1338)) {
            System.out.println("Drawing Server running on port 1338...");
    
            // --- TEST: manually trigger a draw immediately ---
            LocalDateTime testSlot = LocalDateTime.now().withSecond(0).withNano(0);
            drawHourlyLottery(testSlot);
    
            // --- Normal server loop ---
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    

    private static void scheduleHourlyDraws() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextHour = now.plusHours(1).withMinute(0).withSecond(0).withNano(0);

        //long delay = java.time.Duration.between(now, nextHour).toMillis();
        //long period = 60 * 60 * 1000; // 1 hour

        //for testing
        long delay = 1000;          // 1 second before first execution
        long period =  1000;

        timer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                // For testing
                LocalDateTime drawSlot = LocalDateTime.now().withSecond(0).withNano(0);
                
                // if there are no registraions we dont do anything.
                if (!registrations.isEmpty()) {
                    drawHourlyLottery(drawSlot);
                }
                
                

                //LocalDateTime drawSlot = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
               // drawHourlyLottery(drawSlot);
               
            }
        }, delay, period);
       
        System.out.println("First hourly draw scheduled at: " + nextHour.format(formatter));
    }

    private static synchronized void drawHourlyLottery(LocalDateTime slot) {
        int winningNumber = lotteryDrawing();
        System.out.println("[" + slot.format(formatter) + "] Winning number: " + winningNumber);
    
        // Get all users registered for this slot
        List<DrawingRegistration> winners = new ArrayList<>();
        for (DrawingRegistration reg : registrations) {
            if (reg.getDrawingSlot().equals(slot) && reg.getLuckyNumbers().contains(winningNumber)) {
                winners.add(reg);
            }
        }
    
        int slotMoney = moneyPool.getOrDefault(slot, 0);
    
        if (winners.isEmpty()) {
            System.out.println("No winners for slot " + slot.format(formatter));
    
            // Roll over money to next slot (create new if needed)
            //LocalDateTime nextSlot = slot.plusHours(1);
            LocalDateTime nextSlot = slot.plusMinutes(1);
            moneyPool.put(nextSlot, moneyPool.getOrDefault(nextSlot, 0) + slotMoney);
            moneyPool.remove(slot);
            if (slotMoney != 0) {
                System.out.println("Money $" + slotMoney + " rolled over to slot " + nextSlot.format(formatter));
            }
            
        } else {
            int payout = slotMoney / winners.size();
            System.out.println("Winners for slot " + slot.format(formatter) + " (each wins $" + payout + "):");
    
            for (DrawingRegistration w : winners) {
                System.out.println(" - " + w.getFirstName() + " (" + w.getEmail() + ")");
            }
    
            // Clear the money for this slot after payout
            moneyPool.remove(slot);
        }
    }
    

    

    public static synchronized void addToMoneyPool(LocalDateTime slot, int money) {
        moneyPool.put(slot, moneyPool.getOrDefault(slot, 0) + money);

        System.out.println("=== Money Pool ===");
        moneyPool.entrySet().forEach(e ->
            System.out.println("Slot: " + e.getKey().format(formatter) + " -> $" + e.getValue())
        );
    }

    private static int lotteryDrawing() {
        return 10;//new Random().nextInt(256);
    }

    private static void handleClient(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String request;
            while ((request = in.readLine()) != null) {
                System.out.println("This is what request looks like ------"+request);
                Object[] parsed = parseRequest(request);
                DrawingRegistration reg = (DrawingRegistration) parsed[0];
                int number = (int) parsed[1];
                String reply = register(reg, number);
                out.println(reply);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Object[] parseRequest(String request) {
        String[] parts = request.split(",");
        String name = parts[0];
        String email = parts[1];
        LocalDateTime slot = LocalDateTime.parse(parts[2], formatter);
        int number = Integer.parseInt(parts[3]);

        DrawingRegistration reg = new DrawingRegistration(name, email, slot);
        return new Object[]{reg, number};
    }

    public void addWinnerList(){
        
    }

    public static synchronized String register(DrawingRegistration newReg, int number) {

        if (number < 0 || number > 255) {
            return "Error: Lottery number must be between 0-255";
        }

        if (newReg.getDrawingSlot().isBefore(LocalDateTime.now())) {
            return "Error: Cannot register for a past drawing";
        }

        for (DrawingRegistration r : registrations) {
            if (r.getEmail().equals(newReg.getEmail()) &&
                r.getDrawingSlot().equals(newReg.getDrawingSlot())) {

                if (r.getLuckyNumbers().contains(number)) {
                    return "Error: You already registered this number!";
                }

                r.addLuckyNumber(number);
                System.out.println(r);
                addToMoneyPool(r.getDrawingSlot(), 100);
                return "Success: Added another number!";
            }
        }

        newReg.addLuckyNumber(number);
        registrations.add(newReg);
        addToMoneyPool(newReg.getDrawingSlot(), 100);
        System.out.println(newReg);

        return "Success: Registration created!";
    }
}