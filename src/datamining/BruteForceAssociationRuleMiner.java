package datamining;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import modelling.BooleanVariable;


/**
 * Extracteur de regles d'association utilisant un algorithme brute-force
 * Genere toutes les regles candidates possibles a partir des itemsets frequents
 * et filtre celles qui satisfont les contraintes de frequence et confiance  
*/

public class BruteForceAssociationRuleMiner extends AbstractAssociationRuleMiner
{
    public BruteForceAssociationRuleMiner(BooleanDatabase database)
    {
        super(database);
    }


    /**
     * Implémentation de l'algorithme brute-force d'extraction de règles d'association
     * 
     * @param minFrequency la fréquence minimale requise
     * @param minConfidence la confiance minimale requise  
     * @return l'ensemble des règles d'association satisfaisant les contraintes
     * @throws IllegalArgumentException si minFrequency ou minConfidence ne sont pas dans [0,1]
    */


    @Override 
    public Set<AssociationRule> extract(float minFrequency , float minConfidence)
    {
        if(minFrequency < 0.0f || minFrequency > 1.0f )
        {
            throw new IllegalArgumentException("La frequence minimale doit etre  entre 0.0 et 1.0");
        }
        if(minConfidence < 0.0f || minConfidence > 1.0f)
        {
            throw new IllegalArgumentException("La confiance minimale doit etre  entre 0.0 et 1.0");
        }

        Set<AssociationRule> reglesValides = new HashSet<>();

        Apriori apriori = new Apriori(this.getDatabase());
        Set<Itemset> frequentItemsets = apriori.extract(minFrequency);
        
        for(Itemset itemsetX : frequentItemsets)
        {
            Set<BooleanVariable> X = itemsetX.getItems();
            if(X.size() < 2)
            {
                continue;
            }

            Set<Set<BooleanVariable>> candidateConclusions = allCandidatePremises(X);
            for(Set<BooleanVariable> conclusionY : candidateConclusions)
            {
                Set<BooleanVariable>  premiseZ = new HashSet<>(X);
                premiseZ.removeAll(conclusionY);

                float regleConfiance = confidence(premiseZ , conclusionY , frequentItemsets);

                if(regleConfiance >= minConfidence)
                {
                    float regleFrequence = itemsetX.getFrequency();
                    AssociationRule regle = new AssociationRule(premiseZ , conclusionY , regleFrequence ,regleConfiance);
                    reglesValides.add(regle);
                }
            }
        }
        return reglesValides;

    }


    /**
      * Génère tous les sous-ensembles candidats pour la prémisse d'une règle d'association
      * Pour un itemset X donné, retourne tous les sous-ensembles Y tels que :
      * - Y ⊂ X (Y est un sous-ensemble propre de X)
      *  (Y n'est pas vide)
      * - Y != (Y n'est pas égal à X lui-même)
      * 
      * @param itemset l'ensemble d'items X pour lequel générer les prémisses candidates
      * @return l'ensemble de tous les sous-ensembles propres non vides de X
      * @throws IllegalArgumentException si itemset est null
    */
    public static Set<Set<BooleanVariable>> allCandidatePremises(Set<BooleanVariable> itemset)
    {
        if(itemset == null)
        {
            throw new IllegalArgumentException("L'itemset ne peut pas être null");

        }

        Set<Set<BooleanVariable>> candidatePremises = new HashSet<>();

        // Convertir l'itemset en liste pour pouvoir générer les combinaisons
        List<BooleanVariable> itemsList = new ArrayList<>(itemset);
        int n = itemsList.size();

        // Générer tous les sous-ensembles non vides et différents de l'ensemble complet
        // En utilisant les masques binaires (power set)

        int totalSubsets = 1 << n;

        for (int mask = 1 ; mask < totalSubsets -1 ; mask++)
        {
            Set<BooleanVariable> premise = new HashSet<>();
            // Construire le sous-ensemble correspondant au masque
            for (int i =0 ; i < n ; i++)
            {
                if((mask & (1 << i)) != 0)
                {
                    premise.add(itemsList.get(i));
                }
            }

            candidatePremises.add(premise);
        }

        return candidatePremises;



    }


}