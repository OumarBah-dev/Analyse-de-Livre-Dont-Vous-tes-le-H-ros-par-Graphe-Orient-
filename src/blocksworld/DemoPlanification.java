package blocksworld;

import planning.Action;
import modelling.Variable;
import java.util.*;

// Imports pour BWUI
import bwmodel.BWStateBuilder;
import bwmodel.BWState;
import bwui.BWIntegerGUI;
import bwui.BWComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Font;

/**
 * Classe principale pour l'exécution des plans - Exercice8
 * Version améliorée avec toutes les fonctionnalités de GestionnairePlanification
 */
public class DemoPlanification
{
    
    public static void main(String[] args) {
        System.out.println("=== EXERCICE 8 : PLANIFICATION ROBUSTE AVANCÉE ===");
        
        // Configuration
        int numBlocs = 4;
        int numPiles = 3;
        
        GestionnairePlanification gestionnaire = new GestionnairePlanification(numBlocs, numPiles);
        
        // États de test
        List<List<Integer>> pilesInitiales = Arrays.asList(
            Arrays.asList(0, 1),
            Arrays.asList(2, 3),
            Arrays.asList()
        );
        
        List<List<Integer>> pilesFinales = Arrays.asList(
            Arrays.asList(3, 2, 1, 0),
            Arrays.asList(),
            Arrays.asList()
        );
        
        System.out.println("\n--- CRÉATION DES ÉTATS ---");
        Map<Variable, Object> etatInitial = gestionnaire.creerEtatDepuisPiles(pilesInitiales);
        Map<Variable, Object> etatFinal = gestionnaire.creerEtatDepuisPiles(pilesFinales);
        
        System.out.println("  Configuration:");
        System.out.println("   • Blocs: " + numBlocs);
        System.out.println("   • Piles: " + numPiles);
        System.out.println("   • État initial: " + pilesInitiales);
        System.out.println("   • État final: " + pilesFinales);
        
        // Afficher les détails des états
        System.out.println("\n--- ANALYSE DES ÉTATS ---");
        gestionnaire.afficherStatistiquesEtat("INITIAL", etatInitial);
        gestionnaire.afficherStatistiquesEtat("FINAL", etatFinal);
        
        // Afficher les détails complets
        System.out.println("\n--- DÉTAILS COMPLETS DES ÉTATS ---");
        gestionnaire.afficherEtatDetaille("INITIAL", etatInitial);
        gestionnaire.afficherEtatDetaille("FINAL", etatFinal);
        
        // Recherche de plan
        System.out.println("\n--- RECHERCHE DE PLAN ---");
        GestionnairePlanification.ResultatPlanification resultat = 
            gestionnaire.trouverPlan(etatInitial, etatFinal);
        
        // Affichage des résultats détaillés
        afficherResultatsComplets(resultat, gestionnaire);
        
        // Simulation graphique si un plan est trouvé
        if (resultat.aReussi()) {
            System.out.println("\n--- LANCEMENT DE LA VISUALISATION COMPLÈTE ---");
            afficherVisualisationComplete(etatInitial, etatFinal, resultat, gestionnaire);
        } else {
            System.out.println("\n Conseil: Essayez avec une configuration plus simple");
            System.out.println("   • Réduisez le nombre de blocs");
            System.out.println("   • Augmentez le nombre de piles");
            System.out.println("   • Simplifiez les états initial et final");
        }
    }
    
    /**
     * Affiche les résultats complets de la planification
     */
    private static void afficherResultatsComplets(GestionnairePlanification.ResultatPlanification resultat,
                                                 GestionnairePlanification gestionnaire) {
        if (resultat.aReussi()) {
            System.out.println("\n PLANIFICATION RÉUSSIE !");
            System.out.println("  MEILLEUR ALGORITHME: " + resultat.meilleurAlgorithme);
            System.out.println("  LONGUEUR DU PLAN: " + resultat.meilleurPlan.size() + " actions");
            
            // Statistiques comparatives détaillées
            System.out.println("\n ANALYSE COMPARATIVE DES ALGORITHMES:");
            System.out.println("┌──────────────────────────┬──────────┬──────────┬──────────────┐");
            System.out.println("│ Algorithme               │ Résultat │ Temps    │ Nœuds        │");
            System.out.println("├──────────────────────────┼──────────┼──────────┼──────────────┤");
            
            for (GestionnairePlanification.ResultatAlgorithme resAlgo : resultat.resultatsAlgorithmes) {
                String resultatStr = resAlgo.aReussi() ? 
                    String.format("%2d actions", resAlgo.plan.size()) : "Échec     ";
                String tempsStr = String.format("%6dms", resAlgo.temps);
                String noeudsStr = resAlgo.noeudsExplores > 0 ? 
                    String.format("%10d", resAlgo.noeudsExplores) : "     N/A   ";
                String marqueur = resAlgo.algorithme.equals(resultat.meilleurAlgorithme) ? "★ " : "  ";
                
                System.out.printf("│ %s%-24s │ %-8s │ %-8s │ %-12s │%n",
                    marqueur, resAlgo.algorithme, resultatStr, tempsStr, noeudsStr);
            }
            System.out.println("└──────────────────────────┴──────────┴──────────┴──────────────┘");
            
            // Détail du plan optimal
            System.out.println("\n DÉTAIL DU PLAN OPTIMAL (" + resultat.meilleurAlgorithme + "):");
            gestionnaire.afficherPlan(resultat.meilleurPlan);
            
            // Analyse de performance
            analyserPerformance(resultat);
            
        } else {
            System.out.println("\n AUCUN PLAN TROUVÉ");
            System.out.println("\n DIAGNOSTIC:");
            
            for (GestionnairePlanification.ResultatAlgorithme resAlgo : resultat.resultatsAlgorithmes) {
                String statut = resAlgo.aReussi() ? " Réussi" : " Échec";
                System.out.println("   • " + resAlgo.algorithme + ": " + statut + 
                                 " (" + resAlgo.temps + "ms, " + resAlgo.noeudsExplores + " nœuds)");
            }
        }
    }
    
    /**
     * Analyse la performance des algorithmes
     */
    private static void analyserPerformance(GestionnairePlanification.ResultatPlanification resultat) {
        if (resultat.resultatsAlgorithmes.size() < 2) return;
        
        System.out.println("\n ANALYSE DE PERFORMANCE:");
        
        // Trouver les algorithmes qui ont réussi
        List<GestionnairePlanification.ResultatAlgorithme> reussis = new ArrayList<>();
        for (GestionnairePlanification.ResultatAlgorithme res : resultat.resultatsAlgorithmes) {
            if (res.aReussi()) reussis.add(res);
        }
        
        if (reussis.size() > 1) {
            // Trouver le plus rapide et le plus économe en nœuds
            GestionnairePlanification.ResultatAlgorithme plusRapide = reussis.get(0);
            GestionnairePlanification.ResultatAlgorithme moinsNoeuds = reussis.get(0);
            
            for (GestionnairePlanification.ResultatAlgorithme res : reussis) {
                if (res.temps < plusRapide.temps) plusRapide = res;
                if (res.noeudsExplores > 0 && res.noeudsExplores < moinsNoeuds.noeudsExplores) 
                    moinsNoeuds = res;
            }
            
            System.out.println("   Plus rapide: " + plusRapide.algorithme + " (" + plusRapide.temps + "ms)");
            if (moinsNoeuds.noeudsExplores > 0) {
                System.out.println("  Plus économe: " + moinsNoeuds.algorithme + " (" + moinsNoeuds.noeudsExplores + " nœuds)");
            }
            
            // Comparaison A* vs recherche non informée
            boolean aStarPresent = false;
            boolean rechercheNonInformeePresent = false;
            
            for (GestionnairePlanification.ResultatAlgorithme res : reussis) {
                if (res.algorithme.contains("A*")) aStarPresent = true;
                if (res.algorithme.equals("BFS") || res.algorithme.equals("DFS")) rechercheNonInformeePresent = true;
            }
            
            if (aStarPresent && rechercheNonInformeePresent) {
                System.out.println("  A* est généralement plus efficace que BFS/DFS pour ce problème");
            }
        }
    }
    
    /**
     * Affiche une visualisation complète avec interface avancée
     */
    private static void afficherVisualisationComplete(Map<Variable, Object> etatInitial,
                                                     Map<Variable, Object> etatFinal,
                                                     GestionnairePlanification.ResultatPlanification resultat,
                                                     GestionnairePlanification gestionnaire) {
        try {
            System.out.println(" Création de l'interface de visualisation...");
            
            int numBlocs = gestionnaire.getVariables().getNumBlocs();
            int numPiles = gestionnaire.getVariables().getNumPiles();
            
            // Calculer les statistiques
            int pilesOccupeesInitial = gestionnaire.compterPilesOccupees(etatInitial);
            int pilesLibresInitial = gestionnaire.compterPilesLibres(etatInitial);
            int pilesOccupeesFinal = gestionnaire.compterPilesOccupees(etatFinal);
            int pilesLibresFinal = gestionnaire.compterPilesLibres(etatFinal);
            
            // Créer la fenêtre principale
            JFrame frame = new JFrame("Planification - Monde des Blocs");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout(10, 10));
            
            // Panel principal avec bordure
            JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
            panelPrincipal.setBackground(new Color(245, 245, 245));
            panelPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            // ===== PANEL SUPÉRIEUR : INFORMATIONS =====
            JPanel panelInfo = new JPanel(new BorderLayout());
            panelInfo.setBackground(new Color(230, 240, 255));
            panelInfo.setBorder(javax.swing.BorderFactory.createTitledBorder(" Informations de Planification"));
            
            String infoText = "<html><div style='text-align: center; font-size: 12px;'>" +
                "<b style='font-size: 14px; color: #0066cc;'>PLANIFICATION RÉUSSIE</b><br><br>" +
                "<b>Configuration:</b> " + numBlocs + " blocs, " + numPiles + " piles<br>" +
                "<b>Meilleur algorithme:</b> " + resultat.meilleurAlgorithme + "<br>" +
                "<b>Longueur du plan:</b> " + resultat.meilleurPlan.size() + " actions<br>" +
                "<b>État initial:</b> " + pilesOccupeesInitial + " pile(s) occupée(s), " + pilesLibresInitial + " libre(s)<br>" +
                "<b>État final:</b> " + pilesOccupeesFinal + " pile(s) occupée(s), " + pilesLibresFinal + " libre(s)" +
                "</div></html>";
            
            JLabel labelInfo = new JLabel(infoText);
            labelInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
            panelInfo.add(labelInfo, BorderLayout.CENTER);
            
            // ===== PANEL CENTRAL : VISUALISATION DES ÉTATS =====
            JPanel panelEtats = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
            panelEtats.setBackground(Color.WHITE);
            panelEtats.setBorder(javax.swing.BorderFactory.createTitledBorder(" États Initial et Final"));
            
            // État initial
            JPanel panelInitial = creerPanelEtatAvance(etatInitial, gestionnaire.getVariables(), 
                "État Initial", new Color(70, 130, 180), pilesOccupeesInitial, pilesLibresInitial);
            
            // État final
            JPanel panelFinal = creerPanelEtatAvance(etatFinal, gestionnaire.getVariables(), 
                "État Final", new Color(220, 80, 60), pilesOccupeesFinal, pilesLibresFinal);
            
            panelEtats.add(panelInitial);
            panelEtats.add(panelFinal);
            
            // ===== PANEL INFÉRIEUR : DÉTAIL DU PLAN =====
            JPanel panelPlan = new JPanel(new BorderLayout());
            panelPlan.setBackground(new Color(255, 250, 240));
            panelPlan.setBorder(javax.swing.BorderFactory.createTitledBorder(" Plan d'Actions (" + resultat.meilleurPlan.size() + " étapes)"));
            
            JTextArea textAreaPlan = new JTextArea();
            textAreaPlan.setEditable(false);
            textAreaPlan.setBackground(new Color(255, 255, 240));
            textAreaPlan.setFont(new Font("Monospaced", Font.PLAIN, 11));
            
            // Construire le texte du plan
            StringBuilder planText = new StringBuilder();
            for (int i = 0; i < resultat.meilleurPlan.size(); i++) {
                Action action = resultat.meilleurPlan.get(i);
                planText.append(String.format("%2d. %s%n", i + 1, simplifierAction(action.toString())));
            }
            
            textAreaPlan.setText(planText.toString());
            JScrollPane scrollPane = new JScrollPane(textAreaPlan);
            scrollPane.setPreferredSize(new Dimension(600, 120));
            panelPlan.add(scrollPane, BorderLayout.CENTER);
            
            // ===== ASSEMBLAGE FINAL =====
            panelPrincipal.add(panelInfo, BorderLayout.NORTH);
            panelPrincipal.add(panelEtats, BorderLayout.CENTER);
            panelPrincipal.add(panelPlan, BorderLayout.SOUTH);
            
            frame.add(panelPrincipal);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            
            System.out.println(" Interface de visualisation ouverte avec succès !");
            System.out.println(" Vous pouvez voir le plan détaillé dans la fenêtre");
            
        } catch (Exception e) {
            System.err.println(" Erreur lors de la création de l'interface: " + e.getMessage());
            // Fallback: afficher une version simple
            afficherEtatsCoteACoteSimple(etatInitial, etatFinal, resultat.meilleurPlan, gestionnaire.getVariables());
        }
    }
    
    /**
     * Crée un panel d'état avancé avec meilleure présentation
     */
    private static JPanel creerPanelEtatAvance(Map<Variable, Object> etat, 
                                              BlocksWorldVariables variables, 
                                              String titre, Color couleur,
                                              int pilesOccupees, int pilesLibres) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        
        // En-tête avec statistiques
        JPanel panelEntete = new JPanel(new BorderLayout());
        panelEntete.setBackground(couleur.brighter());
        panelEntete.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        String titreComplet = "<html><b>" + titre + "</b><br>" +
                            "<small>Piles: " + pilesOccupees + " occupée(s), " + pilesLibres + " libre(s)</small></html>";
        
        JLabel labelTitre = new JLabel(titreComplet);
        labelTitre.setForeground(Color.WHITE);
        panelEntete.add(labelTitre, BorderLayout.CENTER);
        
        // Visualisation des blocs
        BWIntegerGUI gui = new BWIntegerGUI(variables.getNumBlocs());
        BWComponent<Integer> component = gui.getComponent(makeBWState(etat, variables));
        component.setPreferredSize(new Dimension(220, 280));
        
        // Assemblage du panel
        panel.add(panelEntete, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        
        // Bordure colorée
        panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(couleur.darker(), 3),
            javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        return panel;
    }
    
    /**
     * Simplifie l'affichage d'une action pour plus de lisibilité
     */
    private static String simplifierAction(String action) {
        // Supprimer les détails trop verbeux
        String simplifiee = action
            .replaceAll("BasicAction\\[", "")
            .replaceAll("\\]", "")
            .replaceAll("preconditions=\\{", "Pré: ")
            .replaceAll("\\}, effets=\\{", " → Eff: ")
            .replaceAll("\\}, cost=[0-9.]*", "");
        
        // Limiter la longueur
        if (simplifiee.length() > 80) {
            simplifiee = simplifiee.substring(0, 77) + "...";
        }
        
        return simplifiee;
    }
    
    /**
     * Version de fallback simple pour l'affichage
     */
    private static void afficherEtatsCoteACoteSimple(Map<Variable, Object> etatInitial,
                                                   Map<Variable, Object> etatFinal,
                                                   List<Action> plan,
                                                   BlocksWorldVariables variables) {
        try {
            JFrame frame = new JFrame("Planification Simple");
            
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
            panel.setBackground(new Color(240, 240, 240));
            
            // États simples
            BWIntegerGUI gui = new BWIntegerGUI(variables.getNumBlocs());
            
            BWComponent<Integer> compInitial = gui.getComponent(makeBWState(etatInitial, variables));
            compInitial.setPreferredSize(new Dimension(200, 250));
            
            BWComponent<Integer> compFinal = gui.getComponent(makeBWState(etatFinal, variables));
            compFinal.setPreferredSize(new Dimension(200, 250));
            
            panel.add(compInitial);
            panel.add(compFinal);
            
            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            
        } catch (Exception e) {
            System.err.println(" Échec de la visualisation de fallback");
        }
    }
    
    /**
     * Convertit un état en BWState pour la visualisation
     */
    private static BWState<Integer> makeBWState(Map<Variable, Object> etat, BlocksWorldVariables variables) {
        int numBlocs = variables.getNumBlocs();
        BWStateBuilder<Integer> builder = BWStateBuilder.makeBuilder(numBlocs);
        
        for (int b = 0; b < numBlocs; b++) {
            Variable onB = variables.getVariableSur(b);
            Object valeur = etat.get(onB);
            
            if (valeur instanceof Integer) {
                int under = (Integer) valeur;
                if (under >= 0) {
                    builder.setOn(b, under);
                }
            }
        }
        
        return builder.getState();
    }
}