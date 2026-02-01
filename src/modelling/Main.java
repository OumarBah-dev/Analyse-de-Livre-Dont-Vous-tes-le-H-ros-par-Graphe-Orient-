package modelling ;
import java.util.*;

public class Main
{
    public static void main(String[] args) 
    {
        Variable x = new Variable("X", Set.of(1,2,3));
        Variable y = new Variable("Y", Set.of(1,2,3));
        BooleanVariable b = new BooleanVariable("B");

        Constraint c1 = new DifferenceConstraint(x,y);
        Constraint c2 = new Implication(x,Set.of(1),y,Set.of(2,3));
        Constraint c3 = new UnaryConstraint(b,Set.of(true));

        List<Constraint> contraintes = List.of(c1,c2,c3);
        Map<Variable,Object> inst1 = Map.of(x,1,y,2,b,true);
        Map<Variable,Object> inst2 = Map.of(x,1,y,1,b,false);
        Map<Variable,Object> inst3 = Map.of(x,2,y,2,b,true);
        Map<Variable,Object> inst4 = Map.of(x,1,y,3,b,true);


        List<Map<Variable,Object>> instanciations =List.of(inst1,inst2,inst3,inst4);
        for(int i=0;i<instanciations.size();i++)
        {
            Map<Variable,Object> inst = instanciations.get(i);
            System.out.println("Instanciation" + (i+1)+":"+inst);
            for (Constraint c :   contraintes)
            {
                boolean sat = c.isSatisfiedBy(inst);
                System.out.println(" "+c.getClass().getSimpleName()+":"+sat);
            }
        }
        System.out.println();

        
    }
}