package datamining;

import modelling.BooleanVariable;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

public class BooleanDatabase
{

    private Set<BooleanVariable> items;
    private List<Set<BooleanVariable>>  transactions;

    public BooleanDatabase(Set<BooleanVariable> items)
    {
        this.items = items;
        this.transactions = new ArrayList<>();
    }

    public void add(Set<BooleanVariable> transactions)
    {
        this.transactions.add(transactions);
    }

    public Set<BooleanVariable> getItems()
    {
        return this.items;
    }

    public List<Set<BooleanVariable>>  getTransactions()
    {
        return this.transactions;
    }
}