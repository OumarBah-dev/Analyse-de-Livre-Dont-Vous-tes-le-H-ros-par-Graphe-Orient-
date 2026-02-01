package datamining;

import modelling.BooleanVariable;
import java.util.*;
import java.util.stream.Collectors;


public class Apriori extends AbstractItemsetMiner 
{
    public Apriori(BooleanDatabase database)
    {
        super(database);
    }

    public Set<Itemset> frequentSingletons(float minFrequency)
    {
        Set<Itemset> frequentSingletons = new HashSet<>();
        for(BooleanVariable item : getDatabase().getItems())
        {
            Set<BooleanVariable> singleton = Set.of(item);
            float freq = frequency(singleton);
            if(freq >= minFrequency)
            {
                frequentSingletons.add(new Itemset(singleton, freq));
            }
        }

        return frequentSingletons;
    }


    public static SortedSet<BooleanVariable> combine(SortedSet<BooleanVariable> itemset1 ,SortedSet<BooleanVariable> itemset2)
    {
        if(itemset1.size() != itemset2.size())
        {
            return null;
        }

        int k = itemset1.size();
        if(k==0)
        {
            return null;
        }

        List<BooleanVariable> list1 = new ArrayList<>(itemset1);
        List<BooleanVariable> list2 = new ArrayList<>(itemset2);

        for(int i=0; i< k-1;i++)
        {
            if(!list1.get(i).equals(list2.get(i)))
            {
                return null;
            }
        }

        //Verifier que les kemes items sont differents
        if(list1.get(k-1).equals(list2.get(k-1)))
        {
            return null;
        }

        //Combiner les itemsets
        SortedSet<BooleanVariable> combined = new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
        combined.addAll(itemset1);
        combined.add(list2.get(k-1));
        return combined;

    }


    public static boolean allSubsetsFrequent(Set<BooleanVariable> itemset , Collection<SortedSet<BooleanVariable>> frequentItemsets)
    {
        List<BooleanVariable> items = new ArrayList<>(itemset);
        for(int i=0 ; i<items.size();i++)
        {
            Set<BooleanVariable> subset = new HashSet<>();
            for(int j =0 ; j < items.size();j++)
            {
                if(j!=i)
                {
                    subset.add(items.get(j));
                }
            }

            boolean estfrequent = false;
            for(SortedSet<BooleanVariable> frequent : frequentItemsets)
            {
                if(frequent.equals(subset))
                {
                    estfrequent = true;
                    break;
                }
            }

            if(!estfrequent)
            {
                return false;
            }
        }
        return true;
    }


    @Override 
    public Set<Itemset> extract(float minFrequency)
    {
        Set<Itemset> resultat = new HashSet<>();

        Set<Itemset> niveau1 = frequentSingletons(minFrequency);
        resultat.addAll(niveau1);

        List<SortedSet<BooleanVariable>>  niveau_courant = niveau1.stream().map(itemset->{
        SortedSet<BooleanVariable> sorted = new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
        sorted.addAll(itemset.getItems());
        return sorted;
        }).collect(Collectors.toList());

        //Niveaux superieurs

        int k =2 ;

        while(!niveau_courant.isEmpty())
        {
            List<SortedSet<BooleanVariable>> niveau_superieur = new ArrayList<>();
            //Generer les candidats de taille k
            for(int i =0 ; i< niveau_courant.size();i++)
            {
                for(int j =i+1; j < niveau_courant.size(); j++)
                {
                    SortedSet<BooleanVariable> candidate = combine(niveau_courant.get(i), niveau_courant.get(j));
                    if(candidate != null && allSubsetsFrequent(candidate,niveau_courant))
                    {
                        float freq = frequency(candidate);
                        if(freq >= minFrequency)
                        {
                            resultat.add(new Itemset(candidate,freq));
                            niveau_superieur.add(candidate);
                        }
                    }
                }
            }

            niveau_courant= niveau_superieur;
            k++;
        }
        return resultat;
    }





    
}