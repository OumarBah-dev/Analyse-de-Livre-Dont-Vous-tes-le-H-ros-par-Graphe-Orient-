package cp;

import modelling.Variable;
import modelling.Constraint;
import java.util.Map;
import java.util.Set;


/**
 * Classe abstraite de base pour les solveurs de constraintes
*/

public abstract class AbstractSolver implements Solver 
{
  protected final Set<Variable> variables;
  protected final Set<Constraint> constraints;
  /**
    *Constructeur 
    *
    * @param variables l ensemble des variables du problemes
    * @param constraints l ensemble des contraintes du probleme 
  */

  public AbstractSolver(Set<Variable> variables, Set<Constraint> constraints)
  {
    this.variables = variables;
    this.constraints = constraints;
  }

  public Set<Variable> getVariable()
  {
    return variables;
  }

  public Set<Constraint> getConstraints()
  {
    return constraints;
  }

  public boolean isConsistent(Map<Variable, Object> instantiation)
  {
    for (Constraint c : constraints)
    {
      Set<Variable> scope = c.getScope();
            
      // Vérifier si toutes les variables du scope sont instanciées
      boolean allInstantiated = true;
      for (Variable var : scope)
      {
        if (!instantiation.containsKey(var))
        {
          allInstantiated = false;
          break;
        }
      }
            
      // Si toutes les variables du scope sont instanciées, vérifier la contrainte
      if (allInstantiated)
      {
        if (!c.isSatisfiedBy(instantiation))
        {
          return false;
        }
      }
    }
    return true;
  }
}