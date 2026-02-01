package blocksworld;

import modelling.Variable;
import planning.Heuristic;
import java.util.Map;


/**
 * Heuristique basée sur le nombre de blocs mal positionnés.
 * Cette heuristique compte le nombre de blocs qui ne sont pas à leur position finale.
*/

public class  HeuristiqueBlocsMalPositionnes implements Heuristic 
{
    private final BlocksWorldVariables variablesMonde;
    public  HeuristiqueBlocsMalPositionnes(BlocksWorldVariables variablesMonde)
    {
        this.variablesMonde = variablesMonde;
    }

    @Override
    public float estimate(Map<Variable , Object> state)
    {
        int malPositionnes =0;
        for(int b =0 ; b< variablesMonde.getNumBlocs();b++)
        {
            Variable varSur = variablesMonde.getVariableSur(b);
            Object positionActuelle = state.get(varSur);

            if(positionActuelle != getPositionFinale(b))
            {
                malPositionnes++;
            }
        }

        return malPositionnes;
    }
    
    /**
     * Détermine la position finale du bloc b dans l'objectif.
     * Pour cet exemple, on place les blocs sur la table (représentée par -1).
    */

    private Object getPositionFinale(int b)
    {
        return -1;
    }
}