package cp;

import modelling.Variable;
import java.util.Set;
import java.util.Map;


/**
 * Heuristique de selection de variable sur la taille  du domaine
 * Minimum Remaining Values - Choisit la variable avec le plus petit domaine 
*/

public class DomainSizeVariableHeuristic implements VariableHeuristic 
{
    private final boolean greatest; // true = plus grands domaines, false = plus petits domaines
    
    public DomainSizeVariableHeuristic(boolean greatest) 
    {
        this.greatest = greatest;
    }

    @Override 
    public Variable best(Set<Variable> variables, Map<Variable, Set<Object>> domains) 
    {

        if (variables.isEmpty()) return null;

        Variable bestVariable = null;
        int bestSize = greatest ? -1 : Integer.MAX_VALUE; 

        for (Variable variable : variables) 
        {
            Set<Object> domain = domains.get(variable);
            if (domain == null) continue;

            int domainSize = domain.size();
            
            if (greatest) 
            {
                // Cherche le domaine le plus GRAND
                if (domainSize > bestSize) 
                {
                    bestSize = domainSize;
                    bestVariable = variable;
                }
            } 
            else 
            {
                // Cherche le domaine le plus PETIT
                if (domainSize < bestSize) 
                {
                    bestSize = domainSize;
                    bestVariable = variable;
                }
            }
        }
        return bestVariable;
    }
}