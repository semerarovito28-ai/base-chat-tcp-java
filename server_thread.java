import java.net.ServerSocket;
import java.net.Socket;

public class server_thread extends Thread {
    private Socket clientSocket;
    private ServerSocket serverSocket;

    public server_thread(Socket clientSocket, ServerSocket serverSocket) {
        this.clientSocket = clientSocket;
        this.serverSocket = serverSocket;
    }

    @Override
    public void run() {
        try {
            System.out.println("Client connesso (" + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort() + ")");
            clientSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
