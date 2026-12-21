package dao;

import java.util.ArrayList;
import java.util.List;
import modele.Employe;

public class EmployeDAOMemoire implements EmployeDAO {

    private final List<Employe> liste = new ArrayList<>();

    @Override
    public int prochainId() {
        int max = 0;
        for (Employe e : liste) {
            if (e.getId() > max) {
                max = e.getId();
            }
        }
        return max + 1;
    }

    @Override
    public void ajouter(Employe employe) {
        if (trouverParId(employe.getId()) != null) {
            throw new IllegalArgumentException("Cet id existe deja");
        }
        liste.add(employe);
    }

    @Override
    public void modifier(Employe employe) {
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).getId() == employe.getId()) {
                liste.set(i, employe);
                return;
            }
        }
        throw new IllegalArgumentException("Employe introuvable");
    }

    @Override
    public void supprimer(int id) {
        Employe e = trouverParId(id);
        if (e == null) {
            throw new IllegalArgumentException("Employe introuvable");
        }
        liste.remove(e);
    }

    @Override
    public Employe trouverParId(int id) {
        for (Employe e : liste) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    @Override
    public List<Employe> listerTous() {
        return new ArrayList<>(liste);
    }
}
