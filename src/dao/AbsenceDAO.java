package dao;

import java.util.List;
import modele.Absence;

public interface AbsenceDAO {

    int prochainId();

    void ajouter(Absence absence);

    void supprimer(int id);

    void marquerReprise(int id, boolean repris);

    List<Absence> listerToutes();

    List<String> listerMotifs();
}