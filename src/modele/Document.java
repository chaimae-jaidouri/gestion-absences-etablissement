package modele;

import java.time.LocalDate;

public class Document {

    private String titre;
    private String type;
    private LocalDate date;

    public Document(String titre, String type, LocalDate date) {
        setTitre(titre);
        setType(type);
        setDate(date);
    }

    public String getTitre() {
        return titre;
    }

    public String getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        this.titre = titre;
    }

    public void setType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Le type est obligatoire");
        }
        this.type = type;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("La date est obligatoire");
        }
        this.date = date;
    }

    @Override
    public String toString() {
        return titre + " (" + type + ", " + date + ")";
    }
}
