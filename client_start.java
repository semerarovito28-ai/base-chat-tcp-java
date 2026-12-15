import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class client_start {
    private  String serverAddress;
    private  int serverPort;
    private  Socket socket;
    private  String username;

    public client_start(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        startClient();
    }  

    private void startClient() {
        try {
            Scanner in = new Scanner(System.in);
            socket = new Socket(serverAddress, serverPort);
            System.out.println("Connesso al server " + serverAddress + ":" + serverPort);
            PrintWriter out = new PrintWriter(socket.getOutputStream(),true);
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Thread t = new Thread(() -> new client_sender(out));
            while(true){
                String message = input.readLine();
                String[] parts = message.split(";");
                System.out.println(parts[0] + ": " + parts[1]);
                if(parts[0].equalsIgnoreCase("server") && parts[1].contains("Inserisci il tuo username:")) {
                    String username = in.nextLine();
                    out.println(username);
                } else if(parts[0].equalsIgnoreCase("server") && parts[1].contains("Username registrato con successo")) {
                    System.out.println("Benvenuto " + parts[1].split(":")[1]);
                    t.start();
                    break;
                }
            }

            while(t.isAlive()) {
                String message = input.readLine();
                String[] parts = message.split(";");
                System.out.println(parts[0] + ": " + parts[1]);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
