import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Fitxer implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nom;
    private byte[] contingut;

    public Fitxer(String nom) {
        this.nom = nom;
        this.contingut = null;
    }

    public String getNom() {
        return nom;
    }

    public byte[] getContingut() {
        if (contingut != null) return contingut;
        try {
            Path p = Paths.get(nom);
            if (!Files.exists(p)) return null;
            contingut = Files.readAllBytes(p);
            return contingut;
        } catch (IOException e) {
            return null;
        }
    }
}
