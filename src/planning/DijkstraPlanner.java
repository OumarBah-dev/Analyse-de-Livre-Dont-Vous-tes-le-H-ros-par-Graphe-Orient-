package planning;

import modelling.Variable;
import java.util.*;

public class DijkstraPlanner implements Planner
{
    private final Map<Variable, Object> initialState;
    private final Set<Action> actions;
    private final Goal goal;

    // Attributs pour la sonde
    private boolean countNodes = false;
    private int noeudsExplores = 0;

    public DijkstraPlanner(Map<Variable, Object> init, Set<Action> acts, Goal g)
    {
        this.initialState = new HashMap<>(init);
        this.actions = new HashSet<>(acts);
        this.goal = g;
    }

    @Override 
    public Map<Variable, Object> getInitialState()
    {
        return initialState;
    }

    @Override 
    public Set<Action> getActions()
    {
        return actions;
    }

    @Override 
    public Goal getGoal()
    {
        return goal;
    }

    @Override
    public List<Action> plan() 
    {
        // Structures selon l'algorithme du cours
        Map<Map<Variable, Object>, Action> plan = new HashMap<>();
        Map<Map<Variable, Object>, Float> distance = new HashMap<>();
        Map<Map<Variable, Object>, Map<Variable, Object>> father = new HashMap<>();
        Set<Map<Variable, Object>> open = new HashSet<>();

        // Initialisation
        father.put(initialState, null);
        distance.put(initialState, 0f);
        open.add(initialState);

        while (!open.isEmpty()) 
        {
            // Ligne 5: choisir l'état avec la distance minimale (fonction argmin)
            Map<Variable, Object> instantiation = argmin(open, distance);
            
            // Ligne 6: retirer de open
            open.remove(instantiation);
            
            if (countNodes) noeudsExplores++;

            // Ligne 7-8: test du but
            if (goal.isSatisfiedBy(instantiation)) 
            {
                return getDijkstraPlan(father, plan, instantiation);
            }

            // Ligne 10-23: explorer les actions
            for (Action action : actions) 
            {
                // Ligne 11: test d'applicabilité
                if (action.isApplicable(instantiation)) 
                {
                    // Ligne 12: appliquer l'action
                    Map<Variable, Object> next = action.successor(instantiation);
                    
                    // Ligne 13-15: initialiser distance si nécessaire
                    if (!distance.containsKey(next)) 
                    {
                        distance.put(next, Float.POSITIVE_INFINITY);
                    }
                    
                    // Ligne 16-21: mise à jour si meilleur chemin trouvé
                    if (distance.get(next) > distance.get(instantiation) + action.getCost()) 
                    {
                        distance.put(next, distance.get(instantiation) + action.getCost());
                        father.put(next, instantiation);
                        plan.put(next, action);
                        open.add(next);
                    }
                }
            }
        }
        
        // Ligne 25: retourner vide si pas de solution
        return null;
    }

    // Fonction argmin pour trouver l'état avec la distance minimale
    private Map<Variable, Object> argmin(Set<Map<Variable, Object>> open, 
                                        Map<Map<Variable, Object>, Float> distance)
    {
        Map<Variable, Object> best = null;
        float bestDistance = Float.POSITIVE_INFINITY;
        
        for (Map<Variable, Object> state : open) 
        {
            float dist = distance.get(state);
            if (dist < bestDistance) 
            {
                bestDistance = dist;
                best = state;
            }
        }
        return best;
    }

    // Ligne 8: get-dijkstra-plan
    private List<Action> getDijkstraPlan(Map<Map<Variable, Object>, Map<Variable, Object>> father,
                                        Map<Map<Variable, Object>, Action> plan,
                                        Map<Variable, Object> goalState)
    {
        List<Action> result = new ArrayList<>();
        Map<Variable, Object> current = goalState;
        
        while (father.get(current) != null) 
        {
            Action action = plan.get(current);
            result.add(action);
            current = father.get(current);
        }
        
        Collections.reverse(result);
        return result;
    }

    // Méthodes sonde
    public void activateNodeCount(boolean activate)
    {
        this.countNodes = activate;
        this.noeudsExplores = 0;
    }

    public int getNoeudsExploreCount()
    {
        return noeudsExplores;
    }
}