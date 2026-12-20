# Lottery

A multi-threaded lottery system in Java, built with a client–server architecture over TCP sockets. Players connect to the server, register for an hourly drawing and pick one or more lucky numbers. When the drawing takes place, everyone who picked the winning number shares the prize pool.

## How it works

1. The **server** listens on port `1338` and handles each connected client in its own thread.
2. A **client** sends a registration: name, email, drawing slot and a lucky number between 0 and 255.
3. Each registered number adds **$100** to the prize pool for that slot. A player can register several numbers for the same slot.
4. At each drawing, a winning number is drawn:
   - If there are winners, the pool is **split equally** between them.
   - If there are no winners, the pool **rolls over** to the next drawing.

## Features

- **Client–server communication** over TCP sockets
- **Multi-threading:** each client is handled in a separate thread, so many players can register at the same time
- **Thread safety:** shared data (registrations and the prize pool) is protected with `synchronized` methods to prevent race conditions
- **Scheduled drawings** using `java.util.Timer`
- **Input validation:**
  - Numbers must be between 0 and 255
  - You can't register for a drawing that has already happened
  - You can't register the same number twice for the same slot
- **Jackpot rollover** when nobody wins
- **Concurrency test** that sends 10 simultaneous registrations to verify that the server handles them correctly

## Project structure

```
Server.java               Server: accepts clients, handles registrations, runs drawings
Client.java               Console client for registering lucky numbers
DrawingRegistration.java  Data class for a player's registration (name, email, slot, numbers)
RegistrationTest.java     Concurrency test with 10 parallel clients
```

## Getting started

Requires Java 8 or later.

**1. Compile**
```bash
javac *.java
```

**2. Start the server**
```bash
java Server
```

**3. Start a client** (in a new terminal)
```bash
java Client
```
Enter your name, email, drawing slot (format `yyyy-MM-dd HH:mm`) and a lucky number.

**4. Run the concurrency test** (with the server running)
```bash
java RegistrationTest
```

## Testing mode

The server is currently set up for testing so you don't have to wait an hour to see a result:

- Drawings run every minute instead of every hour
- The winning number is fixed to `10`

To switch to real hourly drawings with a random winning number, use the commented-out code in `Server.java`:
- In `scheduleHourlyDraws()`: use the hourly `delay` and `period`
- In `drawHourlyLottery()`: roll over with `slot.plusHours(1)`
- In `lotteryDrawing()`: return `new Random().nextInt(256)`

## Request format

The client and server talk using simple comma-separated text messages:

```
name,email,yyyy-MM-dd HH:mm,number
```

Example:
```
Gustaf,gustaf@example.com,2025-06-05 14:00,42
```

## Author

- Gustaf ([@Gusnor9718](https://github.com/Gusnor9718))
