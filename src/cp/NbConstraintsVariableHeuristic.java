package cp;

import modelling.Variable;
import modelling.Constraint;
import java.util.Set;
import java.util.Map;

/**
 * Heuristique de selection de variable basee sur le nombre de contraintes
 * Choisit la variable impliquee dans le plus ou le moins de contraintes
*/


public class NbConstraintsVariableHeuristic implements VariableHeuristic
{
    private final Set<Constraint> constraints;
    private final boolean most;

    /**
     * @param constaints Ensemble des contraintes du probleme
     * @param most true pour preferer les variables les plus contraintes (degre max)
     * False pour preferer les variables les moins contraintes (degre min)
    */

    public NbConstraintsVariableHeuristic(Set<Constraint> constraints , boolean most)
    {
        this.constraints = constraints;
        this.most = most;

    }

    @Override 
    public Variable best(Set<Variable> variables , Map<Variable, Set<Object>> domains)
    {
        if(variables.isEmpty())
        {
            return null;
        }

        Variable bestVariable = null;

        int bestCount = most ? -1 : Integer.MAX_VALUE;

        for(Variable variable : variables)
        {
           int  constaintCount = countConstraintsInvolving(variable);
           if(most)
           {
              // cherche le maximum
                if(constaintCount > bestCount)
                {
                   bestCount = constaintCount;
                   bestVariable = variable;

                }
            }
            else 
            {
                // cherche le minimum
                if(constaintCount < bestCount)
                {
                    bestCount = constaintCount;
                    bestVariable = variable;
                }
            }

        }

        return bestVariable;

    }

    /**
     * Compte le nombre de contraintes impliquant une variable donnee
     * @param variable La variable a considerer
     * @return le nombre de contraintes impliquqant cette variable
    */

   private int countConstraintsInvolving(Variable variable)
   {
       int count =0;
       for(Constraint constraint : constraints)
       {
           if(constraint.getScope().contains(variable))
           {
              count++;
           }
       }

       return count;
   }

}
