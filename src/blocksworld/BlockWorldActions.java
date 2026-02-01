package blocksworld;

import planning.Action;
import planning.BasicAction;
import modelling.Variable;
import java.util.*;

/**
 * Classe permettant de générer toutes les actions possibles dans le monde des blocs.
 * Gestion correcte des indices de piles
 */
public class BlockWorldActions
{
    private final int numBlocs;
    private final int numPiles;
    private final BlocksWorldVariables variablesMonde;

    public BlockWorldActions(int numBlocs, int numPiles)
    {
        if(numBlocs <= 0 || numPiles <= 0)
        {
            throw new IllegalArgumentException("Le nombre de blocs et de piles doit être positif");
        }

        this.numBlocs = numBlocs;
        this.numPiles = numPiles;
        this.variablesMonde = new BlocksWorldVariables(numBlocs, numPiles);
    }

    /**
     * Genere toutes les actions possibles pour deplacer les blocs
     * CORRIGÉ : Boucles corrigées pour éviter les indices invalides
     */
    public Set<Action> genererToutesLesActions()
    {
        Set<Action> actions = new HashSet<>();

        // Action 1: déplacer un bloc b du dessus d'un bloc b' vers un autre bloc b''
        for(int b = 0; b < numBlocs; b++)
        {
            for(int bPrime = 0; bPrime < numBlocs; bPrime++)
            {
                if(b != bPrime)
                {
                    for(int bDoublePrime = 0; bDoublePrime < numBlocs; bDoublePrime++)
                    {
                        if(b != bDoublePrime && bPrime != bDoublePrime)
                        {
                            actions.add(creerActionDeplacementBlocVersBloc(b, bPrime, bDoublePrime));
                        }
                    }
                }
            }
        }

        // Action 2: déplacer un bloc b du dessus d'un bloc b' vers une pile vide p
        for(int b = 0; b < numBlocs; b++)
        {
            for(int bPrime = 0; bPrime < numBlocs; bPrime++)
            {
                if(b != bPrime)
                {
                    for(int p = 0; p < numPiles; p++)
                    {
                        actions.add(creerActionDeplacementBlocVersPileVide(b, bPrime, p));
                    }
                }
            }
        }

        // Action 3: déplacer un bloc b du dessous d'une pile p vers le dessus d'un bloc b'
        for(int b = 0; b < numBlocs; b++)
        {
            for(int p = 0; p < numPiles; p++)
            {
                for(int bPrime = 0; bPrime < numBlocs; bPrime++)
                {
                    if(b != bPrime)
                    {
                        actions.add(creerActionDeplacementBlocDepuisPileVersBloc(b, p, bPrime));
                    }
                }
            }
        }

        // Action 4: déplacer un bloc b du dessous d'une pile p vers une pile vide p'
        for(int b = 0; b < numBlocs; b++)
        {
            for(int p = 0; p < numPiles; p++)
            {
                for(int pPrime = 0; pPrime < numPiles; pPrime++)
                {
                    if(p != pPrime)
                    {
                        actions.add(creerActionDeplacementBlocDepuisPileVersPileVide(b, p, pPrime));
                    }
                }
            }
        }

        System.out.println("Actions générées: " + actions.size());
        return actions;
    }

    /**
     * Crée une action pour déplacer un bloc `b` du dessus d'un bloc `b'` vers un autre bloc `b''`.
     */
    private Action creerActionDeplacementBlocVersBloc(int b, int bPrime, int bDoublePrime)
    {
        Map<Variable, Object> preconditions = new HashMap<>();
        Map<Variable, Object> effets = new HashMap<>();

        preconditions.put(variablesMonde.getVariableSur(b), bPrime);
        preconditions.put(variablesMonde.getVariableFixe(b), false);
        preconditions.put(variablesMonde.getVariableFixe(bDoublePrime), false);

        effets.put(variablesMonde.getVariableSur(b), bDoublePrime);
        effets.put(variablesMonde.getVariableFixe(bPrime), false);
        effets.put(variablesMonde.getVariableFixe(bDoublePrime), true);

        return new BasicAction(preconditions, effets, 1);
    }

    /**
     * Crée une action pour déplacer un bloc `b` du dessus d'un bloc `b'` vers une pile vide `p`.
     * CORRIGÉ : Préconditions et effets corrigés
     */
    private Action creerActionDeplacementBlocVersPileVide(int b, int bPrime, int p)
    {
        Map<Variable, Object> preconditions = new HashMap<>();
        Map<Variable, Object> effets = new HashMap<>();

        preconditions.put(variablesMonde.getVariableSur(b), bPrime);
        preconditions.put(variablesMonde.getVariableFixe(b), false);
        preconditions.put(variablesMonde.getVariableLibre(p), true);

        effets.put(variablesMonde.getVariableSur(b), -(p + 1));
        effets.put(variablesMonde.getVariableFixe(bPrime), false);
        effets.put(variablesMonde.getVariableLibre(p), false);

        return new BasicAction(preconditions, effets, 1);
    }

    /**
     * Crée une action pour déplacer un bloc `b` du dessous d'une pile `p` vers le dessus d'un bloc `b'`.
     */
    private Action creerActionDeplacementBlocDepuisPileVersBloc(int b, int p, int bPrime)
    {
        Map<Variable, Object> preconditions = new HashMap<>();
        Map<Variable, Object> effets = new HashMap<>();

        preconditions.put(variablesMonde.getVariableSur(b), -(p + 1));
        preconditions.put(variablesMonde.getVariableFixe(b), false);
        preconditions.put(variablesMonde.getVariableFixe(bPrime), false);
        preconditions.put(variablesMonde.getVariableLibre(p), false);

        effets.put(variablesMonde.getVariableSur(b), bPrime);
        effets.put(variablesMonde.getVariableFixe(bPrime), true);
        effets.put(variablesMonde.getVariableLibre(p), true);

        return new BasicAction(preconditions, effets, 1);
    }

    /**
     * Crée une action pour déplacer un bloc `b` du dessous d'une pile `p` vers une pile vide `p'`.
     */
    private Action creerActionDeplacementBlocDepuisPileVersPileVide(int b, int p, int pPrime)
    {
        Map<Variable, Object> preconditions = new HashMap<>();
        Map<Variable, Object> effets = new HashMap<>();

        preconditions.put(variablesMonde.getVariableSur(b), -(p + 1));
        preconditions.put(variablesMonde.getVariableFixe(b), false);
        preconditions.put(variablesMonde.getVariableLibre(pPrime), true);

        effets.put(variablesMonde.getVariableSur(b), -(pPrime + 1));
        effets.put(variablesMonde.getVariableLibre(p), true);
        effets.put(variablesMonde.getVariableLibre(pPrime), false);

        return new BasicAction(preconditions, effets, 1);
    }

    // Getters
    public int getNumBlocs() {
        return numBlocs;
    }

    public int getNumPiles() {
        return numPiles;
    }

    public BlocksWorldVariables getVariablesMonde() {
        return variablesMonde;
    }
}