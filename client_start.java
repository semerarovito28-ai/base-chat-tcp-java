// Import of the required libraries
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

// Class that handles the connection to the server, registering the username, and receiving messages
public class client_start {
    // Server IP address or hostname
    private  String serverAddress;
    // Server TCP port number
    private  int serverPort;
    // TCP socket connected to the server
    private  Socket socket;
    // Field to hold the client's username
    private  String username;

    // Constructor that stores the server connection details and starts the client
    public client_start(String serverAddress, int serverPort) {
        // Assign the server address
        this.serverAddress = serverAddress;
        // Assign the server port
        this.serverPort = serverPort;
        // Initiate the connection and communication loop
        startClient();
    }  

    // Connects to the server, handles username registration, and listens for incoming messages
    private void startClient() {
        try {
            // Create a Scanner to read keyboard input from the user
            Scanner in = new Scanner(System.in);
            // Open a TCP connection to the server at the specified address and port
            socket = new Socket(serverAddress, serverPort);
            // Print a confirmation message showing the connected server address and port
            System.out.println("Connesso al server " + serverAddress + ":" + serverPort);
            // Create an auto-flushing PrintWriter to send messages to the server
            PrintWriter out = new PrintWriter(socket.getOutputStream(),true);
            // Create a BufferedReader to read line-based messages coming from the server
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            // Prepare a background thread that will run client_sender to handle outgoing messages, but not started yet
            Thread t = new Thread(() -> new client_sender(out));
            // Loop to handle the initial handshake and username registration with the server
            while(true){
                // Read a line sent by the server
                String message = input.readLine();
                // Split the server message using ";" as the delimiter ("sender;text")
                String[] parts = message.split(";");
                // Display the sender and message text in the console
                System.out.println(parts[0] + ": " + parts[1]);
                // Check if the server is prompting the user to enter their username
                if(parts[0].equalsIgnoreCase("server") && parts[1].contains("Inserisci il tuo username:")) {
                    // Read the username entered by the user
                    String username = in.nextLine();
                    // Send the entered username to the server
                    out.println(username);
                // Check if the server confirmed that the username was registered successfully
                } else if(parts[0].equalsIgnoreCase("server") && parts[1].contains("Username registrato con successo")) {
                    // Extract the username after ":" and print a welcome message
                    System.out.println("Benvenuto " + parts[1].split(":")[1]);
                    // Start the sender thread so the user can begin sending messages
                    t.start();
                    // Exit the registration loop and move to the main receiving loop
                    break;
                }
            }

            // Keep reading and printing incoming messages while the sender thread is still running
            while(t.isAlive()) {
                // Read the next incoming message line from the server
                String message = input.readLine();
                // The server has cloded the connection or sent a null message, exit the loop
                if (message == null) {
                    break; 
                }
                // Split the message into sender and content parts using ";"
                String[] parts = message.split(";");
                // Print the formatted message to the console
                System.out.println(parts[0] + ": " + parts[1]);
            }
        } catch (Exception e) {
            // Print the error
            e.printStackTrace();
        }
    }
}
