// Import of the required libraries
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Scanner;

// Class that sets up the TCP server socket and spawns a thread for each connecting client
public class server_socket {
    // ServerSocket instance listening for incoming client connections
    private ServerSocket serverSocket;
    // TCP port number on which the server will listen
    private int PORT = 8080;
    // IP address to which the server socket will bind
    private InetAddress serverAddress;
    // Scanner used to read console input when choosing the server IP address
    private Scanner in = new Scanner(System.in);
    // Shared Dati object storing all connected clients across server threads
    private Dati dati = new Dati();

    // Constructor that starts the server immediately upon instantiation
    server_socket() {
       // Launch the server startup routine
       startServer();
    }

    // Binds the server socket to the chosen address and continuously accepts incoming clients
    private void startServer() {
        try {
            // Prompt the user to select which local IP address (or loopback) the server should bind to
            serverAddress = getServerAddress();
            // Create the ServerSocket on PORT with a backlog queue of 10, bound to serverAddress
            serverSocket = new ServerSocket(PORT, 10, serverAddress);
            // Print the IP address and port where the server is running
            System.out.println("Server partito su "+serverAddress.getHostAddress() + ":" + PORT);

            // Infinite loop to continuously wait for and accept new client connections
            while (true) {
                // Block until a client connects, then return a Socket for that client
                Socket clientSocket = serverSocket.accept();
                // Create a dedicated thread to handle communication with this client
                server_thread thread = new server_thread(clientSocket,dati);
                // Start the client handler thread
                thread.start();
            }
        } catch (Exception e) {
            // Print the error
            e.printStackTrace();
        }
    }

    // Discovers valid site-local IP addresses on this machine and lets the user choose one
    private InetAddress getServerAddress() throws SocketException {
        // Retrieve all network interfaces present on the host
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        // List to collect non-loopback, site-local IP addresses
        ArrayList<InetAddress> indirizzi = new ArrayList<>();
        // Iterate through all network interfaces
        while (interfaces.hasMoreElements()) {
            // Get the next network interface
            NetworkInterface networkInterface = interfaces.nextElement();
            // Retrieve all IP addresses assigned to this network interface
            Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
            // Iterate through all IP addresses of the current interface
            while (addresses.hasMoreElements()) {
                // Get the next IP address
                InetAddress address = addresses.nextElement();
                // Keep only addresses that are not loopback and are site-local (private LAN)
                if (!address.isLoopbackAddress() && address.isSiteLocalAddress()) {
                    // Add the qualifying address to the list
                    indirizzi.add(address);
                }
            }
        }

        // Loop until the user provides a valid selection for the server's IP address
        while(true) {
            // Prompt the user to select an address
            System.out.println("Seleziona l'indirizzo del server da utilizzare:");
            // Explain that entering 0 selects the loopback address
            System.out.println("Inserisci 0 per utilizzare l'indirizzo di loopback ");
            // Display all discovered IP addresses with 1-based numbering
            for(int i=0;i<indirizzi.size();i++) {
                // Print the index and host IP string
                System.out.println("Indirizzo "+(i+1)+" : " + indirizzi.get(i).getHostAddress());
            }
            // Read the user's choice as a string
            String s = in.nextLine();
            try {
                // Parse the input string as an integer
                int scelta = Integer.parseInt(s);
                // Check if the choice corresponds to one of the listed IP addresses
                if(scelta > 0 && scelta <= indirizzi.size()) {
                    // Return the selected InetAddress (adjusting from 1-based to 0-based index)
                    return indirizzi.get(scelta - 1);
                // Check if the user chose 0 for the loopback address
                } else if(scelta == 0){
                    // Return the loopback address (e.g., 127.0.0.1)
                    return InetAddress.getLoopbackAddress();
                } else{
                     // Inform the user that the entered number is out of range
                     System.out.println("Indirizzo selezionato non è valido. Riprova.");
                }
            } catch (NumberFormatException e) {
                // Handle non-numeric input and prompt the user to try again
                System.out.println("Input non valido. Inserisci un numero valido.");
            }
        }

    }
}
