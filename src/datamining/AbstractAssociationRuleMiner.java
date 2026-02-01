package datamining;

import java.util.Set;
import java.util.HashSet;
import modelling.BooleanVariable;

/**
 * Classe fournissant une implementation de base pour les extracteurs de regles d'association
 * Implemente le contrat defini par l'interface AssociationRuleMiner
*/

public  abstract class AbstractAssociationRuleMiner implements AssociationRuleMiner 
{
    private final BooleanDatabase database;

    public AbstractAssociationRuleMiner(BooleanDatabase database)
    {
        if(database == null)
        {
            throw new IllegalArgumentException("La base de donnee ne peut pas etre nulle");
        }

        this.database = database;
    }

    @Override 
    public BooleanDatabase getDatabase()
    {
        return database;
    }
    

    @Override
    public abstract Set<AssociationRule> extract(float minFrequency , float minConfidence);

    /**
     *  Retourne la frequence d'un ensemble d'items a partir d un emsemble d'itemsets frequents
     *  @param items l'ensemble d'items dont cherche la frequence
     *  @param itemsets l'ensemble des items frequents contenant les frequences
     *  @return la frequence de l'ensemble d'items
     *  @throws IllegalArgumentException si l'ensemble d'items n'est pas trouvé dans les itemsets fréquents
    */

    public static float frequency(Set<BooleanVariable> items , Set<Itemset> itemsets)
    {

        for(Itemset itemset : itemsets)
        {
            if(itemset.getItems().equals(items))
            {
                return itemset.getFrequency();
            }
        }

        throw new IllegalArgumentException("Ensemble d'items non trouvé dans les itemsets fréquents: " + items);
    

    }

    /**
     * Calcule la confiance d'une règle d'association candidate
     * conf(X → Y) = F(X ∪ Y) / F(X)
     * 
     * @param premise la prémisse X de la règle
     * @param conclusion la conclusion Y de la règle  
     * @param itemsets l'ensemble des itemsets fréquents contenant les fréquences nécessaires
     * @return la confiance de la règle X → Y
     * @throws IllegalArgumentException si les fréquences nécessaires ne sont pas trouvées
    */

    public static float confidence(Set<BooleanVariable> premise , Set<BooleanVariable> conclusion , Set<Itemset> itemsets)
    {
      Set<BooleanVariable> union = new HashSet<>(premise);
      union.addAll(conclusion);

      float freqUnion   = frequency(union , itemsets);
      float freqPremise = frequency(premise , itemsets);

      return freqUnion / freqPremise; 
    }

}

