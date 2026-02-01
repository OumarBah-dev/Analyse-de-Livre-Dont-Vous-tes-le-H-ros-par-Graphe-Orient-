package datamining;

import modelling.BooleanVariable;
import java.util.Set;
import java.util.Comparator;

public abstract class AbstractItemsetMiner implements ItemsetMiner
{
    private BooleanDatabase database;

    public static final Comparator<BooleanVariable> COMPARATOR = 
    (var1 , var2) -> var1.getName().compareTo(var2.getName());
    
    /**
     * Constructeur prenant une base de donnees en argument 
     * @param database la base de donnees 
    */
    
    public AbstractItemsetMiner(BooleanDatabase database)
    {
        this.database = database;
    }

    /**
     * Accesseur pour la base de donnees
     * @return la base de donnees 
    */

    @Override
    public BooleanDatabase getDatabase()
    {
        return this.database;
    } 

    /**
     * calcule la frequence d'un ensemble d'items dans la base de donnees
     * @param items l'ensemble d'items dont on veut calculer la frequence
     * @return la frequence entre (0.0 et 1.0) 
    */

    public  float frequency(Set<BooleanVariable> items)
    {
        if(items == null )
        {
            return 0.0f;
        }

        if(items.isEmpty())
        {
            return 1.0f;
        }

        int compteur = 0;

        for(Set<BooleanVariable> transaction : database.getTransactions())
        {
            if(transaction.containsAll(items))
            {
                compteur++;
            }
        }
        
        return (float) compteur / database.getTransactions().size();
    } 

    public abstract Set<Itemset> extract(float minFrequency);


}