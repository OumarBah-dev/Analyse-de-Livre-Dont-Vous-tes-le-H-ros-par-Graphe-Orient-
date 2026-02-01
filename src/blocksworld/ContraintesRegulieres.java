package blocksworld;

import modelling.Variable;
import modelling.Constraint;
import modelling.Implication;
import java.util.Set;
import java.util.HashSet;

/**
 * Contraintes pour assurer qu'une configuration est reguliere :
 * Dans chaque pile, l'ecart entre les numeros de deux blocs consecutifs est constant
*/


public class ContraintesRegulieres 
{
    private final BlocksWorldVariables variablesMonde;
    private final Set<Constraint>  contraintes;

    public ContraintesRegulieres(BlocksWorldVariables variablesMonde)
    {
        this.variablesMonde = variablesMonde;
        this.contraintes = new HashSet<>();
        creerContraintesRegulieres();
    }

    private void creerContraintesRegulieres()
    {
        int numBlocs = variablesMonde.getNumBlocs();

        for(int b1 = 0; b1 < numBlocs ; b1++)
        {
            for (int b2 = b1+ 1 ; b2 < numBlocs ; b2++)
            {
                // Si b1 est directement sur b2 dans une pile
                // Alors pour tout bloc b3 > b2, si b2 est sur b3, alors l'ecart doit etre constant
                creerContrainteEcartConstant(b1, b2);
                
            }
        }
    }


    private void creerContrainteEcartConstant(int b1 , int b2)
    {
        int numBlocs = variablesMonde.getNumBlocs();
        int ecart = b2 - b1;

        Variable varSurB1 = variablesMonde.getVariableSur(b1);
        Variable varSurB2 = variablesMonde.getVariableSur(b2);

        // Contrainte : si b1 est sur b2, alors pour tout b3 = b2 + ecart qui existe,
        // b2 doit etre sur b3 pour maintenir l'ecart constant

        for (int b3 = b2 + ecart ; b3 < numBlocs ; b3+= ecart)
        {
            Variable varSurB3 = variablesMonde.getVariableSur(b3);

            // Si b1 sur b2 ET b2 sur b3, alors on maintient la regularite
            // Cette contrainte assure que si la sequence commence, elle continue

            Constraint contrainte = new Implication(varSurB1 , Set.of(b2) , varSurB2 , Set.of(b3));
            contraintes.add(contrainte);
        }


    }

    public Set<Constraint> getContraintes()
    {
        return new HashSet<>(this.contraintes);
    }

    @Override
    public String toString()
    {
        return "ContraintesRegulieres[contraintes=" + contraintes.size() + "]";
    }


}