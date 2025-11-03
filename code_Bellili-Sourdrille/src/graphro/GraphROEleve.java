package graphro;

import java.io.*;
import java.util.*;

public class GraphROEleve {

    private static class Chargement {
        public GrapheListe graphe;
        public LinkedHashMap<String, Sommet> parNom;
        public LinkedHashSet<Sommet> adresses;
        public Chargement(GrapheListe g, LinkedHashMap<String, Sommet> map, LinkedHashSet<Sommet> adrs){
            this.graphe = g;
            this.parNom = map;
            this.adresses = adrs;
        }
    }

    private static Chargement chargerFichier(String chemin) throws IOException {
        List<String> lignes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lignes.add(line);
                }
            }
        }

        int nbSommets = 0;
        for (String l : lignes) {
            if (l.startsWith("V ") || l.startsWith("v ")) nbSommets++;
        }

        GrapheListe g = new GrapheListe(nbSommets);
        LinkedHashMap<String, Sommet> parNom = new LinkedHashMap<>();
        LinkedHashSet<Sommet> adresses = new LinkedHashSet<>();

        for (String l : lignes) {
            String[] p = l.split("\\s+");
            if (p[0].equalsIgnoreCase("V")) {
                String nom = p[1];
                boolean intersection = Boolean.parseBoolean(p[2]);
                Sommet s = new Sommet(nom, 0);
                g.ajouterSommet(s);
                parNom.put(nom, s);
                if (!intersection) adresses.add(s);
            }
        }

        for (String l : lignes) {
            String[] p = l.split("\\s+");
            if (p[0].equalsIgnoreCase("E")) {
                Sommet u = parNom.get(p[1]);
                Sommet v = parNom.get(p[2]);
                int w = Integer.parseInt(p[3]);
                if (u != null && v != null) {
                    g.ajouterArc(u, v, w);
                    g.ajouterArc(v, u, w);
                }
            }
        }

        return new Chargement(g, parNom, adresses);
    }

    private static void afficherChemin(String titre, List<Sommet> chemin){
        System.out.println(titre);
        if (chemin == null || chemin.isEmpty()){
            System.out.println("Aucun chemin trouvé.");
            return;
        }
        for (Sommet s : chemin){
            System.out.println("-> " + s);
        }
    }

    public static void main(String[] args) {
    String ficAvecMetro = "data/graphe.txt";
    String ficSansMetro = "data/graphe_sans_metro.txt";

    try {
        Chargement c1 = chargerFichier(ficAvecMetro);
        GrapheListe g1 = c1.graphe;
        List<Sommet> adresses = new ArrayList<>(c1.adresses);

        Sommet depart = adresses.stream()
                .filter(s -> s.toString().equalsIgnoreCase("Depot"))
                .findFirst()
                .orElse(adresses.get(0));

        VoyageurDeCommerce vdc1 = new VoyageurDeCommerce(g1, adresses);
        long t0 = System.nanoTime();
        List<Sommet> sol1 = vdc1.algoOptimise(depart, adresses);
        long t1 = System.nanoTime();

        System.out.println("[AVEC METRO]");
        System.out.println("Nombre de noeuds parcourus : " + sol1.size());
        for (int i = 0; i < sol1.size(); i++) {
            System.out.println((i+1) + ". " + sol1.get(i));
        }
        System.out.println("Elapsed time (ms): " + ((t1 - t0)/1_000_000));
        System.out.println();

        Chargement c2 = chargerFichier(ficSansMetro);
        GrapheListe g2 = c2.graphe;
        List<Sommet> adresses2 = new ArrayList<>(c2.adresses);

        Sommet depart2 = adresses2.stream()
                .filter(s -> s.toString().equalsIgnoreCase("Depot"))
                .findFirst()
                .orElse(adresses2.get(0));

        VoyageurDeCommerce vdc2 = new VoyageurDeCommerce(g2, adresses2);
        long t2 = System.nanoTime();
        List<Sommet> sol2 = vdc2.algoOptimise(depart2, adresses2);
        long t3 = System.nanoTime();

        System.out.println("[SANS METRO]");
        System.out.println("Nombre de noeuds parcourus : " + sol2.size());
        for (int i = 0; i < sol2.size(); i++) {
            System.out.println((i+1) + ". " + sol2.get(i));
        }
        System.out.println("Elapsed time (ms): " + ((t3 - t2)/1_000_000));

    } catch (Exception e){
        System.out.println("Erreur d'exécution : " + e.getMessage());
        e.printStackTrace();
    }
}

}

