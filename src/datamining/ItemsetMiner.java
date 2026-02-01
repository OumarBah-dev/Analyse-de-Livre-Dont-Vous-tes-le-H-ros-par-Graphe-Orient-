package datamining;

import java.util.Set;

public interface ItemsetMiner
{
    /**
     * Retourne la base de donnees associee a cet extracteur
     * @return la base de donnees
    */

    BooleanDatabase getDatabase();

    
    /**
      * Extrait  tous les itemsets non vides ayant une frequence au moins egal  au seuil donne
      * @return l'ensemble des itemsets frequents respectant le critere
    */

    Set<Itemset> extract(float minFrequency);
}