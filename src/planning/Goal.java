package planning ;

import java.util.Map;
import modelling.Variable;


public interface Goal 
{

    //Verifier si un etat satisfait le but

    boolean isSatisfiedBy(Map<Variable , Object> state);
}