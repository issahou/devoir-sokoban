package search;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Représente un état du jeu Sokoban
 * Contient la position du joueur, les positions des caisses, et les coûts
 */
public class SokobanState implements Comparable<SokobanState> {
    private char[][] grid;              // Grille actuelle
    private int playerX, playerY;       // Position du joueur
    private Set<String> boxPositions;   // Positions des caisses (format "x,y")
    private int gCost;                  // Coût réel depuis le début
    private int hCost;                  // Coût heuristique estimé
    private SokobanState parent;        // État parent pour reconstituer le chemin
    private String lastMove;            // Dernier mouvement effectué
    
    /**
     * Constructeur
     */
    public SokobanState(char[][] grid, int gCost, int hCost, 
                        SokobanState parent, String lastMove) {
        this.grid = deepCopyGrid(grid);
        this.gCost = gCost;
        this.hCost = hCost;
        this.parent = parent;
        this.lastMove = lastMove;
        this.boxPositions = new HashSet<>();
        
        // Extraire la position du joueur et des caisses
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                char c = grid[i][j];
                if (c == '@' || c == '+') {
                    playerX = j;
                    playerY = i;
                }
                if (c == '$' || c == '*') {
                    boxPositions.add(j + "," + i);
                }
            }
        }
    }
    
    /**
     * Copie profonde de la grille
     */
    private char[][] deepCopyGrid(char[][] original) {
        if (original == null) return null;
        char[][] copy = new char[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return copy;
    }
    
    /**
     * Calcule le coût total f = g + h
     */
    public int getFCost() {
        return gCost + hCost;
    }
    
    /**
     * Vérifie si l'état est gagnant (toutes les caisses sur les cibles)
     */
    public boolean isGoal() {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                // Si une caisse n'est pas sur une cible, pas encore gagné
                if (grid[i][j] == '$') {
                    return false;
                }
            }
        }
        return true;
    }
    
    /**
     * Génère un identifiant unique pour l'état (pour éviter les doublons)
     */
    public String getStateId() {
        StringBuilder sb = new StringBuilder();
        sb.append(playerX).append(",").append(playerY).append("|");
        
        // Trier les positions des caisses pour avoir un ID cohérent
        boxPositions.stream().sorted().forEach(pos -> sb.append(pos).append(";"));
        
        return sb.toString();
    }
    
    /**
     * Comparaison pour la priority queue (ordre croissant de fCost)
     */
    @Override
    public int compareTo(SokobanState other) {
        int fCompare = Integer.compare(this.getFCost(), other.getFCost());
        if (fCompare != 0) return fCompare;
        // Si même fCost, privilégier le hCost le plus faible
        return Integer.compare(this.hCost, other.hCost);
    }
    
    /**
     * Vérifie si une caisse est dans un coin mort (deadlock)
     */
    public boolean hasDeadlock() {
        for (String boxPos : boxPositions) {
            String[] coords = boxPos.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            
            // Si la caisse n'est pas sur une cible
            if (grid[y][x] != '*') {
                // Vérifier les coins
                if (isCornerDeadlock(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Vérifie si une caisse est bloquée dans un coin
     */
    private boolean isCornerDeadlock(int x, int y) {
        boolean topWall = (y == 0 || grid[y-1][x] == '■');
        boolean bottomWall = (y == grid.length-1 || grid[y+1][x] == '■');
        boolean leftWall = (x == 0 || grid[y][x-1] == '■');
        boolean rightWall = (x == grid[y].length-1 || grid[y][x+1] == '■');
        
        // Coin haut-gauche
        if (topWall && leftWall) return true;
        // Coin haut-droite
        if (topWall && rightWall) return true;
        // Coin bas-gauche
        if (bottomWall && leftWall) return true;
        // Coin bas-droite
        if (bottomWall && rightWall) return true;
        
        return false;
    }
    
    // Getters et setters
    public char[][] getGrid() { return grid; }
    public int getPlayerX() { return playerX; }
    public int getPlayerY() { return playerY; }
    public int getGCost() { return gCost; }
    public int getHCost() { return hCost; }
    public SokobanState getParent() { return parent; }
    public String getLastMove() { return lastMove; }
    public Set<String> getBoxPositions() { return boxPositions; }
    
    public void setHCost(int hCost) { this.hCost = hCost; }
}