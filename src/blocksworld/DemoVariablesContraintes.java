package blocksworld;

/**
 * Classe executable pour l'Exercice 5 - Petite demonstration
 */
public class DemoVariablesContraintes
{
    
    public static void main(String[] args) {
        System.out.println("=== EXERCICE 5 - DEMONSTRATION MONDE DES BLOCS ===");
        System.out.println();
        
        // Exemple 1: Configuration reguliere et croissante
        System.out.println("Configuration 1:");
        System.out.println("Pile 0: [3, 2, 1, 0]");
        System.out.println("Pile 1: vide");
        System.out.println("Pile 2: vide");
        afficherValidation(true, true);
        System.out.println();
        
        // Exemple 2: Configuration reguliere seulement  
        System.out.println("Configuration 2:");
        System.out.println("Pile 0: [0, 2, 4] (ecart +2)");
        System.out.println("Pile 1: [1, 3, 5] (ecart +2)");
        System.out.println("Pile 2: vide");
        afficherValidation(true, false);
        System.out.println();
        
        // Exemple 3: Configuration croissante seulement
        System.out.println("Configuration 3:");
        System.out.println("Pile 0: [2, 0]");
        System.out.println("Pile 1: [3, 1]"); 
        System.out.println("Pile 2: vide");
        afficherValidation(false, true);
        System.out.println();
        
        // Exemple 4: Configuration ni reguliere ni croissante
        System.out.println("Configuration 4:");
        System.out.println("Pile 0: [0, 1] (bloc 0 sur 1)");
        System.out.println("Pile 1: [2]");
        System.out.println("Pile 2: [3]");
        afficherValidation(false, false);
        System.out.println();
        
        // Demonstration des contraintes
        System.out.println("--- CONTRAINTES IMPLEMENTEES ---");
        BlocksWorldVariables vars = new BlocksWorldVariables(3, 2);
        ContraintesMondeBlocs contraintes = new ContraintesMondeBlocs(vars);
        System.out.println("Contraintes de base: " + contraintes.getContraintes().size());
        
        ContraintesRegulieres contraintesReg = new ContraintesRegulieres(vars);
        System.out.println("Contraintes regulieres: " + contraintesReg.getContraintes().size());
        
        ContraintesCroissantes contraintesCroiss = new ContraintesCroissantes(vars);
        System.out.println("Contraintes croissantes: " + contraintesCroiss.getContraintes().size());
    }
    
    private static void afficherValidation(boolean estReguliere, boolean estCroissante) {
        System.out.print("→ ");
        if (estReguliere && estCroissante) {
            System.out.println("REGULIERE et CROISSANTE");
        } else if (estReguliere) {
            System.out.println("REGULIERE mais  NON CROISSANTE");
        } else if (estCroissante) {
            System.out.println(" NON REGULIERE mais CROISSANTE");
        } else {
            System.out.println(" NON REGULIERE et  NON CROISSANTE");
        }
    }
}