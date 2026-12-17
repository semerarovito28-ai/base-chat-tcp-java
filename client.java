// Client entry-point class containing server connection settings
public class client {
    // IP address of the server to connect to
    private static String serverAddress = "192.168.1.93";
    // TCP port number on which the server is listening
    private static int serverPort = 8080;


    // Main method executed when starting the client application
    public static void main(String[] args) {
        // Create a new client_start instance to connect to the specified server address and port
        new client_start(serverAddress, serverPort);
    }
}
