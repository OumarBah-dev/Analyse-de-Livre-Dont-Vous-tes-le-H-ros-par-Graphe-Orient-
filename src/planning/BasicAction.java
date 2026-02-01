package planning;
import java.util.HashMap;
import java.util.Map;
import modelling.Variable;


public class BasicAction implements Action 
{
    private final Map<Variable,Object> precondition;
    private final Map<Variable,Object> effet;
    private final int cost;

    public BasicAction(Map<Variable ,Object> precondition , Map<Variable,Object> effet, int cost)
    {
        this.precondition=precondition;
        this.effet=effet;
        this.cost=cost;

    }


    @Override

    public boolean isApplicable(Map<Variable, Object> state)
    {
        //verifier que toutes les preconditions sont respectees
        for(Map.Entry<Variable,Object> entry : precondition.entrySet())
        {
            Variable var = entry.getKey();
            Object valExcept = entry.getValue();
            if(!state.containsKey(var) || !state.get(var).equals(valExcept))
            {
                return false;
            }
        }
        return true;
    }

    @Override 

    public Map<Variable , Object> successor(Map<Variable,Object> state)
    {
        // copier l etat 
        Map<Variable,Object> newState = new HashMap<>(state);
        //appliquer les effets
        for(Map.Entry<Variable,Object> entry : effet.entrySet())
        {
            newState.put(entry.getKey(),entry.getValue());
        }
        return newState;
    }

    @Override
    public String toString() 
    {
       return "Action(" + precondition + " -> " + effet + ", coût=" + cost + ")";
    }



    @Override 
    public int getCost()
    {
        return cost;
    }

    

}