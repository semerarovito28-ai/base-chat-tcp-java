import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class server_thread extends Thread {
    private Socket clientSocket;
    private Dati dati;
    private String username;

    public server_thread(Socket clientSocket, Dati dati) {
        this.clientSocket = clientSocket;
        this.dati = dati;
    }

    @Override
    public void run() {
        try {
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(),true);
            BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            while(true) {
                while(username == null) {
                    out.println("server; Inserisci il tuo username:");
                    String response = input.readLine();
                    if(response == null || response.equalsIgnoreCase("exit")) {
                        break;
                    }
                    this.username = response;
                    if(dati.aggiungiClient(this.username, out) == -1) {
                        out.println("server; Username già in uso. Inserisci un altro username:");
                        this.username = null;
                    } else {
                        out.println("server; Username registrato con successo: " + this.username);
                    }
                }
                String response = input.readLine();
                if(response == null || response.equalsIgnoreCase("exit")) {
                    dati.removeClient(username);
                    break;
                }
                if(response.split(";")[0].equalsIgnoreCase("message")) {
                    String username_to = response.split(";")[1];
                    String message = response.split(";")[2];
                    dati.send_message(username_to, this.username, message);
                }
            }
            clientSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
