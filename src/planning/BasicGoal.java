package planning;

import java.util.Map;
import java.util.Set;
import modelling.Variable;


public class BasicGoal implements Goal 
{
    private final Map<Variable, Object> instanciationPartielle;
    public BasicGoal(Map<Variable,Object> instanciationPartielle)
    {
        this.instanciationPartielle=Map.copyOf(instanciationPartielle);// copie immuable
    }

    @Override 

    public boolean isSatisfiedBy(Map<Variable, Object> state )
    {
        for(Map.Entry<Variable, Object> entry : instanciationPartielle.entrySet())
        {
            Variable var = entry.getKey();
            Object valExcept = entry.getValue();
            if(!state.containsKey(var))
            {
                return false; // la variable n est pas dans l etat 
            }
            if(!state.get(var).equals(valExcept))
            {
                return false; // la valeur ne correpond pas
            }
        } 
        return true; // toutes les conditions sont respectees
    }


    public Set<Variable> getScope()
    {
        return instanciationPartielle.keySet();
    }
}