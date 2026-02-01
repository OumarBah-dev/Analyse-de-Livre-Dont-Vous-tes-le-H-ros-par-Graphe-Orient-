package planning;

import modelling.Variable;
import java.util.*;


/**
 * Démonstration de l'algorithme A* sur le graphe du cours avec heuristiques
 * Même graphe que Dijkstra mais avec fonction f(n) = g(n) + h(n)
*/

public class AstarDemo 
{
    static class DemoHeuristicAEtoile implements Heuristic 
    {
        private final Variable E,A,D,F,B,C;
        public DemoHeuristicAEtoile(Variable E , Variable A , Variable D , Variable F , Variable B , Variable C)
        {
            this.E = E;
            this.A=A;
            this.D=D;
            this.F=F;
            this.B=B;
            this.C=C;

        }

        @Override 

        public float estimate(Map<Variable , Object> state)
        {
            // Determiner quel noeud est actif (visite = true)
            if(Boolean.TRUE.equals(state.get(E))) return 4f;
            if(Boolean.TRUE.equals(state.get(A))) return 3f;
            if(Boolean.TRUE.equals(state.get(D))) return 2f;
            if(Boolean.TRUE.equals(state.get(F))) return 1f;
            if(Boolean.TRUE.equals(state.get(B))) return 2f;
            if(Boolean.TRUE.equals(state.get(C))) return 0f;
            return 0f;
        }
    }
    public static void main(String[] args) 
    {
        // Variables correspondant au graphe du cours (page "One more time with feeling !")
        Variable E = new Variable("E", Set.of(true, false));
        Variable A = new Variable("A", Set.of(true, false));
        Variable D = new Variable("D", Set.of(true, false));
        Variable F = new Variable("F", Set.of(true, false));
        Variable B = new Variable("B", Set.of(true, false));
        Variable C = new Variable("C", Set.of(true, false));

        // État initial : seul A est visité (point de départ)
        Map<Variable, Object> initialState = new HashMap<>();
        initialState.put(E, false);
        initialState.put(A, true);   // Point de départ
        initialState.put(D, false);
        initialState.put(F, false);
        initialState.put(B, false);
        initialState.put(C, false);

        // But : atteindre C
        Goal goal = new BasicGoal(Collections.singletonMap(C, true));

        // Actions correspondant exactement au graphe du cours
        Set<Action> actions = new HashSet<>();
        
        // Arêtes bidirectionnelles du graphe (chaque arête devient 2 actions)
        // e-a (coût 4)
        actions.add(new BasicAction(Map.of(E, true), Map.of(A, true), 4));
        actions.add(new BasicAction(Map.of(A, true), Map.of(E, true), 4));

        // a - b
        actions.add(new BasicAction(Map.of(A, true), Map.of(B, true), 2));
        actions.add(new BasicAction(Map.of(B, true), Map.of(A, true), 2));


        
        // e-d (coût 4)  
        actions.add(new BasicAction(Map.of(E, true), Map.of(D, true), 4));
        actions.add(new BasicAction(Map.of(D, true), Map.of(E, true), 4));
        
        // a-d (coût 5)
        actions.add(new BasicAction(Map.of(A, true), Map.of(D, true), 5));
        actions.add(new BasicAction(Map.of(D, true), Map.of(A, true), 5));
        
        // a-f (coût 5)
        actions.add(new BasicAction(Map.of(A, true), Map.of(F, true), 5));
        actions.add(new BasicAction(Map.of(F, true), Map.of(A, true), 5));

        // d-f (coût 4)
        actions.add(new BasicAction(Map.of(D, true), Map.of(F, true), 4));
        actions.add(new BasicAction(Map.of(F, true), Map.of(D, true), 4));
        
        // f-b (coût 5)
        actions.add(new BasicAction(Map.of(F, true), Map.of(B, true), 5));
        actions.add(new BasicAction(Map.of(B, true), Map.of(F, true), 5));
        
        // f-c (coût 4)
        actions.add(new BasicAction(Map.of(F, true), Map.of(C, true), 4));
        actions.add(new BasicAction(Map.of(C, true), Map.of(F, true), 4));
        
        // b-c (coût 9)
        actions.add(new BasicAction(Map.of(B, true), Map.of(C, true), 9));
        actions.add(new BasicAction(Map.of(C, true), Map.of(B, true), 9));
        
        // d-b (coût 4)
        actions.add(new BasicAction(Map.of(D, true), Map.of(B, true), 4));
        actions.add(new BasicAction(Map.of(B, true), Map.of(D, true), 4));
        
        // d-c (coût 2)
        actions.add(new BasicAction(Map.of(D, true), Map.of(C, true), 2));
        actions.add(new BasicAction(Map.of(C, true), Map.of(D, true), 2));


        //Heuristque du cours

        Heuristic heuristic = new DemoHeuristicAEtoile(E,A,D,F,B,C);


        //Test avec A*

        AStarPlanner astarPlanner = new AStarPlanner(initialState, actions , goal , heuristic);
        astarPlanner.activateNodeCount(true);
        List<Action> astarPlan = astarPlanner.plan();

        System.out.println("=== A* sur le graphe du cours (a vers c) ===");
        System.out.println("Valeurs heuristiques : (e,4), (a,3), (d,2), (f,1), (b,2), (c,0)");
        if (astarPlan != null) {
            System.out.println("Plan trouvé : " + astarPlan);
            
            // Calculer le coût total
            int coutTotal = 0;
            for (Action action : astarPlan) {
                coutTotal += action.getCost();
            }
            System.out.println("Coût total du plan : " + coutTotal);
        } else {
            System.out.println("Pas de solution trouvée.");
        }
        System.out.println("Nœuds explorés avec A* : " + astarPlanner.getNoeudsExploreCount());

    }

}