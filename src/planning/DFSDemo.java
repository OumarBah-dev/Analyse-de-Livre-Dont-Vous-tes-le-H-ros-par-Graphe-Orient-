package planning;

import modelling.Variable;
import java.util.*;

/**
 * Démonstration de l'algorithme DFS sur le graphe du cours
 * Même graphe que BFS : a-b-c-d-e-f-g-h
*/



public class DFSDemo 
{
    public static void main(String[] args)
    {
        System.out.println("=== Démonstration DFS - Graphe du cours ===");
        System.out.println("Graphe : a-b-c-d-e-f-g-h");
        System.out.println("But : aller de 'a' vers 'h'");
        System.out.println();
        

        // Variables pour les 8 nœuds du graphe
        Variable A = new Variable("A", Set.of(true, false));
        Variable B = new Variable("B", Set.of(true, false));
        Variable C = new Variable("C", Set.of(true, false));
        Variable D = new Variable("D", Set.of(true, false));
        Variable E = new Variable("E", Set.of(true, false));
        Variable F = new Variable("F", Set.of(true, false));
        Variable G = new Variable("G", Set.of(true, false));
        Variable H = new Variable("H", Set.of(true, false));

        // État initial : seul A est visité
        Map<Variable, Object> initialState = new HashMap<>();
        initialState.put(A, true);
        initialState.put(B, false);
        initialState.put(C, false);
        initialState.put(D, false);
        initialState.put(E, false);
        initialState.put(F, false);
        initialState.put(G, false);
        initialState.put(H, false);


        // But : atteindre H
        Goal goal = new BasicGoal(Collections.singletonMap(H, true));

        // Actions selon le graphe du cours (ordre alphabétique)
        Set<Action> actions = new HashSet<>();
        
        // Arêtes du graphe cours DFS
        actions.add(new BasicAction(Map.of(A, true), Map.of(B, true), 1));
        actions.add(new BasicAction(Map.of(A, true), Map.of(D, true), 1));
        actions.add(new BasicAction(Map.of(A, true), Map.of(C, true), 1));
        
        actions.add(new BasicAction(Map.of(B, true), Map.of(C, true), 1));
        actions.add(new BasicAction(Map.of(B, true), Map.of(E, true), 1));
        
        actions.add(new BasicAction(Map.of(C, true), Map.of(D, true), 1));
        
        actions.add(new BasicAction(Map.of(D, true), Map.of(F, true), 1));
        actions.add(new BasicAction(Map.of(D, true), Map.of(E, true), 1));
        actions.add(new BasicAction(Map.of(F, true), Map.of(H, true), 1));
        actions.add(new BasicAction(Map.of(F, true), Map.of(G, true), 1));
        
        actions.add(new BasicAction(Map.of(E, true), Map.of(H, true), 1));
        actions.add(new BasicAction(Map.of(E, true), Map.of(G, true),1));
        actions.add(new BasicAction(Map.of(G, true), Map.of(H, true), 1));

        // Planificateur DFS
        DFSPlanner dfsPlanner = new DFSPlanner(initialState, actions, goal);
        dfsPlanner.activateNodeCount(true);
        
        long startTime = System.currentTimeMillis();
        List<Action> plan = dfsPlanner.plan();
        long endTime = System.currentTimeMillis();


         // Affichage des résultats
        if (plan != null) 
        {
            System.out.println("Plan trouvé par DFS :");
            for (int i = 0; i < plan.size(); i++) 
            {
                Action action = plan.get(i);
                System.out.println("  Étape " + (i+1) + ": " + action);
            }
            
            System.out.println("\nLongueur du plan : " + plan.size() + " actions");
        } 
        else 
        {
            System.out.println("Aucune solution trouvée.");
        }
        System.out.println("Nœuds explorés : " + dfsPlanner.getNoeudsExploreCount());
        System.out.println("Temps d'exécution : " + (endTime - startTime) + " ms");
        
        // Comparaison avec BFS
        System.out.println("\n=== Comparaison DFS vs BFS ===");
        
        BFSPlanner bfsPlanner = new BFSPlanner(initialState, actions, goal);
        bfsPlanner.activateNodeCount(true);
        List<Action> bfsPlan = bfsPlanner.plan();
        
        if (bfsPlan != null) 
        {
            System.out.println("Longueur plan  BFS : " + bfsPlan.size());
            System.out.println("Longueur plan  DFS : " + (plan != null ? plan.size() : "N/A"));
            System.out.println("Nœuds explorés BFS : " + bfsPlanner.getNoeudsExploreCount());
            System.out.println("Nœuds explorés DFS : " + dfsPlanner.getNoeudsExploreCount());
        }
    }
}
    



