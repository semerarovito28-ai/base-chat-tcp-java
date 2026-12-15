import java.io.PrintWriter;
import java.util.Scanner;

public class client_sender {
    private PrintWriter out;

    public client_sender(PrintWriter out) {
        this.out = out;
        send();
    }

    private void send(){
        Scanner in = new Scanner(System.in);
        while(true){
            System.out.println("Inserisci il destinatario del messaggio (o 'exit' per terminare): ");
            String username_to = in.nextLine();
            if(username_to.equalsIgnoreCase("exit")) {
                out.println("exit");
                break;
            }
            System.out.println("Inserisci il messaggio da inviare a " + username_to + " (o 'exit' per terminare): ");
            String message = in.nextLine();
            if(message.equalsIgnoreCase("exit")) {
                out.println("exit");
                break;
            }
            out.println("message;" + username_to + ";" + message);
        }
    }
}
