package blocksworld;

import planning.*;
import modelling.Variable;
import java.util.*;

/**
 * Classe pour la gestion des états et la planification dans le monde des blocs
 * Version améliorée avec comptage des nœuds explorés
*/
public class GestionnairePlanification 
{
    
    private final BlocksWorldVariables variables;
    private final BlockWorldActions actions;
    
    public GestionnairePlanification(int numBlocs, int numPiles) {
        this.variables = new BlocksWorldVariables(numBlocs, numPiles);
        this.actions = new BlockWorldActions(numBlocs, numPiles);
    }
    
    /**
     * Méthode pour créer un état à partir d'une liste de piles
     */
    public Map<Variable, Object> creerEtatDepuisPiles(List<List<Integer>> piles) {
        Map<Variable, Object> etat = new HashMap<>();
        int numPiles = variables.getNumPiles();
        int numBlocs = variables.getNumBlocs();
        
        // Initialiser toutes les piles comme libres et blocs comme non fixes
        for (int p = 0; p < numPiles; p++) {
            etat.put(variables.getVariableLibre(p), true);
        }
        for (int b = 0; b < numBlocs; b++) {
            etat.put(variables.getVariableFixe(b), false);
        }
        
        // Traiter chaque pile
        for (int p = 0; p < piles.size() && p < numPiles; p++) {
            List<Integer> pile = piles.get(p);
            
            if (!pile.isEmpty()) {
                etat.put(variables.getVariableLibre(p), false);
                
                // Premier bloc sur la table
                int premierBloc = pile.get(0);
                etat.put(variables.getVariableSur(premierBloc), -(p + 1));
                
                // Blocs suivants
                for (int i = 0; i < pile.size() - 1; i++) {
                    int blocCourant = pile.get(i);
                    int blocSuivant = pile.get(i + 1);
                    
                    etat.put(variables.getVariableSur(blocSuivant), blocCourant);
                    etat.put(variables.getVariableFixe(blocCourant), true);
                }
                
                // Dernier bloc non fixe
                int dernierBloc = pile.get(pile.size() - 1);
                etat.put(variables.getVariableFixe(dernierBloc), false);
            }
        }
        
        return etat;
    }
    
    /**
     * Trouve un plan en utilisant différents algorithmes avec comptage des nœuds
    */
    public ResultatPlanification trouverPlan(Map<Variable, Object> etatInitial,
                                           Map<Variable, Object> etatFinal) {
        
        Set<Action> toutesLesActions = actions.genererToutesLesActions();
        System.out.println("Actions disponibles: " + toutesLesActions.size());
        
        // Créer un goal simple
        Goal but = new SimpleGoal(etatFinal);
        
        // Test avec différents planificateurs AVEC COMPTAGE DES NŒUDS
        Planner[] planificateurs = {
            new BFSPlanner(etatInitial, toutesLesActions, but),
            new DFSPlanner(etatInitial, toutesLesActions, but),
            new AStarPlanner(etatInitial, toutesLesActions, but, 
                           new HeuristiqueBlocsMalPositionnes(variables)),
            new AStarPlanner(etatInitial, toutesLesActions, but,
                           new HeuristiqueDistanceManhattan(variables))
        };
        
        String[] noms = {"BFS", "DFS", "A* (MalPositionnes)", "A* (Manhattan)"};
        
        List<Action> meilleurPlan = null;
        String meilleurAlgo = "";
        int meilleureLongueur = Integer.MAX_VALUE;
        long meilleurTemps = Long.MAX_VALUE;
        int meilleursNoeuds = Integer.MAX_VALUE;
        
        List<ResultatAlgorithme> resultats = new ArrayList<>();
        
        for (int i = 0; i < planificateurs.length; i++) {
            System.out.println("\n" + (i + 1) + ". TEST " + noms[i] + ":");
            
            long debut = System.currentTimeMillis();
            List<Action> plan = null;
            int noeudsExplores = 0;
            
            try {
                // Activer le comptage des nœuds si disponible
                activerComptageNoeuds(planificateurs[i]);
                
                // Timeout de sécurité
                plan = executerAvecTimeout(planificateurs[i]);
                
                // Récupérer le nombre de nœuds explorés
                noeudsExplores = getNoeudsExplores(planificateurs[i]);
                
            } catch (Exception e) {
                System.out.println("   Erreur: " + e.getMessage());
                plan = null;
            }
            
            long fin = System.currentTimeMillis();
            long temps = fin - debut;
            
            ResultatAlgorithme resultat = new ResultatAlgorithme(
                noms[i], plan, temps, noeudsExplores
            );
            resultats.add(resultat);
            
            if (plan != null) {
                System.out.println("   Plan trouvé - " + plan.size() + " actions");
                System.out.println("   Temps: " + temps + "ms");
                System.out.println("   Nœuds explorés: " + noeudsExplores);
                
                if (plan.size() < meilleureLongueur || 
                    (plan.size() == meilleureLongueur && temps < meilleurTemps)) {
                    meilleurPlan = plan;
                    meilleurAlgo = noms[i];
                    meilleureLongueur = plan.size();
                    meilleurTemps = temps;
                    meilleursNoeuds = noeudsExplores;
                }
            } else {
                System.out.println("   Aucun plan trouvé");
                System.out.println("   Temps: " + temps + "ms");
                System.out.println("   Nœuds explorés: " + noeudsExplores);
            }
        }
        
        // Afficher le résumé comparatif
        System.out.println("\n COMPARAISON DES ALGORITHMES:");
        for (ResultatAlgorithme res : resultats) {
            String statut = res.aReussi() ? " " + res.plan.size() + " actions" : " échec";
            System.out.println("   " + res.algorithme + ": " + statut + 
                             " | Temps: " + res.temps + "ms | Nœuds: " + res.noeudsExplores);
        }
        
        return new ResultatPlanification(meilleurPlan, meilleurAlgo, resultats);
    }
    
    /**
     * Active le comptage des nœuds pour un planificateur
     */
    private void activerComptageNoeuds(Planner planificateur) {
        try {
            // Essayer d'appeler activateNodeCount si disponible
            java.lang.reflect.Method method = planificateur.getClass().getMethod("activateNodeCount", boolean.class);
            method.invoke(planificateur, true);
        } catch (Exception e) {
            // Méthode non disponible, ignorer silencieusement
        }
    }
    
    /**
     * Récupère le nombre de nœuds explorés
     */
    private int getNoeudsExplores(Planner planificateur) {
        try {
            // Essayer d'appeler getNoeudsExploreCount si disponible
            java.lang.reflect.Method method = planificateur.getClass().getMethod("getNoeudsExploreCount");
            return (Integer) method.invoke(planificateur);
        } catch (Exception e) {
            // Essayer d'appeler getExploredNodeCount si disponible
            try {
                java.lang.reflect.Method method = planificateur.getClass().getMethod("getExploredNodeCount");
                return (Integer) method.invoke(planificateur);
            } catch (Exception e2) {
                // Méthode non disponible, retourner 0
                return 0;
            }
        }
    }
    
    /**
     * Exécute un planificateur avec timeout de sécurité
     */
    private List<Action> executerAvecTimeout(Planner planificateur) {
        // Implémentation simple - dans une vraie application on utiliserait des threads
        return planificateur.plan();
    }
    
    /**
     * Affiche le plan de manière lisible
     */
    public void afficherPlan(List<Action> plan) {
        if (plan == null || plan.isEmpty()) {
            System.out.println("Aucun plan à afficher");
            return;
        }
        
        System.out.println("Détail du plan (" + plan.size() + " actions):");
        for (int i = 0; i < plan.size(); i++) {
            String actionStr = plan.get(i).toString();
            // Simplifier l'affichage des actions
            String actionSimple = actionStr.replaceAll("\\{.*?\\}", "[...]");
            System.out.println("  " + (i + 1) + ". " + actionSimple);
        }
    }
    
    /**
     * Affiche un état de manière détaillée
     */
    public void afficherEtatDetaille(String nom, Map<Variable, Object> etat) {
        System.out.println("\n--- ÉTAT " + nom + " DÉTAILLÉ ---");
        
        int numBlocs = variables.getNumBlocs();
        int numPiles = variables.getNumPiles();
        
        // Afficher la position des blocs
        System.out.println("Positions des blocs:");
        for (int b = 0; b < numBlocs; b++) {
            Variable varSur = variables.getVariableSur(b);
            Object position = etat.get(varSur);
            if (position instanceof Integer) {
                int pos = (Integer) position;
                if (pos < 0) {
                    System.out.println("  Bloc " + b + " sur table (pile " + (-pos - 1) + ")");
                } else {
                    System.out.println("  Bloc " + b + " sur bloc " + pos);
                }
            }
        }
        
        // Afficher l'état des blocs fixes
        System.out.println("Blocs fixes:");
        for (int b = 0; b < numBlocs; b++) {
            Variable varFixe = variables.getVariableFixe(b);
            Boolean estFixe = (Boolean) etat.get(varFixe);
            System.out.println("  Bloc " + b + ": " + (estFixe ? "FIXE" : "mobile"));
        }
        
        // Afficher l'état des piles
        System.out.println("Piles libres:");
        for (int p = 0; p < numPiles; p++) {
            Variable varLibre = variables.getVariableLibre(p);
            Boolean estLibre = (Boolean) etat.get(varLibre);
            System.out.println("  Pile " + p + ": " + (estLibre ? "LIBRE" : "occupée"));
        }
    }
    
    /**
     * Compte le nombre de piles occupées dans un état
     */
    public int compterPilesOccupees(Map<Variable, Object> etat) {
        int pilesOccupees = 0;
        int numPiles = variables.getNumPiles();
        
        for (int p = 0; p < numPiles; p++) {
            Variable varLibre = variables.getVariableLibre(p);
            Boolean estLibre = (Boolean) etat.get(varLibre);
            if (estLibre != null && !estLibre) {
                pilesOccupees++;
            }
        }
        return pilesOccupees;
    }
    
    /**
     * Compte le nombre de piles libres dans un état
     */
    public int compterPilesLibres(Map<Variable, Object> etat) {
        int pilesLibres = 0;
        int numPiles = variables.getNumPiles();
        
        for (int p = 0; p < numPiles; p++) {
            Variable varLibre = variables.getVariableLibre(p);
            Boolean estLibre = (Boolean) etat.get(varLibre);
            if (estLibre != null && estLibre) {
                pilesLibres++;
            }
        }
        return pilesLibres;
    }
    
    /**
     * Affiche les statistiques d'un état (piles occupées/libres)
     */
    public void afficherStatistiquesEtat(String nom, Map<Variable, Object> etat) {
        int pilesOccupees = compterPilesOccupees(etat);
        int pilesLibres = compterPilesLibres(etat);
        
        System.out.println(" État " + nom + ": " + pilesOccupees + " pile(s) occupée(s), " + 
                         pilesLibres + " pile(s) libre(s)");
    }
    
    // Getters
    public BlocksWorldVariables getVariables() {
        return variables;
    }
    
    public BlockWorldActions getActions() {
        return actions;
    }
    
    /**
     * Classe pour stocker les résultats d'un algorithme
     */
    public static class ResultatAlgorithme {
        public final String algorithme;
        public final List<Action> plan;
        public final long temps;
        public final int noeudsExplores;
        
        public ResultatAlgorithme(String algorithme, List<Action> plan, long temps, int noeudsExplores) {
            this.algorithme = algorithme;
            this.plan = plan;
            this.temps = temps;
            this.noeudsExplores = noeudsExplores;
        }
        
        public boolean aReussi() {
            return plan != null;
        }
    }
    
    /**
     * Classe pour stocker le résultat global de la planification
     */
    public static class ResultatPlanification {
        public final List<Action> meilleurPlan;
        public final String meilleurAlgorithme;
        public final List<ResultatAlgorithme> resultatsAlgorithmes;
        
        public ResultatPlanification(List<Action> meilleurPlan, String meilleurAlgorithme, 
                                   List<ResultatAlgorithme> resultatsAlgorithmes) {
            this.meilleurPlan = meilleurPlan;
            this.meilleurAlgorithme = meilleurAlgorithme;
            this.resultatsAlgorithmes = resultatsAlgorithmes;
        }
        
        public boolean aReussi() {
            return meilleurPlan != null;
        }
    }
}

/**
 * Goal simple pour la planification
 */
class SimpleGoal implements Goal {
    private final Map<Variable, Object> etatCible;
    
    public SimpleGoal(Map<Variable, Object> etatCible) {
        this.etatCible = new HashMap<>(etatCible);
    }
    
    @Override
    public boolean isSatisfiedBy(Map<Variable, Object> etat) {
        // Vérifie si l'état satisfait toutes les variables de l'état cible
        for (Map.Entry<Variable, Object> entry : etatCible.entrySet()) {
            if (!etat.containsKey(entry.getKey()) || 
                !etat.get(entry.getKey()).equals(entry.getValue())) {
                return false;
            }
        }
        return true;
    }
}