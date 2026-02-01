package modelling;
import java.util.Objects;
import java.util.Set;


public class  Variable 
{
    private  String nom;
    private  Set<Object> domaine;
    public Variable ( String nom , Set<Object> domaine )
    {
        this.nom=nom;
        this.domaine= Set.copyOf(domaine);

    }

    @Override 
    public boolean equals(Object obj)
    {
        if(this==obj) return true;
        if(!(obj instanceof Variable )) return false;
        Variable other = (Variable) obj;
        return Objects.equals(this.nom, other.nom);

    }
    @Override 
    public int hashCode()
    {
        return Objects.hash(nom);
    }
    public String getName()
    {
        return nom;
    }

    public Set<Object> getDomain()
    {
        return domaine;
    }
    @Override
    public String toString() 
    {
       return nom;
    }

}