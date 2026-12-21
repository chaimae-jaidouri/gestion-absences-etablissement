package dao;

import java.util.List;
import modele.Employe;

public interface EmployeDAO {

    int prochainId();

    void ajouter(Employe employe);

    void modifier(Employe employe);

    void supprimer(int id);

    Employe trouverParId(int id);

    List<Employe> listerTous();
}
