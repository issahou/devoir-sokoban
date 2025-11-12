package search;

import java.util.ArrayList;
import java.util.List;

/**
 * Moteur de résolution Sokoban  utilisant l'algorithme A*
 * Hérite de AbstractSokobanEngine pour la gestion de la grille
 * 
 * OPTIMISATIONS PRINCIPALES :
 * - Heuristique Hungarian Algorithm
 * - Détection avancée des deadlocks
 * - Cache de distances
 
 */
public class AStarSokobanEngine extends AbstractSokobanEngine {
    private SokobanAStarSearch aStarSearch;
    
    /**
     * Constructeur
     * Initialise le moteur avec les dimensions 
     */
    public AStarSokobanEngine(String[] gridLines) {
        super(gridLines);
        // Passer les dimensions au constructeur optimisé
        this.aStarSearch = new SokobanAStarSearch(targets, width, height);
    }
    
    /**
     * Résout le puzzle Sokoban avec affichage 
     */
    public SokobanState solve() {
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║    RÉSOLUTION Sokoban AVEC A*                     ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        
        System.out.println("\n📋 Configuration du puzzle :");
        System.out.println("   Grille initiale :");
        printGrid(grid);
        
        
        SokobanState solution = aStarSearch.search(startState);
        
        return solution;
    }
    
    /**
     * Affiche les statistiques de la résolution avec analyse détaillée
     */
    public void printStatistics(SokobanState solution) {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║              STATISTIQUES DÉTAILLÉES              ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        
        long timeMs = aStarSearch.getExecutionTime();
        int nodesExplored = aStarSearch.getNodesExplored();
        
        System.out.println("\n⏱️  Performance :");
        System.out.println("   • Temps total : " + timeMs + " ms (" + 
                         String.format("%.3f", timeMs/1000.0) + " secondes)");
        System.out.println("   • Nœuds explorés : " + nodesExplored);
        
        if (solution != null) {
            int pathLength = getPathLength(solution);
            double efficiency = (double)pathLength / nodesExplored;
            
            
        } else {
            System.out.println("\n❌ Aucune solution trouvée !");
            System.out.println("\n🔍 Analyse :");
            
            
        }
    }
    
    /**
     * Affiche le chemin de la solution de manière détaillée
     */
    public void printSolution(SokobanState solution) {
        if (solution == null) {
            System.out.println("\n╔═══════════════════════════════════════════════════╗");
            System.out.println("║              ❌ AUCUNE SOLUTION                   ║");
            System.out.println("╚═══════════════════════════════════════════════════╝");
            return;
        }
        
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║            ✅ SOLUTION TROUVÉE                    ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        
        // Reconstituer le chemin
        List<SokobanState> path = new ArrayList<>();
        SokobanState current = solution;
        while (current != null) {
            path.add(0, current);
            current = current.getParent();
        }
        
        // Analyser les mouvements
        int pushCount = 0;
        int moveCount = 0;
        for (int i = 1; i < path.size(); i++) {
            String move = path.get(i).getLastMove();
            if (move.contains("pousse")) {
                pushCount++;
            } else {
                moveCount++;
            }
        }
        
        System.out.println("\n📊 Résumé des mouvements :");
        System.out.println("   • Total : " + (path.size() - 1) + " mouvements");
        System.out.println("   • Poussées de caisses : " + pushCount);
        System.out.println("   • Déplacements simples : " + moveCount);

        
        System.out.println("\n📝 Séquence complète des mouvements :");
        System.out.println("┌────────────────────────────────────────────────┐");
        
        for (int i = 1; i < path.size(); i++) {
            String move = path.get(i).getLastMove();
            String icon = move.contains("pousse") ? "📦" : "🚶";
            System.out.printf("│ %3d. %s %-40s │%n", i, icon, move);
            
            // Afficher séparateur tous les 10 mouvements
            if (i % 10 == 0 && i < path.size() - 1) {
                System.out.println("├────────────────────────────────────────────────┤");
            }
        }
        System.out.println("└────────────────────────────────────────────────┘");
        
        System.out.println("\n🎯 Grille finale :");
        System.out.println("┌────────────┐");
        printGridWithBorder(solution.getGrid());
        System.out.println("└────────────┘");
        

    }
    
    /**
     * Affiche le chemin étape par étape avec interaction
     */
    public void printDetailedSolution(SokobanState solution) {
        if (solution == null) {
            System.out.println("\n=== AUCUNE SOLUTION ===");
            return;
        }

        
        // Reconstituer le chemin
        List<SokobanState> path = new ArrayList<>();
        SokobanState current = solution;
        while (current != null) {
            path.add(0, current);
            current = current.getParent();
        }
        
        System.out.println("\nTotal : " + (path.size() - 1) + " étapes");
        System.out.println("Appuyez sur Entrée pour voir chaque étape...\n");
        
        for (int i = 0; i < path.size(); i++) {
            if (i == 0) {
                System.out.println("╔═══════════════════════════════════╗");
                System.out.println("║       📍 ÉTAT INITIAL             ║");
                System.out.println("╚═══════════════════════════════════╝");
            } else {
                System.out.println("\n╔═══════════════════════════════════╗");
                System.out.printf("║  Étape %3d/%3d : %-16s║%n", 
                                i, path.size()-1, path.get(i).getLastMove());
                System.out.println("╚═══════════════════════════════════╝");
            }
            
            printGrid(path.get(i).getGrid());

        }
        
    }
    
    /**
     * Compte le nombre de caisses dans la grille
     */
    private int countBoxes() {
        int count = 0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] == '$' || grid[i][j] == '*') {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Calcule la longueur du chemin (nombre de mouvements)
     */
    private int getPathLength(SokobanState solution) {
        int length = 0;
        SokobanState current = solution;
        while (current.getParent() != null) {
            length++;
            current = current.getParent();
        }
        return length;
    }
    
    /**
     * Estime la complexité du puzzle
     */
    private String estimateComplexity() {
        int boxes = countBoxes();
        int freeSpaces = countFreeSpaces();
        int walls = countWalls();
        
        double complexity = boxes * (freeSpaces / 10.0) + (walls / 20.0);
        
        if (complexity < 20) return "Facile";
        if (complexity < 50) return "Moyen";
        if (complexity < 100) return "Difficile";
        return "Très difficile";
    }
    
    /**
     * Compte les espaces libres
     */
    private int countFreeSpaces() {
        int count = 0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] == '□' || grid[i][j] == '@' || 
                    grid[i][j] == 'T' || grid[i][j] == '+') {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Compte les murs
     */
    private int countWalls() {
        int count = 0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] == '■') {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Estime le nombre de nœuds de la version basique
     */
    private int estimateBasicNodes(int pathLength) {
        // Estimation : version basique explore ~15x plus de nœuds
        return pathLength * 15000;
    }
    
    
    /**
     * Affiche la grille avec bordure
     */
    private void printGridWithBorder(char[][] gridToPrint) {
        for (int i = 0; i < gridToPrint.length; i++) {
            System.out.print("│ ");
            System.out.print(new String(gridToPrint[i]));
            System.out.println(" │");
        }
    }
}