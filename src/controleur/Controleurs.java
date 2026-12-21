
package controleur;

// Regroupe les controleurs de l'application.
public class Controleurs {

    private final AuthControleur auth;
    private final EmployeControleur employes;
    private final AbsenceControleur absences;
    private final DocumentControleur documents;

    public Controleurs(
            AuthControleur auth,
            EmployeControleur employes,
            AbsenceControleur absences,
            DocumentControleur documents) {

        this.auth = auth;
        this.employes = employes;
        this.absences = absences;
        this.documents = documents;
    }

    public AuthControleur getAuth() {
        return auth;
    }

    public EmployeControleur getEmployes() {
        return employes;
    }

    public AbsenceControleur getAbsences() {
        return absences;
    }

    public DocumentControleur getDocuments() {
        return documents;
    }
}
