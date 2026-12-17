// Import f the required library
import java.io.PrintWriter;
import java.util.Scanner;

// Class responsible for reading user messages from the keyboard and sending them to the server
public class client_sender {
    // Output stream used to send data to the server
    private PrintWriter out;

    // Constructor that stores the output stream and immediately starts the sending loop
    public client_sender(PrintWriter out) {
        // Save the PrintWriter reference 
        this.out = out;
        // Start reading and sending user messages
        send();
    }

    // Continuously prompts the user for a recipient and message, then sends them to the server
    private void send(){
        // Create a Scanner to read lines typed by the user on standard input
        Scanner in = new Scanner(System.in);
        // Infinite loop to keep sending messages until the user types "exit"
        while(true){
            // Ask the user to enter the recipient's username (or "exit" to quit)
            System.out.println("Inserisci il destinatario del messaggio (o 'exit' per terminare): ");
            // Read the recipient's username from the console
            String username_to = in.nextLine();
            // Check if the user entered "exit" 
            if(username_to.equalsIgnoreCase("exit")) {
                // Notify the server that the client is disconnecting
                out.println("exit");
                // Exit the sending loop
                break;
            }
            // Ask the user to enter the message text for the chosen recipient
            System.out.println("Inserisci il messaggio da inviare a " + username_to + " (o 'exit' per terminare): ");
            // Read the message text from the console
            String message = in.nextLine();
            // Check if the user entered "exit" as the message 
            if(message.equalsIgnoreCase("exit")) {
                // Notify the server that the client is disconnecting
                out.println("exit");
                // Exit the sending loop
                break;
            }
            // Send the message to the server using the protocol format "message;<recipient>;<text>"
            out.println("message;" + username_to + ";" + message);
        }
    }
}
