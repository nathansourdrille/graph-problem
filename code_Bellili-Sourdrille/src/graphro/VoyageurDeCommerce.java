package graphro;

import java.util.*;

public class VoyageurDeCommerce {

    private record Trajet(int cout, List<Sommet> chemin) {}

    private final GrapheListe graphe;
    private final Set<String> adressesFixes;

    public VoyageurDeCommerce(GrapheListe graphe, Collection<Sommet> adresses) {
        this.graphe = graphe;
        this.adressesFixes = new HashSet<>();
        for (Sommet s : adresses) {
            this.adressesFixes.add(s.toString());
        }
    }

    public List<Sommet> algoOptimise(Sommet depot, List<Sommet> adresses) {
        if (depot == null || adresses == null || adresses.isEmpty()) {
            return Collections.emptyList();
        }

        List<Sommet> nonVisites = new ArrayList<>(new LinkedHashSet<>(adresses));
        if (!nonVisites.contains(depot)) nonVisites.add(0, depot);

        List<Sommet> tour = initialiserTourNearestNeighbor(nonVisites, depot);

        boolean amelioration;
        do {
            amelioration = optimiserDeuxOpt(tour);
        } while (amelioration);

        return reconstruireCheminComplet(tour, adresses);
    }

    private List<Sommet> initialiserTourNearestNeighbor(List<Sommet> sommets, Sommet depot) {
        Set<Sommet> reste = new LinkedHashSet<>(sommets);
        List<Sommet> tour = new ArrayList<>();
        Sommet courant = depot;
        tour.add(courant);
        reste.remove(courant);

        while (!reste.isEmpty()) {
            Sommet plusProche = null;
            int minCout = Integer.MAX_VALUE;
            for (Sommet cible : reste) {
                int cout = calculerCout(courant, cible, Collections.emptySet()).cout();
                if (cout < minCout) {
                    minCout = cout;
                    plusProche = cible;
                }
            }
            if (plusProche == null) break;
            tour.add(plusProche);
            reste.remove(plusProche);
            courant = plusProche;
        }

        tour.add(depot);
        return tour;
    }

    private boolean optimiserDeuxOpt(List<Sommet> tour) {
        boolean modifie = false;
        int n = tour.size();

        for (int i = 1; i < n - 2; i++) {
            for (int j = i + 1; j < n - 1; j++) {
                int coutAvant = calculerCout(tour.get(i - 1), tour.get(i), Collections.emptySet()).cout()
                              + calculerCout(tour.get(j), tour.get(j + 1), Collections.emptySet()).cout();
                int coutApres = calculerCout(tour.get(i - 1), tour.get(j), Collections.emptySet()).cout()
                              + calculerCout(tour.get(i), tour.get(j + 1), Collections.emptySet()).cout();

                if (coutApres < coutAvant) {
                    Collections.reverse(tour.subList(i, j + 1));
                    modifie = true;
                }
            }
        }

        return modifie;
    }

    private List<Sommet> reconstruireCheminComplet(List<Sommet> tour, List<Sommet> adresses) {
        Set<String> dejaVu = new HashSet<>();
        List<Sommet> cheminFinal = new ArrayList<>();

        for (int i = 0; i < tour.size() - 1; i++) {
            Sommet src = tour.get(i);
            Sommet dst = tour.get(i + 1);

            Trajet segment = calculerCout(src, dst, dejaVu);
            List<Sommet> sousChemin = segment.chemin();

            if (sousChemin == null || sousChemin.isEmpty()) continue;
            if (!cheminFinal.isEmpty()) sousChemin.remove(0);

            cheminFinal.addAll(sousChemin);

            if (adressesFixes.contains(dst.toString())) {
                dejaVu.add(dst.toString());
            }
        }

        return cheminFinal;
    }

    private Trajet calculerCout(Sommet source, Sommet cible, Set<String> interdits) {
        Map<Sommet, Integer> distance = new HashMap<>();
        Map<Sommet, Sommet> precedent = new HashMap<>();

        for (Sommet s : graphe.sommets()) distance.put(s, Integer.MAX_VALUE);
        distance.put(source, 0);

        PriorityQueue<Sommet> file = new PriorityQueue<>(Comparator.comparingInt(distance::get));
        file.add(source);

        while (!file.isEmpty()) {
            Sommet courant = file.poll();
            if (courant.equals(cible)) break;

            for (Arc arc : graphe.voisins(courant)) {
                Sommet voisin = arc.destination();

                if (adressesFixes.contains(voisin.toString())
                        && interdits.contains(voisin.toString())
                        && !voisin.equals(cible)) continue;

                int coutTemp = distance.get(courant) + arc.valeur();
                if (coutTemp < distance.get(voisin)) {
                    distance.put(voisin, coutTemp);
                    precedent.put(voisin, courant);
                    file.remove(voisin);
                    file.add(voisin);
                }
            }
        }

        if (distance.get(cible) == Integer.MAX_VALUE) {
            return new Trajet(Integer.MAX_VALUE, Collections.emptyList());
        }

        LinkedList<Sommet> chemin = new LinkedList<>();
        Sommet actuel = cible;
        while (actuel != null) {
            chemin.addFirst(actuel);
            actuel = precedent.get(actuel);
        }

        return new Trajet(distance.get(cible), chemin);
    }
}

