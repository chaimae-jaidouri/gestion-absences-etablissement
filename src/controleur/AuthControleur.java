package controleur;

public class AuthControleur {

    // Identifiants du directeur (a changer)
    private static final String EMAIL = "admin@ecole.ma";
    private static final String MOT_DE_PASSE = "admin123";

    // Ne fait rien si c'est bon, lance une exception sinon
    public void connecter(String email, String motDePasse) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs");
        }
        if (!EMAIL.equalsIgnoreCase(email.trim()) || !MOT_DE_PASSE.equals(motDePasse)) {
            throw new IllegalArgumentException("E-mail ou mot de passe incorrect");
        }
    }
}

