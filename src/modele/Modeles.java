package modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Modeles {

    private static final List<ModeleDocument> TOUS = new ArrayList<>();

    public static final ModeleDocument CONGE =
            new ModeleDocument(
                    "CONGE",
                    "Demande de congé",
                    "Demande de congé administratif",
                    "calendar",
                    ModeleDocument.DEMANDE
            )
            .champ("motif", "Motif du congé")
            .champDate("debut", "Date de début")
            .champDate("fin", "Date de fin")
            .objet("طلب رخصة إدارية")
            .ligne("يشرفني أن أتقدم إلى سيادتكم المحترمة بهذا الطلب")
            .ligne("قصد الاستفادة من رخصة إدارية")
            .ligne("وذلك ابتداء من تاريخ {debut} إلى غاية {fin}.")
            .ligne("وذلك للأسباب التالية: {motif}.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument MALADIE =
            new ModeleDocument(
                    "MALADIE",
                    "Demande de congé maladie",
                    "Demande de congé de maladie",
                    "heart-pulse",
                    ModeleDocument.DEMANDE
            )
            .champ("medecin", "Nom du médecin")
            .champDate("dateCertificat", "Date du certificat médical")
            .champDate("debut", "Début du congé")
            .champDate("fin", "Fin du congé")
            .champ("duree", "Durée")
            .objet("طلب رخصة مرضية")
            .ligne("يشرفني أن أتقدم إلى سيادتكم المحترمة بهذا الطلب")
            .ligne("قصد الاستفادة من رخصة مرضية")
            .ligne("وذلك ابتداء من {debut} إلى غاية {fin}.")
            .ligne("لمدة {duree}.")
            .ligne("وذلك بناء على الشهادة الطبية المرفقة.")
            .ligne("تاريخ الشهادة الطبية: {dateCertificat}.")
            .ligne("الطبيب المعالج: {medecin}.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument NAISSANCE =
            new ModeleDocument(
                    "NAISSANCE",
                    "Demande de congé de naissance",
                    "Demande relative à une naissance",
                    "baby",
                    ModeleDocument.DEMANDE
            )
            .champ("nomEnfant", "Nom de l'enfant")
            .champDate("dateNaissance", "Date de naissance")
            .objet("طلب رخصة الولادة")
            .ligne("يشرفني أن أخبركم بازدياد مولودي")
            .ligne("بتاريخ {dateNaissance}.")
            .ligne("وألتمس منكم تمكيني من الرخصة المستحقة")
            .ligne("وفق القوانين والأنظمة الجاري بها العمل.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument PATERNITE =
            new ModeleDocument(
                    "PATERNITE",
                    "Demande de congé de paternité",
                    "Demande de congé de paternité",
                    "users",
                    ModeleDocument.DEMANDE
            )
            .champDate("dateNaissance", "Date de naissance de l'enfant")
            .champ("nomEnfant", "Nom de l'enfant")
            .objet("طلب رخصة الأبوة")
            .ligne("يشرفني أن أخبركم بازدياد مولودي")
            .ligne("بتاريخ {dateNaissance}.")
            .ligne("وألتمس منكم الاستفادة من رخصة الأبوة")
            .ligne("طبقا للمقتضيات القانونية الجاري بها العمل.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument MARIAGE =
            new ModeleDocument(
                    "MARIAGE",
                    "Demande de congé de mariage",
                    "Demande relative au mariage",
                    "heart",
                    ModeleDocument.DEMANDE
            )
            .champDate("dateMariage", "Date du mariage")
            .objet("طلب رخصة الزواج")
            .ligne("يشرفني أن أتقدم إلى سيادتكم بهذا الطلب")
            .ligne("قصد الاستفادة من الرخصة المخصصة للزواج")
            .ligne("وذلك بمناسبة زواجي بتاريخ {dateMariage}.")
            .ligne("وأرفق طلبي بالوثائق اللازمة عند الاقتضاء.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument ALLAITEMENT =
            new ModeleDocument(
                    "ALLAITEMENT",
                    "Demande de congé d'allaitement",
                    "Demande relative à l'allaitement",
                    "baby",
                    ModeleDocument.DEMANDE
            )
            .champDate("dateDebut", "Date de début souhaitée")
            .champ("horaire", "Horaire souhaité")
            .objet("طلب رخصة الرضاعة")
            .ligne("يشرفني أن أتقدم إلى سيادتكم بهذا الطلب")
            .ligne("قصد الاستفادة من رخصة الرضاعة")
            .ligne("ابتداء من تاريخ {dateDebut}.")
            .ligne("وفق الشروط والضوابط المعمول بها.")
            .ligne("التوقيت المطلوب: {horaire}.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument ABSENCE =
            new ModeleDocument(
                    "ABSENCE",
                    "Demande d'autorisation d'absence",
                    "Demande d'autorisation d'absence",
                    "calendar-x",
                    ModeleDocument.DEMANDE
            )
            .champ("motif", "Motif de l'absence")
            .champDate("dateAbsence", "Date de l'absence")
            .champ("duree", "Durée de l'absence")
            .objet("طلب الإذن بالتغيب")
            .ligne("يشرفني أن أتقدم إلى سيادتكم بهذا الطلب")
            .ligne("قصد الحصول على إذن بالتغيب")
            .ligne("وذلك بتاريخ {dateAbsence}.")
            .ligne("لمدة {duree}.")
            .ligne("وذلك للأسباب التالية: {motif}.")
            .salutation("وتفضلوا بقبول فائق الاحترام والتقدير.");

    public static final ModeleDocument RECU_MEDICAL =
            new ModeleDocument(
                    "RECU_MEDICAL",
                    "Réception d'un certificat médical",
                    "Enregistrement d'un certificat médical",
                    "file-text",
                    ModeleDocument.RECU
            )
            .champDate("dateCertificat", "Date du certificat médical")
            .champ("medecin", "Nom du médecin")
            .champ("duree", "Durée indiquée")
            .objet("وصل إيداع شهادة طبية")
            .ligne("يشهد هذا الوصل باستلام شهادة طبية")
            .ligne("مقدمة من طرف الموظف المعني.")
            .ligne("تاريخ الشهادة: {dateCertificat}.")
            .ligne("الطبيب المعالج: {medecin}.")
            .ligne("المدة المشار إليها: {duree}.")
            .salutation("حرر هذا الوصل للإدلاء به عند الحاجة.");

    static {
        TOUS.add(CONGE);
        TOUS.add(MALADIE);
        TOUS.add(NAISSANCE);
        TOUS.add(PATERNITE);
        TOUS.add(MARIAGE);
        TOUS.add(ALLAITEMENT);
        TOUS.add(ABSENCE);
        TOUS.add(RECU_MEDICAL);
    }

    private Modeles() {
    }

    public static List<ModeleDocument> tous() {
        return Collections.unmodifiableList(TOUS);
    }

    public static ModeleDocument parCode(String code) {
        if (code == null) {
            return null;
        }
        for (ModeleDocument modele : TOUS) {
            if (modele.getCode().equalsIgnoreCase(code.trim())) {
                return modele;
            }
        }
        return null;
    }
}