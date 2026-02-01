package blocksworld;

import modelling.Constraint;
import modelling.Variable;
import modelling.Implication;
import java.util.HashSet;
import java.util.Set;

/**
 * Contraintes pour assurer qu'une configuration est croissante :
 * Un bloc ne peut etre positionne que sur un bloc de numero plus petit
 * ou directement sur la table
*/


public class ContraintesCroissantes 
{
    private final BlocksWorldVariables variablesMonde;
    private final Set<Constraint>  contraintes;

    public ContraintesCroissantes(BlocksWorldVariables variablesMonde)
    {
        this.variablesMonde = variablesMonde;
        this.contraintes = new HashSet<>();
        creerContraintesCroissantes();

    }

    private void creerContraintesCroissantes()
    {
        int numBlocs = variablesMonde.getNumBlocs();

        for(int b = 0; b < numBlocs ; b++)
        {
            Variable varSur = variablesMonde.getVariableSur(b);

            for (int autreBloc = 0 ; autreBloc < numBlocs ; autreBloc++)
            {
                if(autreBloc != b)
                {
                    if(autreBloc >= b)
                    {
                        Constraint contrainte  = new Implication (varSur , Set.of(autreBloc) , varSur, Set.of());
                        contraintes.add(contrainte); 
                    }
                }
            }
        }
    }

    public Set<Constraint> getContraintes()
    {
        return new HashSet<>(this.contraintes);
    }

    @Override
    public String toString()
    {
        return "ContraintesCroissantes[contraintes=" + contraintes.size() + "]";
    }


}