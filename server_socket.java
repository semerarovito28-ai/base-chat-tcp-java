import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Scanner;

public class server_socket {
    private ServerSocket serverSocket;
    private int PORT = 8080;
    private InetAddress serverAddress;
    private Scanner in = new Scanner(System.in);

    server_socket() {
       startServer();
    }

    private void startServer() {
        try {
            serverAddress = getServerAddress();
            serverSocket = new ServerSocket(PORT, 10, serverAddress);
            System.out.println("Server partito su "+serverAddress.getHostAddress() + ":" + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connesso (" + clientSocket.getInetAddress().getHostAddress()+ ":" + clientSocket.getPort() + ")");
                clientSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private InetAddress getServerAddress() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        ArrayList<InetAddress> indirizzi = new ArrayList<>();
        while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();
            Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress address = addresses.nextElement();
                if (!address.isLoopbackAddress() && address.isSiteLocalAddress()) {
                    indirizzi.add(address);
                }
            }
        }

        if(indirizzi.size() > 0) {
            while(true) {
                System.out.println("Seleziona l'indirizzo del server da utilizzare:");
                System.out.println("Inserisci 0 per utilizzare l'indirizzo di loopback ");
                for(int i=0;i<indirizzi.size();i++) {
                    System.out.println("Indirizzo "+(i+1)+" : " + indirizzi.get(i).getHostAddress());
                }
                String s = in.nextLine();
                try {
                    int scelta = Integer.parseInt(s);
                    if(scelta > 0 && scelta <= indirizzi.size()) {
                        return indirizzi.get(scelta - 1);
                    } else if(scelta == 0){
                        return InetAddress.getLoopbackAddress();
                    } else{
                         System.out.println("Indirizzo selezionato non è valido. Riprova.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Input non valido. Inserisci un numero valido.");
                }
            }

        } else {
            throw new SocketException("No valid server address found");
        }

    }
}
