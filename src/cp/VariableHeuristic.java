package cp;

import modelling.Variable;
import java.util.Set;
import java.util.Map;

/**
 * Interface pour les heuristiques de selections de variables
 * Determine quelle variable choisir en priorite lors de la resolution du csp
*/

public interface VariableHeuristic
{
   /**
    * Selectionne la meilleure variable selon l'heuristique
    * @param variables Ensembles de variables candidantes
    * @param domains Domaines courants des variables 
    * @return la variable consideree comme la meilleure selon l'heuristique
    */

   Variable best(Set<Variable> variables , Map<Variable,Set<Object>> domains);
}
