package graphro;

import java.util.*;

public class VoyageurDuCommerce {

    private GrapheListe graphe;
    private GrapheListe grapheComplet;

    public VoyageurDuCommerce(GrapheListe graphe) {
        this.graphe = graphe;
    }

    public List<Sommet> algoOptimisation(Sommet depot) {
        // Phase d'initialisation : Nearest Neighbor
        List<Sommet> adresses = extrairePointsLivraison(depot);
        construireGrapheComplet(adresses);

        Set<Sommet> nonVisite = new HashSet<>(adresses);
        List<Sommet> tour = new ArrayList<>();
        Sommet courant = depot;
        tour.add(courant);
        nonVisite.remove(courant);

        while (!nonVisite.isEmpty()) {
            Sommet prochain = null;
            int coutMin = Integer.MAX_VALUE;

            for (Sommet s : nonVisite) {
                int cout = grapheComplet.getCoutArc(courant, s);
                if (cout < coutMin) {
                    coutMin = cout;
                    prochain = s;
                }
            }

            tour.add(prochain);
            nonVisite.remove(prochain);
            courant = prochain;
        }

        tour.add(depot); // retour au dépôt

        // Phase d'optimisation : 2-opt
        boolean amelioration;
        do {
            amelioration = false;
            int tailleTour = tour.size();

            for (int i = 1; i < tailleTour - 2; i++) {
                for (int j = i + 1; j < tailleTour - 1; j++) {
                    List<Sommet> nouveauTour = deuxOptSwap(tour, i, j);
                    if (calculerCoutTour(nouveauTour) < calculerCoutTour(tour)) {
                        tour = nouveauTour;
                        amelioration = true;
                    }
                }
            }
        } while (amelioration);

        return reconstruireCheminComplet(tour);
    }


    private List<Sommet> extrairePointsLivraison(Sommet depot) {
        List<Sommet> points = new ArrayList<>();
        for (Sommet s : graphe.sommets()) {
            if (!s.estIntersection()) points.add(s);
        }
        points.remove(depot);
        points.add(0, depot);
        return points;
    }

    private void construireGrapheComplet(List<Sommet> points) {
        grapheComplet = new GrapheListe();
        for (Sommet s1 : points) {
            for (Sommet s2 : points) {
                if (!s1.equals(s2)) {
                    ResultatChemin res = graphe.plusCourtChemin(s1, s2);
                    grapheComplet.ajouterArc(s1, s2, res.getCout());
                }
            }
        }
    }

    private List<Sommet> deuxOptSwap(List<Sommet> tour, int i, int j) {
        List<Sommet> nouveauTour = new ArrayList<>(tour.subList(0, i));
        List<Sommet> sousListe = new ArrayList<>(tour.subList(i, j + 1));
        Collections.reverse(sousListe);
        nouveauTour.addAll(sousListe);
        nouveauTour.addAll(tour.subList(j + 1, tour.size()));
        return nouveauTour;
    }

    private int calculerCoutTour(List<Sommet> tour) {
        int total = 0;
        for (int k = 0; k < tour.size() - 1; k++) {
            int cout = grapheComplet.getCoutArc(tour.get(k), tour.get(k + 1));
            if (cout == Integer.MAX_VALUE) return Integer.MAX_VALUE;
            total += cout;
        }
        return total;
    }

    private List<Sommet> reconstruireCheminComplet(List<Sommet> tour) {
        List<Sommet> chemin = new ArrayList<>();
        for (int i = 0; i < tour.size() - 1; i++) {
            ResultatChemin res = graphe.plusCourtChemin(tour.get(i), tour.get(i + 1));
            List<Sommet> sousChemin = res.getChemin();
            if (sousChemin == null)
                throw new IllegalStateException("Pas de chemin entre " + tour.get(i).nom + " et " + tour.get(i + 1).nom);
            for (Sommet s : sousChemin) {
                if (!chemin.isEmpty() && s.equals(chemin.get(chemin.size() - 1))) continue;
                chemin.add(s);
            }
        }
        return chemin;
    }
}

