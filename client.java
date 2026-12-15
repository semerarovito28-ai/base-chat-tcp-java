public class client {
    private static String serverAddress = "192.168.1.93";
    private static int serverPort = 8080;


    public static void main(String[] args) {
        new client_start(serverAddress, serverPort);
    }
}
