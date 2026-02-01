package planning;

import modelling.Variable;
import java.util.*;

public class BFSPlanner implements Planner
{
    private final Map<Variable,Object> initialState;
    private final Set<Action> actions;
    private final Goal goal;

    // Attributs pour la sonde
    private boolean countNodes = false;
    private int noeudsExplores = 0;

    public BFSPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal)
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
        // Structures selon l'algorithme BFS du cours
        Map<Map<Variable,Object>, Map<Variable,Object>> father = new HashMap<>();
        Map<Map<Variable,Object>, Action> plan = new HashMap<>();
        Set<Map<Variable,Object>> closed = new HashSet<>();
        Queue<Map<Variable,Object>> open = new LinkedList<>();

        // Lignes 4-5: Initialisation
        open.add(initialState);
        father.put(initialState, null);

        // Ligne 6-8: Test du but sur l'état initial
        if (goal.isSatisfiedBy(initialState))
        {
            return new ArrayList<>();
        }

        // Ligne 9: Boucle principale
        while (!open.isEmpty())
        {
            // Ligne 10: Retirer le premier élément de la queue
            Map<Variable,Object> instantiation = open.poll();

            if (countNodes) noeudsExplores++;

            // Ligne 11: Ajouter à closed
            closed.add(instantiation);

            // Lignes 12-25: Explorer les actions
            for (Action action : actions)
            {
                // Ligne 13: Test d'applicabilité
                if (action.isApplicable(instantiation))
                {
                    // Ligne 14: Appliquer l'action
                    Map<Variable,Object> next = action.successor(instantiation);

                    // Ligne 15: Vérifier si next n'est ni dans closed ni dans open
                    if (!closed.contains(next) && !open.contains(next))
                    {
                        // Lignes 16-17: Mémoriser le père et l'action
                        father.put(next, instantiation);
                        plan.put(next, action);

                        // Ligne 18-19: Test du but
                        if (goal.isSatisfiedBy(next))
                        {
                            return getBfsPlan(father, plan, next);
                        }
                        else
                        {
                            // Ligne 21: Ajouter à la queue
                            open.add(next);
                        }
                    }
                }
            }
        }

        // Ligne 27: Retourner vide si pas de solution
        return null;
    }

    // Fonction get-bfs-plan selon le cours
    private List<Action> getBfsPlan(Map<Map<Variable,Object>, Map<Variable,Object>> father,Map<Map<Variable,Object>, Action> plan, Map<Variable,Object> goal)
    {
        LinkedList<Action> bfsPlan = new LinkedList<>();
        Map<Variable,Object> current = goal;

        while (father.get(current) != null)
        {
            bfsPlan.addFirst(plan.get(current));
            current = father.get(current);
        }

        return bfsPlan;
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