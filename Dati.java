// Import of the required libraries
import java.io.PrintWriter;
import java.util.HashMap;


// Shared data class that manages all currently connected clients in a thread-safe way
public class Dati {
    // Map storing each connected client's username as the key and its PrintWriter as the value
    private HashMap<String, PrintWriter> client_connessi;

    // Constructor that initializes the map of connected clients
    public Dati() {
        // Create an empty HashMap to hold connected clients
        client_connessi = new HashMap<>();
    }

    // Thread-safe method to register a new client with its username and output stream
    public synchronized int aggiungiClient(String username, PrintWriter out) {
        // Check if the chosen username is already present in the map
        if(client_connessi.containsKey(username)) {
            return -1; // Return -1 if the username is already in use
        }
        // Add the username and its PrintWriter to the connected clients map
        client_connessi.put(username, out);
        // Return 0 to indicate the client was added successfully
        return 0;
    }

    // Thread-safe method that returns an array containing all currently connected usernames
    public synchronized String[] list_user(){
        // Convert the set of keys (usernames) into a String array and return it
        return client_connessi.keySet().toArray(new String[0]);
    }

    // Thread-safe method to forward a message from one user to another
    public synchronized void send_message(String username_to, String username_from, String message) {
        // Check if the recipient user is currently connected
        if(client_connessi.containsKey(username_to)) {
            // Retrieve the recipient's PrintWriter stream
            PrintWriter out = client_connessi.get(username_to);
            // Send the formatted message ("sender; message") to the recipient
            out.println(username_from + "; " + message);
        } else {
            // If the recipient is not connected, retrieve the sender's PrintWriter stream
            PrintWriter out = client_connessi.get(username_from);
            // Notify the sender that the target user is not connected
            out.println("server; L'utente " + username_to + " non è connesso.");
        }
    }

    // Thread-safe method to remove a client from the map when they disconnect
    public synchronized void removeClient(String username) {
        // Remove the entry associated with the given username from the HashMap
        client_connessi.remove(username);
    }
}
