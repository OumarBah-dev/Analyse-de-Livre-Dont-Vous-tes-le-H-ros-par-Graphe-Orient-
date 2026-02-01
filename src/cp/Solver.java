package cp;

import modelling.Variable;
import modelling.Constraint;
import java.util.Map;

/**
  Interface pour les solveurs de probleme de satisfaction de contraintes (CSP)
  un solveur prend en entree (via son constructeur):
  - un ensemble de variables
  - un ensemble de contraintes
  et fournit une methode solve() pour trouver une solution
  
*/
public interface Solver
{
  Map<Variable , Object>  solve();
}

