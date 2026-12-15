import java.io.PrintWriter;
import java.util.HashMap;


public class Dati {
    private HashMap<String, PrintWriter> client_connessi;

    public Dati() {
        client_connessi = new HashMap<>();
    }

    public synchronized int aggiungiClient(String username, PrintWriter out) {
        if(client_connessi.containsKey(username)) {
            return -1; // Username già in uso
        }
        client_connessi.put(username, out);
        return 0;
    }

    public synchronized String[] list_user(){
        return client_connessi.keySet().toArray(new String[0]);
    }

    public synchronized void send_message(String username_to, String username_from, String message) {
        if(client_connessi.containsKey(username_to)) {
            PrintWriter out = client_connessi.get(username_to);
            out.println(username_from + "; " + message);
        } else {
            PrintWriter out = client_connessi.get(username_from);
            out.println("server; L'utente " + username_to + " non è connesso.");
        }
    }

    public synchronized void removeClient(String username) {
        client_connessi.remove(username);
    }
}
