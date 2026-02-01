package planning;

import modelling.Variable;
import java.util.*;

public class AStarPlanner implements Planner 
{
    private final Map<Variable, Object> initialState;
    private final Set<Action> actions;
    private final Goal goal;
    private final Heuristic heuristic;

    // Attributs pour la sonde
    private boolean countNodes = false;
    private int noeudsExplores = 0;

    public AStarPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal, Heuristic heuristic)
    {
        this.initialState = new HashMap<>(initialState);
        this.actions = new HashSet<>(actions);
        this.goal = goal;
        this.heuristic = heuristic;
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
        // Structures selon l'algorithme A* du cours
        Set<Map<Variable, Object>> open = new HashSet<>();
        Map<Map<Variable, Object>, Map<Variable, Object>> father = new HashMap<>();
        Map<Map<Variable, Object>, Action> plan = new HashMap<>();
        Map<Map<Variable, Object>, Float> distance = new HashMap<>();
        Map<Map<Variable, Object>, Float> value = new HashMap<>();

        // Lignes 1-4: Initialisation
        open.add(initialState);
        father.put(initialState, null);
        distance.put(initialState, 0f);
        value.put(initialState, heuristic.estimate(initialState));

        // Ligne 5: Boucle principale
        while (!open.isEmpty())
        {
            // Ligne 6: Choisir l'état avec la valeur f minimale (fonction argmin)
            Map<Variable, Object> instantiation = argmin(open, value);

            // Ligne 7-8: Test du but
            if (goal.isSatisfiedBy(instantiation))
            {
                return getBfsPlan(father, plan, instantiation);
            }
            else
            {
                // Ligne 10: Retirer de open
                open.remove(instantiation);

                if (countNodes) noeudsExplores++;

                // Lignes 11-25: Explorer les actions
                for (Action action : actions)
                {
                    // Ligne 12: Test d'applicabilité
                    if (action.isApplicable(instantiation))
                    {
                        // Ligne 13: Appliquer l'action
                        Map<Variable, Object> next = action.successor(instantiation);

                        // Ligne 14-16: Initialiser distance si nécessaire
                        if (!distance.containsKey(next))
                        {
                            distance.put(next, Float.POSITIVE_INFINITY);
                        }

                        // Ligne 17-22: Mise à jour si meilleur chemin trouvé
                        if (distance.get(next) > distance.get(instantiation) + action.getCost())
                        {
                            distance.put(next, distance.get(instantiation) + action.getCost());
                            value.put(next, distance.get(next) + heuristic.estimate(next));
                            father.put(next, instantiation);
                            plan.put(next, action);
                            open.add(next);
                        }
                    }
                }
            }
        }

        // Ligne 28: Retourner vide si pas de solution
        return null;
    }

    // Fonction argmin pour trouver l'état avec la valeur f minimale
    private Map<Variable, Object> argmin(Set<Map<Variable, Object>> open,Map<Map<Variable, Object>, Float> value)
    {
        Map<Variable, Object> best = null;
        float bestValue = Float.POSITIVE_INFINITY;
        
        for (Map<Variable, Object> state : open) 
        {
            float val = value.get(state);
            if (val < bestValue) 
            {
                bestValue = val;
                best = state;
            }
        }
        return best;
    }

    // Fonction get-bfs-plan (même que BFS selon le cours)
    private List<Action> getBfsPlan(Map<Map<Variable, Object>, Map<Variable, Object>> father,Map<Map<Variable, Object>, Action> plan, Map<Variable, Object> goalState)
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