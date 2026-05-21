import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
    public static final int PORT = 9999;
    public static final String HOST = "localhost";

    private ServerSocket serverSocket;
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public Socket connect() throws IOException {
        serverSocket = new ServerSocket(PORT);
        System.out.println("Esperant connexio...");
        socket = serverSocket.accept();
        System.out.println("Connexio acceptada: " + socket.getRemoteSocketAddress());
        oos = new ObjectOutputStream(socket.getOutputStream());
        oos.flush();
        ois = new ObjectInputStream(socket.getInputStream());
        return socket;
    }

    public void enviarFitxers() throws IOException, ClassNotFoundException {
        System.out.println("Esperant el nom del fitxer del client...");
        while (true) {
            Object obj = ois.readObject();
            if (!(obj instanceof String)) {
                System.out.println("Missatge inesperat: " + obj);
                continue;
            }
            String nom = (String) obj;
            if ("sortir".equalsIgnoreCase(nom)) {
                System.out.println("Sortint...");
                break;
            }
            System.out.println("Nom del fitxer rebut del client: " + nom);
            Fitxer f = new Fitxer(nom);
            byte[] data = f.getContingut();
            if (data == null) {
                System.out.println("Error llegint el fitxer: " + nom);
            } else {
                System.out.println("Contingut del fitxer a enviar: " + data.length + " bytes");
            }
            oos.writeObject(f);
            oos.flush();
            System.out.println("Fitxer enviat al client: " + nom);
        }
    }

    public void tancarConnexio() {
        try { if (ois != null) ois.close(); } catch (Exception e) {}
        try { if (oos != null) oos.close(); } catch (Exception e) {}
        try { if (socket != null) socket.close(); } catch (Exception e) {}
        try { if (serverSocket != null) serverSocket.close(); } catch (Exception e) {}
        System.out.println("Tancant connexió amb el client.");
    }

    public static void main(String[] args) {
        Servidor s = new Servidor();
        try {
            s.connect();
            s.enviarFitxers();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            s.tancarConnexio();
        }
    }
}
