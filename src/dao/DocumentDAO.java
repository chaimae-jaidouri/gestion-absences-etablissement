
package dao;

import java.util.List;
import modele.DocumentGenere;

public interface DocumentDAO {

    // Récupérer le prochain identifiant disponible.
    int prochainId();

    // Enregistrer un document généré.
    void ajouter(DocumentGenere document);

    // Supprimer un document de l'historique.
    void supprimer(int id);

    // Récupérer tous les documents enregistrés.
    List<DocumentGenere> listerTous();
}
