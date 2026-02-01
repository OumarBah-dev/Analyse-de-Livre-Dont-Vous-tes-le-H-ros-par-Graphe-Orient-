package modelling;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;


public class Implication implements Constraint 
{
    private Variable v1;
    private Set<Object> s1;
    private Variable v2;
    private Set<Object> s2;

    public Implication( Variable v1, Set<Object> s1 , Variable v2 , Set<Object> s2)
    {
        this.v1= v1;
        this.s1=Set.copyOf(s1);
        this.v2 = v2;
        this.s2 = Set.copyOf(s2);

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

        if(s1.contains(val1))
        {
            return s2.contains(val2);
        }

        else 
        {
            return true;
        }


    }
}
