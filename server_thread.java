// Import the required libraries
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Worker thread class that handles communication with one connected client
public class server_thread extends Thread {
    // Socket connected to this specific client
    private Socket clientSocket;
    // Shared Dati object used to register clients and route messages
    private Dati dati;
    // Username chosen by this client once registered
    private String username;

    // Constructor accepting the client's socket and the shared Dati instance
    public server_thread(Socket clientSocket, Dati dati) {
        // Store the client's socket
        this.clientSocket = clientSocket;
        // Store the reference to the shared Dati object
        this.dati = dati;
    }

    // Entry point of the thread, executed when thread.start() is called
    @Override
    public void run() {
        try {
            // Create an auto-flushing PrintWriter to send messages to this client
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(),true);
            // Create a BufferedReader to read incoming messages from this client
            BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            // Main communication loop for this client
            while(true) {
                // Repeat until the client successfully registers a unique username
                while(username == null) {
                    // Ask the client to enter a username
                    out.println("server; Inserisci il tuo username:");
                    // Wait for and read the client's response
                    String response = input.readLine();
                    // Stop if the client disconnected (null) or typed "exit"
                    if(response == null || response.equalsIgnoreCase("exit")) {
                        break;
                    }
                    // Temporarily assign the received username
                    this.username = response;
                    // Try to register the username and its PrintWriter in the shared Dati object
                    if(dati.aggiungiClient(this.username, out) == -1) {
                        // Inform the client that the username is already taken
                        out.println("server; Username già in uso. Inserisci un altro username:");
                        // Reset username to null so the registration loop asks again
                        this.username = null;
                    } else {
                        // Confirm successful registration to the client
                        out.println("server; Username registrato con successo: " + this.username);
                    }
                }
                // Wait for the next command/message line from the client
                String response = input.readLine();
                // If the client disconnected or sent "exit", remove them and exit the loop
                if(response == null || response.equalsIgnoreCase("exit")) {
                    // Remove the client's username from the connected clients map
                    dati.removeClient(username);
                    // Break out of the main communication loop
                    break;
                }
                // Check if the incoming line starts with the "message" command
                if(response.split(";")[0].equalsIgnoreCase("message")) {
                    // Extract the recipient's username (second semicolon-separated field)
                    String username_to = response.split(";")[1];
                    // Extract the message body (third semicolon-separated field)
                    String message = response.split(";")[2];
                    // Forward the message to the recipient via the shared Dati object
                    dati.send_message(username_to, this.username, message);
                }
            }
            // Close the client socket once communication ends
            clientSocket.close();
        } catch (Exception e) {
            // Print the error
            e.printStackTrace();
        }
    }
    
}
