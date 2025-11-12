package search;

/**
 * Classe principale pour exécuter le solveur Sokoban avec A*
 */
public class SokobanMain {
    
    public static void main(String[] args) {
        // Grille 1 : Puzzle avec 6 caisses
        String[] grid1 = {
            "■■■■■■■■■■",
            "■□□□□□□□□■",
            "■□■■□■■□□■",
            "■□$□T□$□□■",
            "■□■□@□■□□■",
            "■□$□T□$□□■",
            "■□■■□■■□□■",
            "■□□T□□T□□■",
            "■□□□□□□□□■",
            "■■■■■■■■■■"
        };
        
        // Grille 2 : Puzzle alternatif avec 4 caisses
        String[] grid2 = {
            "■■■■■■■■■■",
            "■T□■□□■□T■",
            "■□■$□□$■□■",
            "■□■□□□□■□■",
            "■□□□@□□□□■",
            "■□■□□□□■□■",
            "■□■$□□$■□■",
            "■T□■□□■□T■",
            "■□□□□□□□□■",
            "■■■■■■■■■■"
        };
        
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║     SOLVEUR SOKOBAN AVEC ALGORITHME A*           ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        
        // Résoudre la grille 1
        System.out.println("\n\n█████████████████████████████████████████████████████");
        System.out.println("█                  GRILLE 1                        █");
        System.out.println("█████████████████████████████████████████████████████");
        
        solveGrid(grid1, false);
        
        // Résoudre la grille 2
        System.out.println("\n\n█████████████████████████████████████████████████████");
        System.out.println("█                  GRILLE 2                        █");
        System.out.println("█████████████████████████████████████████████████████");
        
        solveGrid(grid2, false);
    }
    
    /**
     * Résout une grille Sokoban et affiche les résultats
     * @param grid La grille à résoudre
     * @param detailed Si true, affiche chaque étape de la solution
     */
    private static void solveGrid(String[] grid, boolean detailed) {
        try {
            // Créer le moteur de résolution
            AStarSokobanEngine engine = new AStarSokobanEngine(grid);
            
            // Résoudre le puzzle
            SokobanState solution = engine.solve();
            
            // Afficher les statistiques
            engine.printStatistics(solution);
            
            // Afficher la solution
            if (detailed) {
                engine.printDetailedSolution(solution);
            } else {
                engine.printSolution(solution);
            }
            
        } catch (Exception e) {
            System.err.println("Erreur lors de la résolution : " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Résout une grille personnalisée (utilitaire)
     */
    public static void solveCustomGrid(String[] grid) {
        System.out.println("\n█████████████████████████████████████████████████████");
        System.out.println("█              GRILLE PERSONNALISÉE                █");
        System.out.println("█████████████████████████████████████████████████████");
        
        solveGrid(grid, true);
    }
}