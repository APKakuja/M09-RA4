import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Client {
    public static final String DIR_ARRIBADA = System.getProperty("java.io.tmpdir");
    public static final String HOST = "localhost";
    public static final int PORT = 9999;

    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public void connect() throws IOException {
        System.out.println("Connectant a -> " + HOST + ":" + PORT);
        socket = new Socket(HOST, PORT);
        oos = new ObjectOutputStream(socket.getOutputStream());
        oos.flush();
        ois = new ObjectInputStream(socket.getInputStream());
        System.out.println("Connexió acceptada: " + socket.getRemoteSocketAddress());
    }

    public void rebreFitxers() throws IOException, ClassNotFoundException {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("Nom del fitxer a rebre ('sortir' per sortir): ");
            String nom = sc.nextLine();
            oos.writeObject(nom);
            oos.flush();
            if ("sortir".equalsIgnoreCase(nom)) {
                System.out.println("sortir...");
                break;
            }
            Object obj = ois.readObject();
            if (!(obj instanceof Fitxer)) {
                System.out.println("Missatge inesperat del servidor: " + obj);
                continue;
            }
            Fitxer f = (Fitxer) obj;
            byte[] data = f.getContingut();
            if (data == null) {
                System.out.println("Error llegint el fitxer del servidor: " + f.getNom());
                continue;
            }
            Path target = Paths.get(DIR_ARRIBADA, Paths.get(f.getNom()).getFileName().toString());
            Files.write(target, data);
            System.out.println("Fitxer rebut i guardat com: " + target.toString());
        }
        sc.close();
    }

    public void tancarConnexio() {
        try { if (ois != null) ois.close(); } catch (Exception e) {}
        try { if (oos != null) oos.close(); } catch (Exception e) {}
        try { if (socket != null) socket.close(); } catch (Exception e) {}
        System.out.println("Connexio tancada.");
    }

    public static void main(String[] args) {
        Client c = new Client();
        try {
            c.connect();
            c.rebreFitxers();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            c.tancarConnexio();
        }
    }
}
