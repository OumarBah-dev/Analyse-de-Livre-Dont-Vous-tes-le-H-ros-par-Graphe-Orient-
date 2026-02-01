package modelling;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;


public class DifferenceConstraint implements Constraint 
{
    private Variable v1;
    private Variable v2;

    public DifferenceConstraint(Variable v1, Variable v2)
    {
        this.v1=v1;
        this.v2=v2;
    }

    @Override 
    public Set<Variable> getScope() 
    {
        Set<Variable> scope = new HashSet<>();
        scope.add(v1);
        scope.add(v2);
        return scope;
    }
 
        
    

    @Override 
    public boolean isSatisfiedBy(Map<Variable,Object> cstSatisfaite)
    {
        if(!cstSatisfaite.containsKey(v1) || !cstSatisfaite.containsKey(v2))
        {
            throw new IllegalArgumentException("Toutes les variables du scope  doivent avoir une valeur");
        }
        Object val1 = cstSatisfaite.get(v1);
        Object val2 = cstSatisfaite.get(v2);

        return !val1.equals(val2);


    }
}