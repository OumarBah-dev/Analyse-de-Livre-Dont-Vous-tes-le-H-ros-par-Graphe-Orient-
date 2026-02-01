package cp;

import modelling.*;
import java.util.*;

/**
 * Main pour tester un problème CSP plus complexe avec des variables et contraintes modifiées.
 */
public class DemoCSPComplexe {

    public static void main(String[] args) {
        System.out.println("=== TEST DES ALGORITHMES CSP - PROBLÈME COMPLEXE ===");

        // Exemple de problème CSP avec des variables plus complexes
        System.out.println("\n Configuration du problème CSP:");
        System.out.println("X = {x1, x2, x3, x4, x5}, D(x1) = {1, 2, 3, 4}, D(x2) = {1, 2, 3, 4}, D(x3) = {1, 2, 3, 4}, D(x4) = {1, 2, 3}, D(x5) = {1, 2, 3}");
        System.out.println("C = {x1 + x2 = 5, x2 < x3, x3 != x4, x4 < x5, x1 != x2}");
        
        // Test de l'exemple complexe
        testExempleComplexe();
    }

    public static void testExempleComplexe() {
        // Création des variables avec des domaines différents
        Variable x1 = new Variable("x1", Set.of(1, 2, 3, 4)); // Domaine {1, 2, 3, 4}
        Variable x2 = new Variable("x2", Set.of(1, 2, 3, 4)); // Domaine {1, 2, 3, 4}
        Variable x3 = new Variable("x3", Set.of(1, 2, 3, 4)); // Domaine {1, 2, 3, 4}
        Variable x4 = new Variable("x4", Set.of(1, 2, 3));    // Domaine {1, 2, 3}
        Variable x5 = new Variable("x5", Set.of(1, 2, 3));    // Domaine {1, 2, 3}

        Set<Variable> variables = Set.of(x1, x2, x3, x4, x5);

        Set<Constraint> constraints = new HashSet<>();

        // Contrainte : x1 + x2 = 5
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x1, x2); }

            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x1) && instantiation.containsKey(x2)) {
                    int val1 = (Integer) instantiation.get(x1);
                    int val2 = (Integer) instantiation.get(x2);
                    return (val1 + val2) == 5; // x1 + x2 doit être égal à 5
                }
                return true;
            }
        });

        // Contrainte : x2 < x3
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x2, x3); }

            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x2) && instantiation.containsKey(x3)) {
                    int val2 = (Integer) instantiation.get(x2);
                    int val3 = (Integer) instantiation.get(x3);
                    return val2 < val3; // x2 doit être strictement inférieur à x3
                }
                return true;
            }
        });

        // Contrainte : x3 != x4
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x3, x4); }

            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x3) && instantiation.containsKey(x4)) {
                    int val3 = (Integer) instantiation.get(x3);
                    int val4 = (Integer) instantiation.get(x4);
                    return val3 != val4; // x3 doit être différent de x4
                }
                return true;
            }
        });

        // Contrainte : x4 < x5
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x4, x5); }

            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x4) && instantiation.containsKey(x5)) {
                    int val4 = (Integer) instantiation.get(x4);
                    int val5 = (Integer) instantiation.get(x5);
                    return val4 < val5; // x4 doit être inférieur à x5
                }
                return true;
            }
        });

        // Contrainte : x1 != x2
        constraints.add(new Constraint() {
            @Override
            public Set<Variable> getScope() { return Set.of(x1, x2); }

            @Override
            public boolean isSatisfiedBy(Map<Variable, Object> instantiation) {
                if (instantiation.containsKey(x1) && instantiation.containsKey(x2)) {
                    int val1 = (Integer) instantiation.get(x1);
                    int val2 = (Integer) instantiation.get(x2);
                    return val1 != val2; // x1 doit être différent de x2
                }
                return true;
            }
        });

        // 1. Test de REVISE
        System.out.println("\n--- Test ArcConsistency.REVISE(x1, x2) ---");
        ArcConsistency ac = new ArcConsistency(constraints);
        Set<Object> D1 = new HashSet<>(x1.getDomain());
        Set<Object> D2 = new HashSet<>(x2.getDomain());
        
        System.out.println("Avant REVISE(x1, x2):");
        System.out.println("D(x1) = " + D1);
        System.out.println("D(x2) = " + D2);
        
        boolean changed = ac.revise(x1, D1, x2, D2);
        
        System.out.println("\nAprès REVISE(x1, x2):");
        System.out.println("D(x1) = " + D1);
        System.out.println("D(x2) = " + D2);
        System.out.println("Des valeurs supprimées ? " + changed);

        // 2. Test de AC1
        System.out.println("\n--- Test AC1 complet ---");
        Map<Variable, Set<Object>> domains = new HashMap<>();
        domains.put(x1, D1);
        domains.put(x2, D2);
        domains.put(x3, new HashSet<>(x3.getDomain()));
        domains.put(x4, new HashSet<>(x4.getDomain()));
        domains.put(x5, new HashSet<>(x5.getDomain()));

        System.out.println("Domaines avant AC1:");
        domains.forEach((key, value) -> System.out.println("D(" + key.getName() + ") = " + value));

        boolean success = ac.ac1(domains);
        
        System.out.println("\nDomaines après AC1:");
        domains.forEach((key, value) -> System.out.println("D(" + key.getName() + ") = " + value));
        System.out.println("AC1 réussi ? " + success);

        // 3. Test avec BacktrackSolver
        System.out.println("\n--- Test avec BacktrackSolver ---");
        long startBacktrack = System.currentTimeMillis();
        BacktrackSolver backtrackSolver = new BacktrackSolver(variables, constraints);
        Map<Variable, Object> solutionBacktrack = backtrackSolver.solve();
        long endBacktrack = System.currentTimeMillis();
        
        System.out.println("Temps BacktrackSolver: " + (endBacktrack - startBacktrack) + "ms");
        if (solutionBacktrack != null) {
            System.out.println("Solution trouvée par BacktrackSolver:");
            solutionBacktrack.forEach((key, value) -> System.out.println("   " + key.getName() + " = " + value));
        } else {
            System.out.println("Aucune solution trouvée par BacktrackSolver");
        }

        // 4. Test avec MACSolver
        System.out.println("\n--- Test avec MACSolver ---");
        long startMAC = System.currentTimeMillis();
        MACSolver macSolver = new MACSolver(variables, constraints);
        Map<Variable, Object> solutionMAC = macSolver.solve();
        long endMAC = System.currentTimeMillis();
        
        System.out.println("Temps MACSolver: " + (endMAC - startMAC) + "ms");
        if (solutionMAC != null) {
            System.out.println("Solution trouvée par MACSolver:");
            solutionMAC.forEach((key, value) -> System.out.println("   " + key.getName() + " = " + value));
        } else {
            System.out.println("Aucune solution trouvée par MACSolver");
        }

        // 5. Test avec HeuristicMACSolver (MRV)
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
            solutionHeuristicMAC.forEach((key, value) -> System.out.println("   " + key.getName() + " = " + value));
        } else {
            System.out.println("Aucune solution trouvée par HeuristicMACSolver");
        }
    }
}
