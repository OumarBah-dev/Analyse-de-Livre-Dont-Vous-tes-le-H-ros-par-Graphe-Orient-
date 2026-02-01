package cp;


import modelling.Variable;
import modelling.Constraint;
import java.util.Set;
import java.util.Iterator;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;


/**
 * Classe pour gerer la coherence d'arc pour les contraintes unaires et binaires
*/


public class ArcConsistency 
{
    private  final Set<Constraint> constraints;
    
    /**
     * Constructeur de ArConsistancy
     * @param constraints Ensemble des contraintes (doivent etre unciare ou bianire)
     * @throws IllegalArgumentException si une contrainte n'est ni unaire ni binaire
     * 
    */


   public ArcConsistency(Set<Constraint> constraints)
   {
      //Verifier que toutes les contraintes sont unaires ou binaires

       for(Constraint constraint : constraints)
       {
          Set<Variable> scope = constraint.getScope();
          int scopeSize  =   scope.size();
          if(scopeSize != 1 && scopeSize != 2)
          {
            throw new IllegalArgumentException("Les contraintes doivent etre unaires ou binaires");
          }
       }

       this.constraints = constraints;
   }

   /**
    * Getter pour les contraintes
    * @return l'ensemble des contraintes
   */

   public Set<Constraint>  getConstraints()
   {
      return constraints;
   }


   /**
    * @param domains Map des domaines des variables (modifiee en place)
    * return false si au moins un domaine est vide apres filtrage, true sinon
   */


   public boolean  enforceNodeConsistency(Map<Variable , Set<Object>> domains)
   {
       // Stocker les domaines vides avant de commencer
       boolean hasEmptyDomain = false;

       for(Variable variable : domains.keySet())
       {
            Set<Object>  domain = domains.get(variable);
            if(domain == null)
            {
               continue;
            }
            // creer un ensemble temporaire pour stocker les valeurs a supprimer
            Set<Object> valuesToRemove = new HashSet<>();
            for(Object value : domain)
            {
                Map<Variable,Object> instantiation = Map.of(variable, value);

                for(Constraint constraint : constraints)
                {
                    Set<Variable> scope = constraint.getScope();

                    if(scope.size() == 1 && scope.contains(variable))
                    {

                        if(!constraint.isSatisfiedBy(instantiation))
                        {
                            valuesToRemove.add(value);
                            break;
                        }
                    }

                }


            }

            domain.removeAll(valuesToRemove);
            if(domain.isEmpty())
            {
                hasEmptyDomain = true;
            }
       }


       // Verifier finalement si aucun doamine n'est vide

       for(Set<Object> domain : domains.values())
       {
           if(domain.isEmpty())
           {
              return false;
           }
       }

       return !hasEmptyDomain;
   }



   /**
    * Implementation de l 'Algo Revise
    * @param v1 premiere variable
    * @param D1 Domaine de la premiere variable (modifie en place)
    * @param V2 Deuxieme Variable 
    * @param D2 Domaine de la deuxieme variable
    * @return true si au moins une valeur a ete supprimee de D1 , false sinon
    */


    public boolean revise(Variable v1 , Set<Object> D1 , Variable v2 , Set<Object> D2)
    {
       boolean deleted = false;

       Set<Object> valuesToRemove = new HashSet<>();

       for(Object vi : D1)
       {
           boolean viable = false;
           for(Object vj : D2)
           {
              boolean allSatisfied = true;

               for(Constraint constraint: constraints)
                {
                   Set<Variable> scope = constraint.getScope();

                   if(scope.size() == 2 && scope.contains(v1) && scope.contains(v2))
                   {
                       Map<Variable,Object> instantiation = new HashMap<>();
                       instantiation.put(v1, vi);
                       instantiation.put(v2,vj);

                       if(!constraint.isSatisfiedBy(instantiation))
                       {
                          allSatisfied = false;
                          break;
                       } 
                   }
                }

                if(allSatisfied)
                {
                    viable = true;
                    break;
                }
            }

            if(!viable)
            {
                valuesToRemove.add(vi);
                deleted = true;
            }
        }

        D1.removeAll(valuesToRemove);

        return deleted;
    }



    /**
     * Implementation  de l'algo AC1
     * @param domain Map  des domaines des variables (modifiee en place)
     * @return false si au moins un domaine est vide apres filtrage , true sinon 
    */


    public  boolean ac1(Map<Variable, Set<Object>> domains)
    {

        if(!enforceNodeConsistency(domains))
        {
            return false;
        }

        boolean change ;

        do
        {
           change = false;
           
           for (Variable xi : domains.keySet())
           {
               for(Variable xj : domains.keySet())
               {
                   if(!xi.equals(xj))
                   {
                      Set<Object> domainXi = domains.get(xi);
                      Set<Object> domainXj = domains.get(xj);

                       if(revise(xi, domainXi, xj , domainXj))
                       {
                         change = true;
                       }
                   }
               }
           }
        } while(change);
        

        for(Set<Object> domain : domains.values())
        {
            if(domain.isEmpty())
            {
                return false;
            }

        }

        return true;
    } 



}

