package search;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe abstraite de base pour les moteurs de recherche Sokoban
 * Contient les utilitaires communs et la gestion de la grille
 */
public abstract class AbstractSokobanEngine {
    protected char[][] grid;           // Grille du jeu Sokoban
    protected SokobanState startState; // État initial
    protected List<int[]> targets;     // Liste des positions des cibles [x,y]
    protected int width, height;       // Dimensions de la grille
    
    /**
     * Constructeur : initialise la grille à partir d'un tableau de chaînes
     */
    public AbstractSokobanEngine(String[] gridLines) {
        parseGrid(gridLines);
        extractTargets();
        startState = new SokobanState(grid, 0, 0, null, null);
    }
    
    /**
     * Parse les lignes de la grille et construit le tableau 2D
     */
    protected void parseGrid(String[] gridLines) {
        if (gridLines == null || gridLines.length == 0) {
            throw new IllegalArgumentException("Grille vide");
        }
        
        height = gridLines.length;
        width = 0;
        for (String line : gridLines) {
            if (line.length() > width) {
                width = line.length();
            }
        }
        
        grid = new char[height][width];
        for (int i = 0; i < height; i++) {
            String line = gridLines[i];
            for (int j = 0; j < width; j++) {
                if (j < line.length()) {
                    grid[i][j] = line.charAt(j);
                } else {
                    grid[i][j] = '□';  // Remplir avec des espaces vides
                }
            }
        }
    }
    
    /**
     * Extrait toutes les positions des cibles de la grille
     */
    protected void extractTargets() {
        targets = new ArrayList<>();
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                char c = grid[i][j];
                if (c == 'T' || c == '*' || c == '+') {
                    targets.add(new int[]{j, i});
                }
            }
        }
    }
    
    /**
     * Vérifie si une case est un mur
     */
    protected boolean isWall(int x, int y) {
        if (y < 0 || y >= height || x < 0 || x >= width) {
            return true;  // Hors limites = mur
        }
        return grid[y][x] == '■';
    }
    
    /**
     * Vérifie si une case est libre (vide ou cible)
     */
    protected boolean isFree(int x, int y) {
        if (y < 0 || y >= height || x < 0 || x >= width) {
            return false;
        }
        char c = grid[y][x];
        return c == '□' || c == 'T';
    }
    
    /**
     * Retourne la grille
     */
    public char[][] getGrid() {
        return grid;
    }
    
    /**
     * Retourne l'état initial
     */
    public SokobanState getStartState() {
        return startState;
    }
    
    /**
     * Retourne la liste des cibles
     */
    public List<int[]> getTargets() {
        return targets;
    }
    
    /**
     * Affiche la grille
     */
    public void printGrid(char[][] gridToPrint) {
        for (int i = 0; i < gridToPrint.length; i++) {
            System.out.println(new String(gridToPrint[i]));
        }
    }
}