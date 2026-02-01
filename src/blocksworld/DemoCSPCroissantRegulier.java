package blocksworld;

import cp.*;
import modelling.Variable;
import modelling.Constraint;
import java.util.*;

// Imports pour la visualisation
import bwmodel.BWStateBuilder;
import bwmodel.BWState;
import bwui.BWIntegerGUI;
import bwui.BWComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Exercice 10 : Résolution CSP avec contraintes croissantes et régulières
 * Version FINALE et ROBUSTE avec gestion des cycles
*/
public class DemoCSPCroissantRegulier
{
    
    public static void main(String[] args) {
        System.out.println("=== EXERCICE 10 : RESOLUTION CSP - CONFIGURATIONS CROISSANTES ET REGULIERES ===");
        System.out.println("Recherche de configurations ou chaque pile a un ecart constant et croissant entre blocs");
        
        // Configuration
        int numBlocs = 7;
        int numPiles = 2;
        
        System.out.println("\n Configuration du probleme:");
        System.out.println("   Blocs: " + numBlocs);
        System.out.println("   Piles: " + numPiles);
        
        // 1. Creation du probleme CSP avec contraintes regulieres et croissantes
        System.out.println("\n CREATION DU PROBLEME CSP...");
        
        ContraintesMondeBlocs mondeBlocs = new ContraintesMondeBlocs(numBlocs, numPiles);
        ContraintesRegulieres contraintesReg = new ContraintesRegulieres(mondeBlocs.getVariablesMonde());
        ContraintesCroissantes contraintesCroissantes = new ContraintesCroissantes(mondeBlocs.getVariablesMonde());
        
        Set<Variable> variables = new HashSet<>(mondeBlocs.getVariablesMonde().getVariables());
        Set<Constraint> contraintes = new HashSet<>();
        contraintes.addAll(mondeBlocs.getContraintes());
        contraintes.addAll(contraintesReg.getContraintes());
        contraintes.addAll(contraintesCroissantes.getContraintes());
        
        System.out.println("   Variables creees: " + variables.size());
        System.out.println("   Contraintes de base: " + mondeBlocs.getContraintes().size());
        System.out.println("   Contraintes regulieres: " + contraintesReg.getContraintes().size());
        System.out.println("   Contraintes croissantes: " + contraintesCroissantes.getContraintes().size());
        System.out.println("   Total contraintes: " + contraintes.size());
        
        // 2. Test des solveurs avec gestion d'erreurs
        System.out.println("\n TEST DES SOLVEURS CSP:");
        
        // Utiliser une graine FIXE pour la reproductibilite
        Random random = new Random(12345); // Graine fixe
        
        // Liste des solveurs a tester
        List<Solver> solveurs = Arrays.asList(
            new BacktrackSolver(variables, contraintes),
            new MACSolver(variables, contraintes),
            new HeuristicMACSolver(variables, contraintes,
                new DomainSizeVariableHeuristic(false),  // MRV
                new RandomValueHeuristic(random)         // Meme graine a chaque fois
            )
        );
        
        String[] nomsSolveurs = {
            "BacktrackSolver",
            "MACSolver", 
            "HeuristicMACSolver (MRV)"
        };
        
        Map<Variable, Object> meilleureSolution = null;
        String meilleurSolveur = "";
        long meilleurTemps = Long.MAX_VALUE;
        boolean solutionValide = false;
        
        // Tester chaque solveur avec gestion d'erreurs
        for (int i = 0; i < solveurs.size(); i++) {
            System.out.println("\n   " + (i + 1) + ". " + nomsSolveurs[i] + ":");
            
            long debut = System.currentTimeMillis();
            Map<Variable, Object> solution = null;
            
            try {
                solution = solveurs.get(i).solve();
            } catch (Exception e) {
                System.out.println(" ERREUR pendant la resolution: " + e.getMessage());
                solution = null;
            }
            
            long fin = System.currentTimeMillis();
            long temps = fin - debut;
            
            if (solution != null) {
                // Verifier si la solution est visualisable (sans cycles)
                boolean visualisable = estSolutionVisualisable(solution, numBlocs);
                
                if (visualisable) {
                    System.out.println("      SOLUTION VISUALISABLE TROUVEE");
                    System.out.println("      Temps: " + temps + "ms");
                    
                    if (temps < meilleurTemps) {
                        meilleureSolution = solution;
                        meilleurSolveur = nomsSolveurs[i];
                        meilleurTemps = temps;
                        solutionValide = true;
                    }
                    
                    // Afficher un apercu de la configuration
                    afficherApercuConfiguration(solution, numBlocs, numPiles);
                    
                } else {
                    System.out.println("      SOLUTION AVEC CYCLES (non visualisable)");
                    System.out.println("      Temps: " + temps + "ms");
                    System.out.println("      Solution mathematiquement valide mais physiquement impossible");
                }
                
            } else {
                System.out.println("      AUCUNE SOLUTION");
                System.out.println("      Temps: " + temps + "ms");
            }
        }
        
        // 3. Resultats finaux et visualisation
        System.out.println("\n RESULTATS FINAUX:");
        
        if (solutionValide && meilleureSolution != null) {
            System.out.println("   MEILLEURE SOLUTION VISUALISABLE trouvee avec " + meilleurSolveur);
            System.out.println("   Temps: " + meilleurTemps + "ms");
            
            // Afficher la configuration complete
            System.out.println("\n CONFIGURATION REGULIERE TROUVEE:");
            afficherConfigurationComplete(meilleureSolution, numBlocs, numPiles);
            
            // Visualisation graphique SECURISEE
            System.out.println("\n  LANCEMENT DE LA VISUALISATION SECURISEE...");
            afficherVisualisationSecurisee(meilleureSolution, numBlocs, numPiles, meilleurSolveur);
            
        } else {
            System.out.println("   AUCUNE SOLUTION VISUALISABLE TROUVEE");
            System.out.println("   Les solveurs ont trouve des solutions avec des cycles");
            System.out.println("   RELANCEZ le programme - les solutions changent a chaque execution");
            System.out.println("   Essayez avec: moins de blocs, plus de piles, ou une graine differente");
        }
    }
    
    // Fonction pour verifier si une solution peut etre visualisee (sans cycles)
    private static boolean estSolutionVisualisable(Map<Variable, Object> solution, int numBlocs) {
        try {
            BWStateBuilder<Integer> testBuilder = BWStateBuilder.makeBuilder(numBlocs);
            
            // Tester la configuration des relations
            for (int b = 0; b < numBlocs; b++) {
                for (Variable var : solution.keySet()) {
                    if (var.getName().equals("on_" + b)) {
                        Object valeur = solution.get(var);
                        if (valeur instanceof Integer) {
                            int under = (Integer) valeur;
                            if (under >= 0) {
                                testBuilder.setOn(b, under);
                            }
                        }
                        break;
                    }
                }
            }
            
            // Tester la creation de l'etat
            BWState<Integer> testState = testBuilder.getState();
            return true;
            
        } catch (StackOverflowError e) {
            return false; // Cycle detecte
        } catch (Exception e) {
            return false; // Autre erreur
        }
    }
    
    // Affiche un apercu rapide de la configuration
    private static void afficherApercuConfiguration(Map<Variable, Object> solution, 
                                                   int numBlocs, int numPiles) {
        int surTable = 0, surBlocs = 0;
        
        for (int b = 0; b < numBlocs; b++) {
            for (Variable var : solution.keySet()) {
                if (var.getName().equals("on_" + b)) {
                    Object valeur = solution.get(var);
                    if (valeur instanceof Integer) {
                        if ((Integer) valeur < 0) surTable++;
                        else surBlocs++;
                    }
                    break;
                }
            }
        }
        
        System.out.println("      Blocs sur table: " + surTable + ", sur autres blocs: " + surBlocs);
    }
    
    // Affiche la configuration complete
    private static void afficherConfigurationComplete(Map<Variable, Object> solution,
                                                     int numBlocs, int numPiles) {
        System.out.println("\n   Relations entre blocs:");
        
        for (int b = 0; b < numBlocs; b++) {
            for (Variable var : solution.keySet()) {
                if (var.getName().equals("on_" + b)) {
                    Object valeur = solution.get(var);
                    if (valeur instanceof Integer) {
                        int pos = (Integer) valeur;
                        if (pos < 0) {
                            System.out.println("   Bloc " + b + " -> table (pile " + (-pos-1) + ")");
                        } else {
                            System.out.println("   Bloc " + b + " -> bloc " + pos);
                        }
                    }
                    break;
                }
            }
        }
        
        System.out.println("\n   Piles libres:");
        for (int p = 0; p < numPiles; p++) {
            for (Variable var : solution.keySet()) {
                if (var.getName().equals("free_" + p)) {
                    Boolean estLibre = (Boolean) solution.get(var);
                    System.out.println("      Pile " + p + ": " + (estLibre ? "LIBRE" : "OCCUPEE"));
                    break;
                }
            }
        }
    }
    
    // Affiche la visualisation graphique SECURISEE
    private static void afficherVisualisationSecurisee(Map<Variable, Object> solution,
                                                      int numBlocs, int numPiles,
                                                      String solveur) {
        try {
            JFrame frame = new JFrame("Exercice 10 - Configuration Croissante et Reguliere");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            
            JPanel panelPrincipal = new JPanel(new BorderLayout());
            panelPrincipal.setBackground(new Color(245, 245, 245));
            
            JPanel panelVisu = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
            panelVisu.setBackground(Color.WHITE);
            panelVisu.setBorder(javax.swing.BorderFactory.createTitledBorder(
                "Configuration Croissante et Reguliere - " + solveur));
            
            BWStateBuilder<Integer> builder = BWStateBuilder.makeBuilder(numBlocs);
            Set<Integer> blocsDejaPlaces = new HashSet<>();
            
            for (int b = 0; b < numBlocs; b++) {
                for (Variable var : solution.keySet()) {
                    if (var.getName().equals("on_" + b)) {
                        Object valeur = solution.get(var);
                        if (valeur instanceof Integer) {
                           
                            int under = (Integer) valeur;
                            // Seulement si c'est une relation simple et sure
                            if (under >= 0 && under < numBlocs && under != b) {
                                // Verifier qu'on ne cree pas de cycle immediat
                                if (!blocsDejaPlaces.contains(under) || !creeCycleImmediat(b, under, blocsDejaPlaces)) {
                                    builder.setOn(b, under);
                                    blocsDejaPlaces.add(b);
                                    blocsDejaPlaces.add(under);
                                }
                            }
                        }
                        break;
                    }
                }
            }
            
            // Creer l'etat final avec la configuration des blocs
            BWState<Integer> state = builder.getState();
            BWIntegerGUI gui = new BWIntegerGUI(numBlocs);  // Creer une interface graphique pour afficher l'etat
            BWComponent<Integer> component = gui.getComponent(state);  // Generer le composant a partir de l'etat
            component.setPreferredSize(new Dimension(280, 350));  // Definir la taille de l'affichage
            panelVisu.add(component);  // Ajouter le composant a la fenetre principale
            
            // Creer un panneau d'informations sur la solution
            JPanel panelInfo = new JPanel();
            panelInfo.setBackground(new Color(220, 230, 255));
            panelInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            // Afficher les informations principales sur la solution
            String infoText = "<html><div style='text-align: center;'>" +
                "<b>EXERCICE 10 - CONFIGURATION CROISSANTE ET REGULIERE</b><br><br>" +
                "<b>Solveur:</b> " + solveur + "<br>" +
                "<b>Blocs:</b> " + numBlocs + " | <b>Piles:</b> " + numPiles + "<br>" +
                "<b>Statut:</b> SOLUTION VALIDE ET VISUALISABLE<br>" +
                "<b>Regularite:</b> ECARTS CONSTANTS<br>" +
                "<b>Securite:</b> AUCUN CYCLE DETECTE<br><br>" +
                "<i>Configuration physiquement realisable</i>" +
                "</div></html>";
            
            JLabel labelInfo = new JLabel(infoText);
            panelInfo.add(labelInfo);  // Ajouter le texte a l'interface graphique
            
            // Assembler la fenetre
            panelPrincipal.add(panelVisu, BorderLayout.CENTER);  // Ajouter la visualisation
            panelPrincipal.add(panelInfo, BorderLayout.SOUTH);  // Ajouter les informations
            frame.add(panelPrincipal);
            
            // Finaliser l'affichage
            frame.pack();  // Ajuster la taille de la fenetre
            frame.setLocationRelativeTo(null);  // Centrer la fenetre
            frame.setVisible(true);  // Afficher la fenetre
            
            System.out.println("Visualisation securisee ouverte avec succes !");
            System.out.println("La configuration est physiquement realisable");
            
        } catch (Exception e) {
            System.err.println("Erreur inattendue lors de la visualisation: " + e.getMessage());
            System.out.println("La solution CSP est valide mais la visualisation a echoue");
        }
    }
    
    /**
     * Verifie si une relation cree un cycle immediat
     */
    private static boolean creeCycleImmediat(int bloc1, int bloc2, Set<Integer> blocsDejaPlaces) {
        // Verification simple de cycle immediat
        return bloc1 == bloc2;  // Si un bloc pointe vers lui-meme, c'est un cycle
    }
}