package modelling;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

public class  UnaryConstraint implements Constraint
{
    private  Variable v;
    private Set<Object> s;

    public UnaryConstraint(Variable v, Set<Object> s)
    {
        this.v=v;
        this.s=Set.copyOf(s);
    }

    @Override
    public Set<Variable> getScope() 
    {
      Set<Variable> scope = new HashSet<>();
      scope.add(v);
      return scope;
    }

    @Override 
    public boolean isSatisfiedBy(Map<Variable, Object> cstSatisfaite)
    {
        if(!cstSatisfaite.containsKey(v))
        {
            throw new  IllegalArgumentException("La variable doit avoir une valeur");
        }
        Object val = cstSatisfaite.get(v);
        return s.contains(val);
    }

}