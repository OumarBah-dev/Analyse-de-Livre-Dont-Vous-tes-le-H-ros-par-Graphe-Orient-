package datamining;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import modelling.BooleanVariable;

public class Main 
{
    public static void main(String[] args) 
    {
        System.out.println("=== TEST COMPLET DES CLASSES DATAMINING ===\n");
        
        // Création des items (variables booléennes)
        BooleanVariable A = new BooleanVariable("A");
        BooleanVariable B = new BooleanVariable("B");
        BooleanVariable C = new BooleanVariable("C");
        BooleanVariable D = new BooleanVariable("D");
        BooleanVariable E = new BooleanVariable("E");
        
        Set<BooleanVariable> allItems = new HashSet<>(Arrays.asList(A, B, C, D, E));
        
        // Création de la base de données (exemple du cours diapo 8)
        BooleanDatabase database = new BooleanDatabase(allItems);
        
        // Ajout des transactions
        database.add(new HashSet<>(Arrays.asList(A, B, C, D, E))); // T1
        database.add(new HashSet<>(Arrays.asList(A, C)));          // T2
        database.add(new HashSet<>(Arrays.asList(A, B, C, D)));    // T3
        database.add(new HashSet<>(Arrays.asList(B, C)));          // T4
        database.add(new HashSet<>(Arrays.asList(A, B, C)));       // T5
        database.add(new HashSet<>(Arrays.asList(E)));             // T6
        
        System.out.println("Base de données créée :");
        System.out.println("Items: " + database.getItems());
        System.out.println("Nombre de transactions: " + database.getTransactions().size());
        System.out.println();
        
        // Test d'extraction d'itemsets fréquents avec Apriori
        System.out.println("=== TEST APRIORI ===");
        Apriori apriori = new Apriori(database);
        
        // Test avec minFrequency = 0.5 (3 transactions sur 6)
        float minFrequency = 0.5f;
        Set<Itemset> frequentItemsets = apriori.extract(minFrequency);
        
        System.out.println("Itemsets fréquents (minFrequency=" + minFrequency + "):");
        for (Itemset itemset : frequentItemsets) 
        {
            System.out.println("  " + itemset.getItems() + " : " + itemset.getFrequency());
        }
        System.out.println();
        
        // Test de fréquence individuelle
        System.out.println("=== TEST FREQUENCES INDIVIDUELLES ===");
        Set<BooleanVariable> testSet1 = new HashSet<>(Arrays.asList(A, B, C));
        Set<BooleanVariable> testSet2 = new HashSet<>(Arrays.asList(D));
        
        float freqABC = apriori.frequency(testSet1);
        float freqD = apriori.frequency(testSet2);
        
        System.out.println("Fréquence de {A,B,C}: " + freqABC);
        System.out.println("Fréquence de {D}: " + freqD);
        System.out.println();
        
        // Test d'extraction de règles d'association
        System.out.println("=== TEST BRUTE FORCE ASSOCIATION RULES ===");
        BruteForceAssociationRuleMiner ruleMiner = new BruteForceAssociationRuleMiner(database);
        
        float minConfidence = 0.7f;
        Set<AssociationRule> rules = ruleMiner.extract(minFrequency, minConfidence);
        
        System.out.println("Règles d'association (minFrequency=" + minFrequency + ", minConfidence=" + minConfidence + "):");
        for (AssociationRule rule : rules) 
        {
            System.out.println("  " + rule.getPremise() + " => " + rule.getConclusion() + 
                             " (freq: " + rule.getFrequency() + ", conf: " + rule.getConfidence() + ")");
        }
        System.out.println();
        
        // Test de la méthode allCandidatePremises
        System.out.println("=== TEST ALL CANDIDATE PREMISES ===");
        Set<BooleanVariable> testItemset = new HashSet<>(Arrays.asList(A, B, C));
        Set<Set<BooleanVariable>> candidates = BruteForceAssociationRuleMiner.allCandidatePremises(testItemset);
        
        System.out.println("Sous-ensembles candidats pour " + testItemset + ":");
        for (Set<BooleanVariable> candidate : candidates) 
        {
            System.out.println("  " + candidate);
        }
        System.out.println();
        
        // Test des méthodes statiques de fréquence et confiance
        System.out.println("=== TEST METHODES STATIQUES ===");
        Set<BooleanVariable> premise = new HashSet<>(Arrays.asList(B, C));
        Set<BooleanVariable> conclusion = new HashSet<>(Arrays.asList(A));
        
        float staticFreq = AbstractAssociationRuleMiner.frequency(premise, frequentItemsets);
        float staticConf = AbstractAssociationRuleMiner.confidence(premise, conclusion, frequentItemsets);
        
        System.out.println("Fréquence statique de " + premise + ": " + staticFreq);
        System.out.println("Confiance statique de " + premise + " => " + conclusion + ": " + staticConf);
        System.out.println();
        
        // Test avec différentes valeurs de confiance
        System.out.println("=== TEST AVEC DIFFERENTES CONFIANCES ===");
        float[] confidences = {0.5f, 0.8f, 1.0f};
        
        for (float conf : confidences) 
        {
            Set<AssociationRule> confRules = ruleMiner.extract(minFrequency, conf);
            System.out.println("Règles avec minConfidence=" + conf + ": " + confRules.size() + " règles");
            for (AssociationRule rule : confRules) {
                System.out.println("  " + rule.getPremise() + " => " + rule.getConclusion() + 
                                 " (conf: " + rule.getConfidence() + ")");
            }
            System.out.println();
        }
        
        System.out.println("=== TESTS TERMINES ===");
    }
}