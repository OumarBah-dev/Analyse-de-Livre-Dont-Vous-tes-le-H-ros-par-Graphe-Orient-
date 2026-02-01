package blocksworld;

import modelling.BooleanVariable;
import java.util.*;

/**
 * Exercice 11 : Représentation booléenne du monde des blocs
 * Gère la conversion entre états du monde des blocs et variables booléennes
 * pour l'extraction de connaissances
*/
public class BlocksWorldBooleanVariables 
{
    
    private final int numBlocs;
    private final int numPiles;
    private final Set<BooleanVariable> allVariables;
    
    // Maps pour retrouver rapidement les variables
    private final Map<String, BooleanVariable> variableMap;
    
    /**
     * Constructeur
     * @param numBlocs nombre de blocs
     * @param numPiles nombre de piles
     */
    public BlocksWorldBooleanVariables(int numBlocs, int numPiles) {
        if (numBlocs <= 0) {
            throw new IllegalArgumentException("Le nombre de blocs doit être positif");
        }
        if (numPiles <= 0) {
            throw new IllegalArgumentException("Le nombre de piles doit être positif");
        }
        
        this.numBlocs = numBlocs;
        this.numPiles = numPiles;
        this.allVariables = new HashSet<>();
        this.variableMap = new HashMap<>();
        
        creerVariablesBooleennes();
    }
    
    /**
     * Crée toutes les variables booléennes nécessaires
     */
    private void creerVariablesBooleennes() {
        // Variables on_{b,b'} : bloc b sur bloc b'
        for (int b = 0; b < numBlocs; b++) {
            for (int bPrime = 0; bPrime < numBlocs; bPrime++) {
                if (b != bPrime) {
                    String nom = "on_" + b + "," + bPrime;
                    BooleanVariable var = new BooleanVariable(nom);
                    allVariables.add(var);
                    variableMap.put(nom, var);
                }
            }
        }
        
        // Variables on-table_{b,p} : bloc b sur la table dans la pile p
        for (int b = 0; b < numBlocs; b++) {
            for (int p = 0; p < numPiles; p++) {
                String nom = "on-table_" + b + "," + p;
                BooleanVariable var = new BooleanVariable(nom);
                allVariables.add(var);
                variableMap.put(nom, var);
            }
        }
        
        // Variables fixed_b : bloc b est indéplaçable
        for (int b = 0; b < numBlocs; b++) {
            String nom = "fixed_" + b;
            BooleanVariable var = new BooleanVariable(nom);
            allVariables.add(var);
            variableMap.put(nom, var);
        }
        
        // Variables free_p : pile p est libre
        for (int p = 0; p < numPiles; p++) {
            String nom = "free_" + p;
            BooleanVariable var = new BooleanVariable(nom);
            allVariables.add(var);
            variableMap.put(nom, var);
        }
    }
    
    /**
     * Retourne l'ensemble de toutes les variables booléennes
     * @return l'ensemble des variables booléennes
     */
    public Set<BooleanVariable> getVariables() {
        return new HashSet<>(allVariables);
    }
    
    /**
     * Convertit un état (représenté par des piles) en instance booléenne
     * @param state l'état du monde des blocs (liste de piles)
     * @return l'ensemble des variables booléennes à true dans cet état
     */
    public Set<BooleanVariable> stateToInstance(List<List<Integer>> state) {
        Set<BooleanVariable> instance = new HashSet<>();
        
        // Pour chaque pile
        for (int p = 0; p < state.size() && p < numPiles; p++) {
            List<Integer> pile = state.get(p);
            
            if (pile.isEmpty()) {
                // Pile libre
                instance.add(variableMap.get("free_" + p));
            } else {
                // Premier bloc sur la table
                int premierBloc = pile.get(0);
                instance.add(variableMap.get("on-table_" + premierBloc + "," + p));
                
                // Relations entre blocs dans la pile
                for (int i = 0; i < pile.size() - 1; i++) {
                    int blocDessous = pile.get(i);
                    int blocDessus = pile.get(i + 1);
                    
                    // Le bloc dessus est sur le bloc dessous
                    instance.add(variableMap.get("on_" + blocDessus + "," + blocDessous));
                    
                    // Le bloc dessous est fixe (il y a un bloc dessus)
                    instance.add(variableMap.get("fixed_" + blocDessous));
                }
                
                // Le dernier bloc n'est pas fixe (rien au-dessus)
                // On n'ajoute pas fixed_dernierBloc car il est à false
            }
        }
        
        // Ajouter les piles libres restantes (si state.size() < numPiles)
        for (int p = state.size(); p < numPiles; p++) {
            instance.add(variableMap.get("free_" + p));
        }
        
        return instance;
    }
    
    /**
     * Affiche un résumé des variables
     */
    public void afficherResume() {
        System.out.println("=== Variables Booléennes du Monde des Blocs ===");
        System.out.println("Nombre de blocs: " + numBlocs);
        System.out.println("Nombre de piles: " + numPiles);
        System.out.println("Nombre total de variables: " + allVariables.size());
        
        long onVars = allVariables.stream()
            .filter(v -> v.getName().startsWith("on_"))
            .count();
        long onTableVars = allVariables.stream()
            .filter(v -> v.getName().startsWith("on-table_"))
            .count();
        long fixedVars = allVariables.stream()
            .filter(v -> v.getName().startsWith("fixed_"))
            .count();
        long freeVars = allVariables.stream()
            .filter(v -> v.getName().startsWith("free_"))
            .count();
        
        System.out.println("  - Variables on_{b,b'}: " + onVars);
        System.out.println("  - Variables on-table_{b,p}: " + onTableVars);
        System.out.println("  - Variables fixed_b: " + fixedVars);
        System.out.println("  - Variables free_p: " + freeVars);
    }
    
    // Getters
    public int getNumBlocs() {
        return numBlocs;
    }
    
    public int getNumPiles() {
        return numPiles;
    }
}