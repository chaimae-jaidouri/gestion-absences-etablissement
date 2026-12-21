package modele;

public abstract class Personne {

    private String nom;
    private String prenom;
    private String email;

    public Personne(String nom, String prenom, String email) {
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prenom est obligatoire");
        }
        this.prenom = prenom;
    }

    // L'e-mail est facultatif ; s'il est rempli, il doit contenir un @
    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            this.email = null;
            return;
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
        this.email = email.trim();
    }

    // Chaque sous-classe doit dire son role
    public abstract String getRole();

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + getRole() + ")";
    }
}
