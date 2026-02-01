package planning;
import modelling.Variable;
import java.util.Map;

public interface Action 
{
    boolean isApplicable(Map<Variable, Object> state);
    Map<Variable,Object> successor (Map<Variable, Object> state);
    int getCost();

    
}