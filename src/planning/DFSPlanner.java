package planning;

import modelling.Variable;
import java.util.*;

public class DFSPlanner implements Planner
{
    private final Map<Variable,Object> initialState;
    private final Set<Action> actions;
    private final Goal goal;

    // Attributs pour la sonde
    private boolean countNodes = false;
    private int noeudsExplores = 0;

    public DFSPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal)
    {
        this.initialState = new HashMap<>(initialState);
        this.actions = new HashSet<>(actions);
        this.goal = goal;
    }

    @Override 
    public Map<Variable,Object> getInitialState()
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
        // Initialisation selon l'algorithme DFS du cours
        Stack<Action> planStack = new Stack<>();
        Set<Map<Variable,Object>> closed = new HashSet<>();
        closed.add(initialState);

        // Appel à la fonction DFS récursive
        Stack<Action> result = dfs(initialState, planStack, closed);
        
        if (result != null)
        {
            // Convertir la pile en liste
            return new ArrayList<>(result);
        }
        return null;
    }

    // Fonction DFS récursive selon l'algorithme du cours
    private Stack<Action> dfs(Map<Variable,Object> instantiation, Stack<Action> plan, Set<Map<Variable,Object>> closed)
    {
        if (countNodes) noeudsExplores++;

        // Ligne 1-2: Test du but
        if (goal.isSatisfiedBy(instantiation))
        {
            // Retourner une copie du plan
            Stack<Action> copy = new Stack<>();
            copy.addAll(plan);
            return copy;
        }

        // Lignes 4-18: Explorer les actions
        for (Action action : actions)
        {
            // Ligne 5: Test d'applicabilité
            if (action.isApplicable(instantiation))
            {
                // Ligne 6: Appliquer l'action
                Map<Variable,Object> next = action.successor(instantiation);

                // Ligne 7: Vérifier si next n'est pas dans closed
                if (!closed.contains(next))
                {
                    // Ligne 8: Ajouter l'action au plan
                    plan.push(action);

                    // Ligne 9: Ajouter next à closed
                    closed.add(next);

                    // Ligne 10: Appel récursif
                    Stack<Action> subplan = dfs(next, plan, closed);

                    // Ligne 11-12: Si une solution est trouvée
                    if (subplan != null)
                    {
                        return subplan;
                    }
                    else
                    {
                        // Ligne 14: Retirer l'action du plan (backtrack)
                        plan.pop();
                    }
                }
            }
        }

        // Ligne 19: Retourner vide si pas de solution
        return null;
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