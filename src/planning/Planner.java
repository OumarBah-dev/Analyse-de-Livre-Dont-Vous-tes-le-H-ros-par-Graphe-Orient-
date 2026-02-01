package planning;

import modelling.Variable;
import java.util.Map;
import java.util.Set;
import java.util.List;


public interface Planner
{
    List<Action> plan(); // retourne une liste d actions si un plan existe , sinon null
    Map<Variable,Object> getInitialState();
    Set<Action> getActions(); // retourne l ensemble des actions possibles
    Goal getGoal(); /// retourne le but a atteindre

    
}