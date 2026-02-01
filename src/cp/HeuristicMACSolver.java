package cp;

import modelling.Variable;
import modelling.Constraint;
import java.util.*;

/**
 * Solveur MAC avec heuristiques de selection de variables et d'ordonnancement des valeurs
 * Combine MAC avec des strategies intelligentes pour ameliorer l'efficacite 
*/

public class HeuristicMACSolver extends AbstractSolver
{
    private final VariableHeuristic variableHeuristic;
    private final ValueHeuristic valueHeuristic;

    /**
     * @param variables Ensembles des variables du CSP
     * @param constraints Ensemble des contraintes du CSP
     * @param variableHeuristic Heuristique de selection de variables
     * @param valueHeuristic Heuristique d'ordonnancement des valeurs
    */

   public HeuristicMACSolver(Set<Variable> variables , Set<Constraint> constraints , VariableHeuristic variableHeuristic , ValueHeuristic valueHeuristic)
   {
       super(variables , constraints);
       this.variableHeuristic = variableHeuristic;
       this.valueHeuristic = valueHeuristic;
   }

   @Override 
   public Map<Variable,Object> solve()
   {
       Map<Variable , Set<Object>> domains = new HashMap<>();
       for(Variable variable : variables)
       {
           domains.put(variable , new HashSet<>(variable.getDomain()));
       }
       Map<Variable , Object> instantiation = new HashMap<>();
       return mac(instantiation , new HashSet<>(variables),domains);
   }

   
   private Map<Variable , Object> mac(Map<Variable,Object> instantiation , Set<Variable> unassignedVariables,Map<Variable,Set<Object>> domains)
   {
       if(unassignedVariables.isEmpty())
       {
          return new HashMap<>(instantiation);
       }

       Map<Variable , Set<Object>> domainsBackup = new HashMap<>();
       for(Map.Entry<Variable,Set<Object>> entry : domains.entrySet())
       {
          domainsBackup.put(entry.getKey() , new HashSet<>(entry.getValue()));
       }

        ArcConsistency ac = new ArcConsistency(constraints);
       if(!ac.ac1(domains))
       {
          return null;
       }

       Variable xi = variableHeuristic.best(unassignedVariables, domains);
       if(xi == null)
       {
          return null; 
       }

       unassignedVariables.remove(xi);
       List<Object> ordredValues = valueHeuristic.ordering(xi,domains.get(xi));
       for(Object vi : ordredValues)
       {

           Map<Variable, Object> newInstantiation  = new HashMap<>(instantiation);
           newInstantiation.put(xi,vi);
           if(isConsistent(newInstantiation))
           {
               Map<Variable,Object> resultat = mac(newInstantiation, unassignedVariables , domains);
               if(resultat != null)
               {
                  return resultat;
               }
           }

           for(Map.Entry<Variable, Set<Object>> entry : domainsBackup.entrySet())
           {
              domains.put(entry.getKey(), new HashSet<>(entry.getValue()));
           }
       }

       unassignedVariables.add(xi);

       return null;
   }



}
