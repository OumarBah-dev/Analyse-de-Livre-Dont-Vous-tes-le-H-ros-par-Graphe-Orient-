package cp;

import modelling.Variable;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * Heuristique d'ordonnancement des valeurs aleatoire
 * Melange les valeurs  du domaine de maniere aleatoire 
*/

public class RandomValueHeuristic implements ValueHeuristic
{
    private final Random random;

    /**
     * @param random Generateur aleatoire pour le melange
    */
    public RandomValueHeuristic(Random random)
    {
        this.random = random;
    } 

    @Override 
    public List<Object> ordering(Variable variable , Set<Object> domain)
    {
        // creation une liste a partir du domaine

        List<Object> values = new ArrayList<>(domain);

        // Melanger la liste aleatoirement
        Collections.shuffle(values , random);

        return values;
    }
}