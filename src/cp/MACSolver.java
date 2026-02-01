package cp;

import modelling.Variable;
import modelling.Constraint;
import java.util.*;


/**
 * Solveur du csp utilisant l 'algorithme
 * qui maintient la coherence d'arc pendant l'exploration 
*/


public class MACSolver extends AbstractSolver
{
   /**
     * Constructeur du solveur
     * @param  variables Ensemble des variables
     * @param  constraints Ensemble des contraintes du CSP
   */

   public MACSolver(Set<Variable> variables , Set<Constraint> constraints)
   {
      super(variables, constraints);
   }

   @Override 
   public Map<Variable, Object> solve()
   {
      Map<Variable , Set<Object>> domains =new HashMap<>();
      for(Variable variable : variables )
      {
         domains.put(variable , new HashSet<>(variable.getDomain()));
      }

      Map<Variable,Object>  instanctiation = new HashMap<>();

      // Ordonner les variables pour un comportement déterministe
      List<Variable> orderedVariables = new ArrayList<>(variables);
      orderedVariables.sort((v1, v2) -> v1.getName().compareTo(v2.getName()));
      LinkedList<Variable>  unassignedVariables = new LinkedList<>(orderedVariables);
      return mac(instanctiation , unassignedVariables, domains);

   }


   /**
    * Implementation de l'Algo MAC
    * @param instantiation partielle courante
    * @param unassignedVariables liste des variables non encore instanciees
    * @param domains Domaines courants des varibales (seront modifies)
    * @return une solution si elle existe , nul sinon 
   */

   private Map<Variable,Object> mac(Map<Variable,Object> instantiation , LinkedList<Variable> unassignedVariables , Map<Variable, Set<Object>> domains )
   {

      if(unassignedVariables.isEmpty())
      {
         return new HashMap<>(instantiation);
      }

      Map<Variable,Set<Object>> domainsBackup = new HashMap<>();
      for(Map.Entry<Variable ,Set<Object>>  entry : domains.entrySet())
      {
         domainsBackup.put(entry.getKey(), new HashSet<>(entry.getValue()));
      } 

      // Reduction des domaines par l'arc coherence

      ArcConsistency ac =  new ArcConsistency(constraints);
      if(!ac.ac1(domains))
      {
         return null;
      }

      Variable xi = unassignedVariables.poll();

      for(Object vi : new HashSet<>(domains.get(xi)))
      {
         Map<Variable,Object> newInstantiation = new HashMap<>(instantiation);
         newInstantiation.put(xi,vi);
         if(isConsistent(newInstantiation))
         {
            Map<Variable,Object> resultat = mac(newInstantiation , unassignedVariables, domains);
            if(resultat != null)
            {
               return resultat;
            }
         } 

         for(Map.Entry<Variable , Set<Object>> entry : domainsBackup.entrySet())
         {
            domains.put(entry.getKey() , new HashSet<>(entry.getValue()));
         }
      }

      unassignedVariables.addFirst(xi);
      return null;
   } 
}
