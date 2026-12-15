# Java Multi-Client CLI Chat

A console-based, multi-client messaging application built in Java using TCP Sockets and Multithreading. I developed this project during my 5th year of high school (Computer Science) to practice network programming and the use of the socket in java.

## Features

* **Multi-Client Architecture:** Handles multiple concurrent connections by spawning a dedicated thread (`server_thread`) for each connected client.
* **Thread-Safe Shared State:** Uses a centralized `Dati` class with `synchronized` methods and a `HashMap` to safely manage active users and route messages across threads without race conditions.
* **Unique Username Registration:** Validates nicknames upon connection and rejects duplicates until a unique username is chosen.
* **Asynchronous Messaging:** The client separates incoming and outgoing traffic into two parallel execution flows so users can receive messages in real time while typing.
* **Dynamic Network Interface Selection:** On startup, the server automatically detects available local IPv4 addresses and lets you choose between a LAN interface or the loopback address (`127.0.0.1`).

## Project Structure

### Server-Side
* `main.java`: Entry point that initializes and starts the server.
* `server_socket.java`: Configures the network interface, binds the `ServerSocket` on port `8080`, and listens for incoming client connections.
* `server_thread.java`: Manages the lifecycle of a single client session, handling username registration and parsing incoming commands.
* `Dati.java`: Shared resource storing connected clients (`username -> PrintWriter`) and handling message forwarding.

### Client-Side
* `client.java`: Entry point containing the target server IP address and port configuration.
* `client_start.java`: Establishes the socket connection, handles the initial login handshake, and continuously listens for incoming messages from the server.
* `client_sender.java`: Runs on a separate thread to read user input from the console and send formatted messages to the server.

## Communication Protocol

Client and server communicate over TCP using a custom semicolon-delimited (`;`) text protocol:

* **Client to Server:**
  * `<username>` — Sent during the initial registration phase.
  * `message;<recipient>;<text>` — Sends a private message to a specific user.
  * `exit` — Disconnects from the server and closes the session.
* **Server to Client:**
  * `server; <notification>` — System prompts, registration confirmations, or error alerts (e.g., user not connected).
  * `<sender>; <text>` — Delivers a private message from another connected client.

## How to Run

### Prerequisites
* Java Development Kit (JDK) installed.

### 1. Compile the Project
Open a terminal in the project directory and compile all `.java` files:
```bash
javac *.java
```

### 2. Start the Server
Run the server main class and select the desired network interface when prompted:
```bash
java main
```

### 3. Configure and Start the Client
Before running the client, make sure `serverAddress` in `client.java` matches the IP address selected on the server (e.g., `127.0.0.1` for local testing or your local LAN IP). Then launch one or more client instances in separate terminals:
```bash
java client
```

## Future Improvements

* Expose a command (e.g., `/users`) to let clients view the list of currently online users (already supported internally via `Dati.list_user()`).
* Add support for broadcast messages to all connected clients.
* Improve console output formatting so incoming messages do not overlap with the active input prompt.
