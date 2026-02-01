package cp;

import modelling.*;
import java.util.*;

/**
 * Main pour tester et comparer les performances de différents solveurs CSP.
*/
public class DemoCSPSimple
{

    public static void main(String[] args) {
        System.out.println("=== TEST DES ALGORITHMES CSP DU COURS ===");
        
        // Exemple de problème simple
        System.out.println("\n Configuration du problème CSP:");
        System.out.println("X = {x1, x2, x3}, D(x1) = D(x2) = D(x3) = {1, 2, 3}");
        System.out.println("C = {x1 < x2 et x2 = x3}");
        
        // Test de l'exemple du cours slide 47
        testExempleCours();
    }
    
    public static void testExempleCours() {
        // Création des variables avec domaine {1, 2, 3}
        Variable x1 = new Variable("x1", Set.of(1, 2, 3));
        Variable x2 = new Variable("x2", Set.of(1, 2, 3));
        Variable x3 = new Variable("x3", Set.of(1, 2, 3));
        
        Set<Variable> variables = Set.of(x1, x2, x3);
        Set<Constraint> constraints = new HashSet<>();
        
        // Contrainte : x1 < x2
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x1, x2); }
            
            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x1) && instantiation.containsKey(x2)) {
                    int val1 = (Integer) instantiation.get(x1);
                    int val2 = (Integer) instantiation.get(x2);
                    return val1 < val2;
                }
                return true;
            }
        });
        
        // Contrainte : x2 = x3
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x2, x3); }
            
            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x2) && instantiation.containsKey(x3)) {
                    return instantiation.get(x2).equals(instantiation.get(x3));
                }
                return true;
            }
        });
        
        // Test de la méthode ArcConsistency.REVISE(x1, x2)
        System.out.println("\n--- Test ArcConsistency.REVISE(x1, x2) ---");
        
        ArcConsistency ac = new ArcConsistency(constraints);
        
        Set<Object> D1 = new HashSet<>(x1.getDomain());
        Set<Object> D2 = new HashSet<>(x2.getDomain());
        Set<Object> D3 = new HashSet<>(x3.getDomain());
        
        System.out.println("Avant REVISE(x1, x2):");
        System.out.println("D(x1) = " + D1);
        System.out.println("D(x2) = " + D2);
        System.out.println("D(x3) = " + D3);
        
        boolean changed = ac.revise(x1, D1, x2, D2);
        
        System.out.println("\nAprès REVISE(x1, x2):");
        System.out.println("D(x1) = " + D1);
        System.out.println("D(x2) = " + D2);
        System.out.println("Des valeurs supprimées ? " + changed);
        
        // Test de AC1
        System.out.println("\n--- Test AC1 complet ---");
        
        D1 = new HashSet<>(x1.getDomain());
        D2 = new HashSet<>(x2.getDomain());
        D3 = new HashSet<>(x3.getDomain());
        
        Map<Variable, Set<Object>> domains = new HashMap<>();
        domains.put(x1, D1);
        domains.put(x2, D2);
        domains.put(x3, D3);
        
        System.out.println("Domaines avant AC1:");
        System.out.println("D(x1) = " + domains.get(x1));
        System.out.println("D(x2) = " + domains.get(x2));
        System.out.println("D(x3) = " + domains.get(x3));
        
        boolean success = ac.ac1(domains);
        
        System.out.println("\nDomaines après AC1:");
        System.out.println("D(x1) = " + domains.get(x1));
        System.out.println("D(x2) = " + domains.get(x2));
        System.out.println("D(x3) = " + domains.get(x3));
        System.out.println("AC1 réussi ? " + success);
        
        // 1. Test avec BacktrackSolver
        System.out.println("\n--- Test avec BacktrackSolver ---");
        long startBacktrack = System.currentTimeMillis();
        BacktrackSolver backtrackSolver = new BacktrackSolver(variables, constraints);
        Map<Variable, Object> solutionBacktrack = backtrackSolver.solve();
        long endBacktrack = System.currentTimeMillis();
        
        System.out.println("Temps BacktrackSolver: " + (endBacktrack - startBacktrack) + "ms");
        
        if (solutionBacktrack != null) {
            System.out.println(" Solution trouvée par BacktrackSolver:");
            for (Map.Entry<Variable, Object> entry : solutionBacktrack.entrySet()) {
                System.out.println("   " + entry.getKey().getName() + " = " + entry.getValue());
            }
        } else {
            System.out.println(" Aucune solution trouvée par BacktrackSolver");
        }
        
        // 2. Test avec MACSolver
        System.out.println("\n--- Test avec MACSolver ---");
        long startMAC = System.currentTimeMillis();
        MACSolver macSolver = new MACSolver(variables, constraints);
        Map<Variable, Object> solutionMAC = macSolver.solve();
        long endMAC = System.currentTimeMillis();
        
        System.out.println("Temps MACSolver: " + (endMAC - startMAC) + "ms");
        
        if (solutionMAC != null) {
            System.out.println("Solution trouvée par MACSolver:");
            for (Map.Entry<Variable, Object> entry : solutionMAC.entrySet()) {
                System.out.println("   " + entry.getKey().getName() + " = " + entry.getValue());
            }
        } else {
            System.out.println(" Aucune solution trouvée par MACSolver");
        }
        
        // 3. Test avec HeuristicMACSolver
        System.out.println("\n--- Test avec HeuristicMACSolver (MRV) ---");
        long startHeuristicMAC = System.currentTimeMillis();
        HeuristicMACSolver heuristicMACSolver = new HeuristicMACSolver(variables, constraints,
                new DomainSizeVariableHeuristic(false),  // MRV
                new RandomValueHeuristic(new Random(12345))  // Graine fixe
        );
        Map<Variable, Object> solutionHeuristicMAC = heuristicMACSolver.solve();
        long endHeuristicMAC = System.currentTimeMillis();
        
        System.out.println("Temps HeuristicMACSolver: " + (endHeuristicMAC - startHeuristicMAC) + "ms");
        
        if (solutionHeuristicMAC != null) {
            System.out.println("Solution trouvée par HeuristicMACSolver:");
            for (Map.Entry<Variable, Object> entry : solutionHeuristicMAC.entrySet()) {
                System.out.println("   " + entry.getKey().getName() + " = " + entry.getValue());
            }
        } else {
            System.out.println(" Aucune solution trouvée par HeuristicMACSolver");
        }
        
        // 4. Vérification des solutions possibles
        System.out.println("\n--- Vérification des solutions possibles ---");
        System.out.println("Avec x1 < x2 et x2 = x3, les solutions possibles sont:");
        System.out.println("x1=1, x2=2, x3=2");
        System.out.println("x1=1, x2=3, x3=3");
        System.out.println("x1=2, x2=3, x3=3");
    }
}
