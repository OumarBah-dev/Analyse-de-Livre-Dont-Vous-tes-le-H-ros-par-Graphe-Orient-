package cp;

import modelling.Variable;
import java.util.Set;
import java.util.List;


/**
 * Interface pour les heuristiques d'ordonnancement des valeurs
 * Determine l'ordre dans lequel tester les valeurs d'une variable
*/

public interface ValueHeuristic 
{
    /**
     * Ordonne les valeurs d 'un domaine selon l'heuristique
     * @param variable La variable dont on veut ordonner le domaine
     * @param domain   Le domaine de la variable a ordonner
     * @return une liste des valeurs ordonnees (meilleur valeur en premier)
    */

   List<Object> ordering(Variable variable , Set<Object> domain);
}
