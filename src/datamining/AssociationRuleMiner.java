package datamining;

import java.util.Set;

/**
 * Interface  pour les extracteurs de regles d'association
 * Definit le contrat que doivent  respecter tous les algorithmes d'extraction de regles
*/


public interface AssociationRuleMiner
{

    BooleanDatabase getDatabase();
    Set<AssociationRule> extract(float minFrequency , float minConfidence);
}