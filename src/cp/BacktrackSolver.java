package cp;

import modelling.Variable;
import modelling.Constraint;
import java.util.*;

/**
 * Solveur de CSP utilisant l'algorithme de backtracking (retour arrière).
 * Explore l'espace de recherche de manière récursive en instanciant
 * les variables une par une et en vérifiant la cohérence à chaque étape.
*/

public class BacktrackSolver extends AbstractSolver 
{
    /**
     * Constructeur du solveur Backtrack.
     * 
     * @param variables   Ensemble des variables du CSP
     * @param constraints Ensemble des contraintes du CSP
    */
    public BacktrackSolver(Set<Variable> vars, Set<Constraint> constraints)
    {
        super(vars, constraints);
    }
   /**
     * Résout le problème de satisfaction de contraintes en utilisant
     * l'algorithme de backtracking.
     * 
     * @return Une solution (instanciation complète cohérente) si elle existe, null sinon
    */



    @Override
    public Map<Variable, Object> solve()
    {
        Map<Variable, Object> instantiation = new HashMap<>();
        // Ordonner les variables pour un comportement déterministe
        List<Variable> orderedVariables = new ArrayList<>(variables);
        orderedVariables.sort((v1, v2) -> v1.getName().compareTo(v2.getName()));
        LinkedList<Variable> unassignedVariables = new LinkedList<>(orderedVariables);
        return backtrack(instantiation, unassignedVariables);
    }



    private Map<Variable, Object> backtrack(Map<Variable, Object> instantiation, 
                                            LinkedList<Variable> unassignedVariables)
    {
        // Condition d'arrêt : si toutes les variables sont instanciées
        if (unassignedVariables.isEmpty())
        {
            return instantiation;
        }
        // Choisir une variable non encore instanciée (retirer de la liste)
        Variable xi = unassignedVariables.poll();
         
        // Essayer chaque valeur du domaine de xi
        for (Object vi : xi.getDomain())
        {
            // Créer une nouvelle instanciation N = I ∪ {(xi, vi)}
            Map<Variable, Object> newInstantiation = new HashMap<>(instantiation);
            newInstantiation.put(xi, vi);

            // Vérifier la cohérence de la nouvelle instanciation
            if (isConsistent(newInstantiation))
            { 
                  // Appel récursif avec la nouvelle instanciation
                Map<Variable, Object> resultat = backtrack(newInstantiation, unassignedVariables);
                 
                // Si une solution est trouvée, la retourner
                if (resultat != null)
                {
                    return resultat;
                }
            }
        }
        // Remettre la variable dans la liste (backtrack)
        unassignedVariables.addFirst(xi);

        // Aucune solution trouvée avec cette branche
        return null;
    }
}