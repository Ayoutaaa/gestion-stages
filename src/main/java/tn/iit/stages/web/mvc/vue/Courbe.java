package tn.iit.stages.web.mvc.vue;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** La courbe du tableau de bord : un point par mois, avec sa position dans le dessin SVG (640 x 200). */
public record Courbe(List<Point> points, List<Repere> reperes) {

    public record Point(String nom, long nombre, int x, int y, boolean actuel) {
    }

    /** Une ligne horizontale de l'échelle. */
    public record Repere(long valeur, int y) {
    }

    private static final int MOIS_AVANT = 3;
    private static final int NOMBRE_DE_MOIS = 8;
    private static final int GAUCHE = 48;
    private static final int LARGEUR = 558;
    private static final int BAS = 162;
    private static final int HAUTEUR = 116;

    /** Compte les dates par mois, de trois mois avant aujourd'hui à quatre mois après. */
    public static Courbe parMois(List<LocalDate> dates, LocalDate aujourdHui) {
        Map<YearMonth, Long> nombres = dates.stream()
                .collect(Collectors.groupingBy(YearMonth::from, Collectors.counting()));
        YearMonth actuel = YearMonth.from(aujourdHui);
        List<YearMonth> mois = new ArrayList<>();
        for (int i = 0; i < NOMBRE_DE_MOIS; i++) {
            mois.add(actuel.plusMonths(i - MOIS_AVANT));
        }
        long plusGrand = mois.stream().mapToLong(m -> nombres.getOrDefault(m, 0L)).max().orElse(0);
        // Quatre intervalles sur l'échelle, avec des nombres entiers
        long pas = Math.max(1, (plusGrand + 3) / 4);
        Function<Long, Integer> hauteur = valeur -> (int) (BAS - valeur * HAUTEUR / (pas * 4));

        List<Point> points = new ArrayList<>();
        for (int i = 0; i < NOMBRE_DE_MOIS; i++) {
            YearMonth m = mois.get(i);
            long nombre = nombres.getOrDefault(m, 0L);
            String nom = m.getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH);
            points.add(new Point(nom, nombre, GAUCHE + i * LARGEUR / (NOMBRE_DE_MOIS - 1), hauteur.apply(nombre),
                    m.equals(actuel)));
        }
        List<Repere> reperes = new ArrayList<>();
        for (long i = 0; i <= 4; i++) {
            reperes.add(new Repere(i * pas, hauteur.apply(i * pas)));
        }
        return new Courbe(points, reperes);
    }

    /** Les points de la ligne, au format SVG. */
    public String trace() {
        return points.stream().map(point -> point.x() + "," + point.y()).collect(Collectors.joining(" "));
    }

    /** La même ligne, refermée sur l'axe pour colorer la surface. */
    public String aire() {
        return GAUCHE + "," + BAS + " " + trace() + " " + (GAUCHE + LARGEUR) + "," + BAS;
    }
}
