package planning;

import modelling.Variable;
import java.util.*;

/**
 * Démonstration de l'algorithme Dijkstra sur le graphe pondéré du cours
 * Graphe "One more time with feeling !" : e-a-d-f-b-c avec coûts
 */
public class DijkstraDemo 
{
    public static void main(String[] args) 
    {
        System.out.println("=== Démonstration Dijkstra - Graphe pondéré du cours ===");
        System.out.println("Graphe : e-a-d-f-b-c avec arêtes pondérées");
        System.out.println("But : aller de 'a' vers 'c' avec coût minimal");
        System.out.println();

        // Variables pour les 6 nœuds du graphe
        Variable E = new Variable("E", Set.of(true, false));
        Variable A = new Variable("A", Set.of(true, false));
        Variable D = new Variable("D", Set.of(true, false));
        Variable F = new Variable("F", Set.of(true, false));
        Variable B = new Variable("B", Set.of(true, false));
        Variable C = new Variable("C", Set.of(true, false));

        // État initial : seul A est visité
        Map<Variable, Object> initialState = new HashMap<>();
        initialState.put(E, false);
        initialState.put(A, true);   // Point de départ
        initialState.put(D, false);
        initialState.put(F, false);
        initialState.put(B, false);
        initialState.put(C, false);

        // But : atteindre C
        Goal goal = new BasicGoal(Collections.singletonMap(C, true));

        // Actions avec coûts du graphe cours Dijkstra
        Set<Action> actions = new HashSet<>();
        
        System.out.println("Arêtes et coûts :");
        
        // e-a (coût 4)
        actions.add(new BasicAction(Map.of(E, true), Map.of(A, true), 4));
        actions.add(new BasicAction(Map.of(A, true), Map.of(E, true), 4));
        System.out.println("  e-a : 4");

        // a-b (coût 2)  
        actions.add(new BasicAction(Map.of(A, true), Map.of(B, true), 2));
        actions.add(new BasicAction(Map.of(B, true), Map.of(A, true), 2));
        System.out.println("  a-b : 2");
        
        // e-d (coût 4)  
        actions.add(new BasicAction(Map.of(E, true), Map.of(D, true), 4));
        actions.add(new BasicAction(Map.of(D, true), Map.of(E, true), 4));
        System.out.println("  e-d : 4");
        
        // a-d (coût 5)
        actions.add(new BasicAction(Map.of(A, true), Map.of(D, true), 5));
        actions.add(new BasicAction(Map.of(D, true), Map.of(A, true), 5));
        System.out.println("  a-d : 5");
        
        // a-f (coût 5)
        actions.add(new BasicAction(Map.of(A, true), Map.of(F, true), 5));
        actions.add(new BasicAction(Map.of(F, true), Map.of(A, true), 5));
        System.out.println("  a-f : 5");
        
        // d-f (coût 4)
        actions.add(new BasicAction(Map.of(D, true), Map.of(F, true), 4));
        actions.add(new BasicAction(Map.of(F, true), Map.of(D, true), 4));
        System.out.println("  d-f : 4");
        
        // f-b (coût 5)
        actions.add(new BasicAction(Map.of(F, true), Map.of(B, true), 5));
        actions.add(new BasicAction(Map.of(B, true), Map.of(F, true), 5));
        System.out.println("  f-b : 5");
        
        // f-c (coût 4)
        actions.add(new BasicAction(Map.of(F, true), Map.of(C, true), 4));
        actions.add(new BasicAction(Map.of(C, true), Map.of(F, true), 4));
        System.out.println("  f-c : 4");
        
        // b-c (coût 9)
        actions.add(new BasicAction(Map.of(B, true), Map.of(C, true), 9));
        actions.add(new BasicAction(Map.of(C, true), Map.of(B, true), 9));
        System.out.println("  b-c : 9");
        
        // d-b (coût 4)
        actions.add(new BasicAction(Map.of(D, true), Map.of(B, true), 4));
        actions.add(new BasicAction(Map.of(B, true), Map.of(D, true), 4));
        System.out.println("  d-b : 4");
        
        // d-c (coût 2)
        actions.add(new BasicAction(Map.of(D, true), Map.of(C, true), 2));
        actions.add(new BasicAction(Map.of(C, true), Map.of(D, true), 2));
        System.out.println("  d-c : 2");

        System.out.println();

        // Planificateur Dijkstra
        DijkstraPlanner dijkstraPlanner = new DijkstraPlanner(initialState, actions, goal);
        dijkstraPlanner.activateNodeCount(true);
        
        long startTime = System.currentTimeMillis();
        List<Action> plan = dijkstraPlanner.plan();
        long endTime = System.currentTimeMillis();

        // Affichage des résultats
        if (plan != null) 
        {
            System.out.println("Plan optimal trouvé par Dijkstra :");
            int coutTotal = 0;
            for (int i = 0; i < plan.size(); i++) 
            {
                Action action = plan.get(i);
                System.out.println("  Étape " + (i+1) + ": " + action);
                coutTotal += action.getCost();
            }
            
            System.out.println("\nCoût total optimal : " + coutTotal);
            System.out.println("Nombre d'actions : " + plan.size());
        } 
        else 
        {
            System.out.println("Aucune solution trouvée.");
        }
        
        System.out.println("Nœuds explorés : " + dijkstraPlanner.getNoeudsExploreCount());
        System.out.println("Temps d'exécution : " + (endTime - startTime) + " ms");
        System.out.println("\n=== Propriétés de Dijkstra ===");
        System.out.println("- Exploration par ordre de coût croissant");
        System.out.println("- Garantit le chemin de coût minimal");
        System.out.println("- Hypothèse : coûts non négatifs");
        System.out.println("- Complexité : O((V + E) log V) avec tas binaire");
        System.out.println("- Généralisation de BFS aux graphes pondérés");
    }
}