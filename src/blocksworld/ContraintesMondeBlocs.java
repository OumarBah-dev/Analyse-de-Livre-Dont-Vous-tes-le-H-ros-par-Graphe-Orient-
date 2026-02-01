package blocksworld;

import modelling.Variable;
import modelling.Constraint;
import modelling.Implication;
import modelling.DifferenceConstraint; 
import java.util.HashSet;
import java.util.Set;

/**
 * Represente l'ensemble des contraintes pour un monde des blocs
 * selon la specification du fil rouge. Inclut les contraintes binaires
 * pour assurer la coherence des configurations.
*/

public class ContraintesMondeBlocs 
{
    private final BlocksWorldVariables variablesMonde;
    private final Set<Constraint> contraintes;

    public ContraintesMondeBlocs(int numBlocs , int numPiles)
    {
        this.variablesMonde = new BlocksWorldVariables(numBlocs , numPiles);
        this.contraintes = new HashSet<>();
        creerContraintes();
    }

    public ContraintesMondeBlocs(BlocksWorldVariables variablesMonde)
    {
        this.variablesMonde = variablesMonde;
        this.contraintes = new HashSet<>();
        creerContraintes();
    }

    private void creerContraintes()
    {
        creerContraintesUnicite();
        creerContraintesFixe();
        creerContraintesLibre();
    }


    /**
     * Contraintes d'unicite : deux blocs differents ne peuvent pas avoir
     * la meme valeur pour leur variable "sur_b"
    */
    private void creerContraintesUnicite()
    {
        int numBlocs = variablesMonde.getNumBlocs();

        for(int b1 =0 ; b1 < numBlocs ; b1++)
        {
            for(int b2 = b1 + 1  ; b2 <  numBlocs ; b2++)
            {
                Variable varSur1 = variablesMonde.getVariableSur(b1);
                Variable varSur2 = variablesMonde.getVariableSur(b2);
                Constraint constrainteDiff = new DifferenceConstraint(varSur1 , varSur2);
                contraintes.add(constrainteDiff);
                
            }
        }
    } 

    /**
     * Contraintes pour les blocs fixes : si un bloc b1 est sur un bloc b2,
     * alors b2 doit etre fixe
    */

   private void creerContraintesFixe()
   {
       int  numBlocs = variablesMonde.getNumBlocs();
       for (int b1 = 0 ; b1 <  numBlocs ; b1++)
       {
            for(int b2 = 0 ; b2 < numBlocs ; b2++)
            {
                if(b1 != b2)
                {
                    Variable varSur1 = variablesMonde.getVariableSur(b1);
                    Variable varFixe2 = variablesMonde.getVariableFixe(b2);
                    // Si sur_b1 = b2, alors fixe_b2 = true
                    Constraint constrainteFixe = new Implication( varSur1 , Set.of(b2), varFixe2 , Set.of(true));
                    contraintes.add(constrainteFixe);

                }


            }
       } 
   }

    /**
     * Contraintes pour les piles libres : si un bloc est sur une pile p,
     * alors cette pile n'est pas libre
    */
    private void creerContraintesLibre()
    {
        int numBlocs = variablesMonde.getNumBlocs();
        int numPiles = variablesMonde.getNumPiles();
        for(int b = 0 ; b < numBlocs ; b++)
        {
            for(int p =0 ; p < numPiles ;p++)
            {
                Variable varSur = variablesMonde.getVariableSur(b);
                Variable varLibre = variablesMonde.getVariableLibre(p);
                int valeurPile = -(p+1);

                Constraint contrainteLibre = new Implication(varSur , Set.of(valeurPile), varLibre ,Set.of(false));
                contraintes.add(contrainteLibre);
            }
        }
    }
    /** 
     * Retourne l'ensemble de toutes les contraintes du monde des blocs 
    */

    public Set<Constraint> getContraintes()
    {
        return new HashSet<>(this.contraintes);
    } 

    /**
     * Retourne les variables associees a ce monde blocs 
    */

   public BlocksWorldVariables getVariablesMonde()
   {
      return variablesMonde;
   }

   public int getNumBlocs()
   {
      return variablesMonde.getNumBlocs(); 
   }

   public int getNumPiles()
   {
      return  variablesMonde.getNumPiles();
   }

   @Override 
   public String toString()
   {
      return "ContraintesMondeBlocs[blocs=" + getNumBlocs() + 
      ", piles=" + getNumPiles() + ", contraintes=" + contraintes.size() + "]";
      
   }
}