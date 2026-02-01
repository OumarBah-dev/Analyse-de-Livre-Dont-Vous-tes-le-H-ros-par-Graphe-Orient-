package blocksworld;

import modelling.Variable;
import planning.Heuristic;
import java.util.Map;

/**
 * Heuristique basée sur la distance de Manhattan entre les positions actuelles des blocs et leurs positions finales.
 * La distance de Manhattan est la somme des différences absolues de leurs positions.
*/
public class HeuristiqueDistanceManhattan implements Heuristic 
{
    private final BlocksWorldVariables variablesMonde;

    public  HeuristiqueDistanceManhattan(BlocksWorldVariables variablesMonde)
    {
        this.variablesMonde = variablesMonde;
    }

    @Override 
    public float estimate(Map<Variable , Object> state)
    {
        float distanceTotale =0;

        for(int b =0 ; b < variablesMonde.getNumBlocs() ; b++)
        {
            Variable varSur = variablesMonde.getVariableSur(b);
            Object positionActuelle = state.get(varSur);
            distanceTotale += calculerDistanceManhattan(positionActuelle , getPositionFinale(b));
    
        }
        return distanceTotale;
    }

    private  float calculerDistanceManhattan(Object positionActuelle , Object positionFinale)
    {
        int positionActuelleInt = (int) positionActuelle;
        int positionFinaleInt = (int) positionFinale;
        return Math.abs(positionActuelleInt - positionFinaleInt);
    }
    
    private Object getPositionFinale(int b)
    {
        return -1;
    }

}