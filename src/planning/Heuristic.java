package planning;

import modelling.Variable;
import java.util.Map;


public interface Heuristic
{
    // Estime le cout d un plan  depuis l etat donne jusqu au but

    float estimate(Map<Variable , Object> state);
}