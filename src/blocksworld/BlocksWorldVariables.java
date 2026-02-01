package blocksworld;

import modelling.Variable;
import java.util.HashSet;
import java.util.Set;

/**
 * Represente l'ensemble des variables pour modeliser un monde des blocs
 * Selon la specification du fil rouge avec n blocs et m piles
 * Fournit les variables "sur_b" (position des blocs), "fixe_b" (blocs indeplacables)
 * ET "libre_p" (piles libress) avec leurs domaines respectifs
*/

public class BlocksWorldVariables
{
    private final int numBlocs;
    private final int numPiles;
    private final Set<Variable> variables;

    public BlocksWorldVariables(int numBlocs , int numPiles)
    {
        if(numBlocs <= 0)
        {
            throw new IllegalArgumentException("Le nombre de blocs doit etre positif");
        }

        if(numPiles <= 0)
        {
            throw new IllegalArgumentException("Le nombre de piles doit etre positif ");
        }

        this.numBlocs  = numBlocs;
        this.numPiles  = numPiles;
        this.variables = new HashSet<>();
        creerVariables();
    }


    private void creerVariables()
    {
        for(int b = 0; b < numBlocs ; b++)
        {
            Set<Object> domaine = new HashSet<>();
            for(int p =0 ;p < numPiles ; p++)
            {
                domaine.add(-(p+1));
            }

            for(int autreBloc = 0 ; autreBloc < numBlocs ; autreBloc++)
            {
                if(autreBloc != b)
                {
                    domaine.add(autreBloc);
                }
            }
            Variable varSur = new Variable("on_"+b , domaine);
            variables.add(varSur);
        }

        for(int b = 0; b < numBlocs ; b++)
        {
            Variable varFixe = new Variable("fixed_" +b, Set.of(true, false));
            variables.add(varFixe);
        }

        for (int p = 0 ; p < numPiles ; p++)
        {
            Variable varLibre = new  Variable("free_" + p ,Set.of(true,false));
            variables.add(varLibre);
        }
    }


    public Set<Variable> getVariables()
    {
        return new HashSet<>(this.variables);
    }


    public Variable getVariableSur(int bloc)
    {
        if(bloc < 0 || bloc >= numBlocs)
        {
            throw new IllegalArgumentException("Numero de bloc invalide: "+ bloc);
        }
        return trouverVariableParNom("on_" + bloc);
    }

    public Variable getVariableFixe(int bloc)
    {
        if( bloc < 0 || bloc >= numBlocs)
        {
            throw new IllegalArgumentException("Numero de bloc invalide: " + bloc);
        }

        return trouverVariableParNom("fixed_"+ bloc);
    }


    public Variable getVariableLibre(int pile)
    {
        if( pile < 0 || pile >= numPiles)
        {
            throw new IllegalArgumentException("Numero de Pile invalide: " + pile);
        }

        return trouverVariableParNom("free_" + pile );
    }
    
    private Variable trouverVariableParNom(String nom)
    {
        for (Variable var : variables)
        {
            if(var.getName().equals(nom))
            {
                return var;
            }
        }

        return null;
    }

    public int getNumBlocs()
    {
        return numBlocs;
    }

    public int getNumPiles()
    {
        return numPiles;
    }

    @Override 
    public String toString()
    {
        return "BlocksWorldVariables[blocs=" + numBlocs + ", piles=" + numPiles + 
        ", variables=" + variables.size() + "]";
    }
}
