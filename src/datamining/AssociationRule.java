package datamining;


import java.util.Set;
import modelling.BooleanVariable;


/**
 * Représente une règle d'association entre des items
 * Une règle d'association est de la forme premise => conclusion
 * avec une fréquence (support) et une confiance données
*/


public class  AssociationRule
{
    private final Set<BooleanVariable> premise;
    private final Set<BooleanVariable> conclusion;
    private final float frequency;
    private final float confidence;


    public AssociationRule(Set<BooleanVariable> premise , Set<BooleanVariable> conclusion , float frequency , float confidence)
    {
        this.premise = premise;
        this.conclusion = conclusion ;
        this.frequency = frequency;
        this.confidence = confidence;
    }


    public Set<BooleanVariable> getPremise()
    {
        return premise;
    }

    public Set<BooleanVariable> getConclusion()
    {
        return conclusion;
    }

    public float getFrequency()
    {
        return frequency;
    }

    public float getConfidence()
    {
        return confidence;
    }

      // Méthode toString pour l'affichage (optionnel mais utile)
    @Override
    public String toString() 
    {
        return premise + " => " + conclusion + " (freq: " + frequency + ", conf: " + confidence + ")";
    }








}