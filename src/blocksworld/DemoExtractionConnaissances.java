package blocksworld;

import datamining.*;
import modelling.BooleanVariable;
import bwgeneratordemo.Demo;
import java.util.*;

/**
 * Exercice 12 : Extraction de connaissances dans le monde des blocs
 * Génère une base de données d'états aléatoires et extrait des motifs 
 * fréquents et des règles d'association
*/

public class DemoExtractionConnaissances
{
    
    public static void main(String[] args) 
    {
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("    EXERCICE 12 : EXTRACTION DE CONNAISSANCES");
        System.out.println("    Monde des Blocs - Motifs et Règles d'Association");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        
        // Configuration selon les indications du sujet
        int numBlocs = Demo.NB_BLOCKS;  // Utiliser les constantes de Demo
        int numPiles = Demo.NB_STACKS;
        int numInstances = 10000;
        float minFrequency = 2.0f / 3.0f;  // 2/3
        float minConfidence = 95.0f / 100.0f;  // 95/100
        
        System.out.println(" CONFIGURATION:");
        System.out.println("   • Blocs: " + numBlocs);
        System.out.println("   • Piles: " + numPiles);
        System.out.println("   • Instances: " + numInstances);
        System.out.println("   • Fréquence minimale: " + String.format("%.2f%%", minFrequency * 100));
        System.out.println("   • Confiance minimale: " + String.format("%.2f%%", minConfidence * 100));
        System.out.println();
        
        // 1. Créer les variables booléennes
        System.out.println("CRÉATION DES VARIABLES BOOLÉENNES...");
        BlocksWorldBooleanVariables bwVariables = new BlocksWorldBooleanVariables(numBlocs, numPiles);
        bwVariables.afficherResume();
        System.out.println();
        
        // 2. Créer la base de données et générer les instances
        System.out.println(" GÉNÉRATION DE LA BASE DE DONNÉES...");
        BooleanDatabase database = new BooleanDatabase(bwVariables.getVariables());
        Random random = new Random(42); // Graine fixe pour reproductibilité
        
        long debutGeneration = System.currentTimeMillis();
        
        for (int i = 0; i < numInstances; i++) {
            // Générer un état aléatoire avec la bibliothèque bwgenerator
            List<List<Integer>> state = Demo.getState(random);
            
            // Convertir l'état en instance booléenne
            Set<BooleanVariable> instance = bwVariables.stateToInstance(state);
            
            // Ajouter à la base de données
            database.add(instance);
            
            // Afficher la progression
            if ((i + 1) % 2000 == 0) {
                System.out.println("  " + (i + 1) + " instances générées...");
            }
        }
        
        long finGeneration = System.currentTimeMillis();
        System.out.println("    Base de données créée avec succès!");
        System.out.println("   Temps: " + (finGeneration - debutGeneration) + "ms");
        System.out.println();
        
        // 3. Extraction de motifs fréquents
        System.out.println(" EXTRACTION DE MOTIFS FRÉQUENTS (Algorithme Apriori)...");
        Apriori apriori = new Apriori(database);
        
        long debutApriori = System.currentTimeMillis();
        Set<Itemset> motifsFrequents = apriori.extract(minFrequency);
        long finApriori = System.currentTimeMillis();
        
        System.out.println("   Extraction terminée!");
        System.out.println("   Temps: " + (finApriori - debutApriori) + "ms");
        System.out.println("   Motifs fréquents trouvés: " + motifsFrequents.size());
        System.out.println();
        
        // Afficher les motifs par taille
        afficherMotifsParTaille(motifsFrequents);
        
        // Afficher les 10 motifs les plus fréquents
        System.out.println("\n TOP 10 DES MOTIFS LES PLUS FRÉQUENTS:");
        afficherTopMotifs(motifsFrequents, 10);
        
        // 4. Extraction de règles d'association
        System.out.println("\n  EXTRACTION DE RÈGLES D'ASSOCIATION...");
        BruteForceAssociationRuleMiner ruleMiner = new BruteForceAssociationRuleMiner(database);
        
        long debutRegles = System.currentTimeMillis();
        Set<AssociationRule> regles = ruleMiner.extract(minFrequency, minConfidence);
        long finRegles = System.currentTimeMillis();
        
        System.out.println("   Extraction terminée!");
        System.out.println("   Temps: " + (finRegles - debutRegles) + "ms");
        System.out.println("   Règles d'association trouvées: " + regles.size());
        System.out.println();
        
        // Afficher les règles par taille de prémisse
        afficherReglesParTaille(regles);
        
        // Afficher les 15 règles les plus confiantes
        System.out.println("\n TOP 15 DES RÈGLES LES PLUS CONFIANTES:");
        afficherTopRegles(regles, 15);
        
        // 5. Analyse et interprétation
        System.out.println("\n ANALYSE DES RÉSULTATS:");
        analyserResultats(motifsFrequents, regles, numBlocs, numPiles);
        
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("             Extraction de connaissances terminée!");
        System.out.println("═══════════════════════════════════════════════════════════");
    }
    
    /**
     * Affiche les motifs regroupés par taille
    */
    private static void afficherMotifsParTaille(Set<Itemset> motifs) {
        Map<Integer, List<Itemset>> parTaille = new TreeMap<>();
        
        for (Itemset itemset : motifs) {
            int taille = itemset.getItems().size();
            parTaille.computeIfAbsent(taille, k -> new ArrayList<>()).add(itemset);
        }
        
        System.out.println(" RÉPARTITION DES MOTIFS PAR TAILLE:");
        for (Map.Entry<Integer, List<Itemset>> entry : parTaille.entrySet()) {
            System.out.println("   • Taille " + entry.getKey() + ": " + 
                             entry.getValue().size() + " motifs");
        }
    }
    
    /**
     * Affiche les top N motifs les plus fréquents
     */
    private static void afficherTopMotifs(Set<Itemset> motifs, int topN) {
        List<Itemset> liste = new ArrayList<>(motifs);
        liste.sort((a, b) -> Float.compare(b.getFrequency(), a.getFrequency()));
        
        int count = 0;
        for (Itemset itemset : liste) {
            if (count >= topN) break;
            
            System.out.println("\n   " + (count + 1) + ". Fréquence: " + 
                             String.format("%.2f%%", itemset.getFrequency() * 100));
            System.out.print("      Items: ");
            afficherItemset(itemset.getItems());
            
            count++;
        }
    }
    
    /**
     * Affiche un itemset de manière lisible
     */
    private static void afficherItemset(Set<BooleanVariable> items) {
        List<String> noms = new ArrayList<>();
        for (BooleanVariable var : items) {
            noms.add(var.getName());
        }
        Collections.sort(noms);
        
        System.out.println("{" + String.join(", ", noms) + "}");
    }
    
    /**
     * Affiche les règles regroupées par taille de prémisse
     */
    private static void afficherReglesParTaille(Set<AssociationRule> regles) {
        Map<Integer, List<AssociationRule>> parTaille = new TreeMap<>();
        
        for (AssociationRule regle : regles) {
            int taille = regle.getPremise().size();
            parTaille.computeIfAbsent(taille, k -> new ArrayList<>()).add(regle);
        }
        
        System.out.println(" RÉPARTITION DES RÈGLES PAR TAILLE DE PRÉMISSE:");
        for (Map.Entry<Integer, List<AssociationRule>> entry : parTaille.entrySet()) {
            System.out.println("   • Taille " + entry.getKey() + ": " + 
                             entry.getValue().size() + " règles");
        }
    }
    
    /**
     * Affiche les top N règles les plus confiantes
     */
    private static void afficherTopRegles(Set<AssociationRule> regles, int topN) {
        List<AssociationRule> liste = new ArrayList<>(regles);
        liste.sort((a, b) -> {
            int compConf = Float.compare(b.getConfidence(), a.getConfidence());
            if (compConf != 0) return compConf;
            return Float.compare(b.getFrequency(), a.getFrequency());
        });
        
        int count = 0;
        for (AssociationRule regle : liste) {
            if (count >= topN) break;
            
            System.out.println("\n   " + (count + 1) + ". " +
                             "Confiance: " + String.format("%.2f%%", regle.getConfidence() * 100) +
                             " | Fréquence: " + String.format("%.2f%%", regle.getFrequency() * 100));
            
            System.out.print("      ");
            afficherItemset(regle.getPremise());
            System.out.print("      => ");
            afficherItemset(regle.getConclusion());
            
            count++;
        }
    }
    
    /**
     * Analyse et interprétation des résultats
     */
    private static void analyserResultats(Set<Itemset> motifs, Set<AssociationRule> regles,
                                         int numBlocs, int numPiles) {
        System.out.println("   • Configuration: " + numBlocs + " blocs, " + numPiles + " piles");
        System.out.println("   • Motifs extraits: " + motifs.size());
        System.out.println("   • Règles extraites: " + regles.size());
        
        // Analyser les types de variables dans les motifs
        int motifsAvecOn = 0, motifsAvecOnTable = 0;
        int motifsAvecFixed = 0, motifsAvecFree = 0;
        
        for (Itemset itemset : motifs) {
            for (BooleanVariable var : itemset.getItems()) {
                String nom = var.getName();
                if (nom.startsWith("on_") && !nom.contains("table")) motifsAvecOn++;
                if (nom.startsWith("on-table_")) motifsAvecOnTable++;
                if (nom.startsWith("fixed_")) motifsAvecFixed++;
                if (nom.startsWith("free_")) motifsAvecFree++;
            }
        }
        
        System.out.println("\n    TYPES DE VARIABLES DANS LES MOTIFS:");
        System.out.println("      - Relations bloc-bloc (on): " + motifsAvecOn);
        System.out.println("      - Relations bloc-table (on-table): " + motifsAvecOnTable);
        System.out.println("      - Blocs fixes (fixed): " + motifsAvecFixed);
        System.out.println("      - Piles libres (free): " + motifsAvecFree);
        
        // Confiance moyenne des règles
        if (!regles.isEmpty()) {
            double confianceMoyenne = regles.stream()
                .mapToDouble(AssociationRule::getConfidence)
                .average()
                .orElse(0.0);
            
            System.out.println("\n   STATISTIQUES DES RÈGLES:");
            System.out.println("     Confiance moyenne: " + 
                             String.format("%.2f%%", confianceMoyenne * 100));
        }
    }
}