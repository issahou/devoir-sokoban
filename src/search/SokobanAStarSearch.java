package search;

import java.util.*;


public class SokobanAStarSearch {
    private PriorityQueue<SokobanState> openList;
    private Set<String> closedList;
    private Map<String, Integer> bestGCosts;
    private List<int[]> targets;
    private int nodesExplored;
    private long startTime;
    private long endTime;
    private int[][] distanceCache; // Cache des distances Manhattan
    private Set<String> deadlockPositions; // Positions deadlock précalculées
    private int width, height;
    
    private static final int[][] DIRECTIONS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
    private static final String[] DIRECTION_NAMES = {"HAUT", "BAS", "GAUCHE", "DROITE"};
    private static final int MAX_NODES = 200000; // Limite pour éviter explosion
    
    public SokobanAStarSearch(List<int[]> targets, int width, int height) {
        this.targets = targets;
        this.width = width;
        this.height = height;
        this.openList = new PriorityQueue<>();
        this.closedList = new HashSet<>();
        this.bestGCosts = new HashMap<>();
        this.deadlockPositions = new HashSet<>();
        this.nodesExplored = 0;
        
        // Précalcul du cache de distances
        precalculateDistances();
    }
    
    /**
     * Précalcule les distances Manhattan entre toutes positions
     */
    private void precalculateDistances() {
        int size = width * height;
        distanceCache = new int[size][size];
        
        for (int i = 0; i < size; i++) {
            int x1 = i % width;
            int y1 = i / width;
            for (int j = 0; j < size; j++) {
                int x2 = j % width;
                int y2 = j / width;
                distanceCache[i][j] = Math.abs(x1 - x2) + Math.abs(y1 - y2);
            }
        }
    }
    
    /**
     * Recherche A* avec timeout
     */
    public SokobanState search(SokobanState initialState) {
        startTime = System.currentTimeMillis();
        
        // Précalculer les deadlocks de la grille
        detectStaticDeadlocks(initialState.getGrid());
        
        initialState.setHCost(calculateAdvancedHeuristic(initialState));
        openList.add(initialState);
        bestGCosts.put(initialState.getStateId(), 0);
        
        while (!openList.isEmpty()) {
            // Timeout après 30 secondes
            if (System.currentTimeMillis() - startTime > 30000) {
                System.out.println("\n⚠️  Timeout atteint (30s)");
                break;
            }
            
            // Limite de nœuds
            if (nodesExplored > MAX_NODES) {
                System.out.println("\n⚠️  Limite de nœuds atteinte (" + MAX_NODES + ")");
                break;
            }
            
            SokobanState current = openList.poll();
            String currentId = current.getStateId();
            
            if (closedList.contains(currentId)) {
                continue;
            }
            
            closedList.add(currentId);
            nodesExplored++;
            
            
            if (current.isGoal()) {
                endTime = System.currentTimeMillis();
                return current;
            }
            
            // Génération des successeurs avec pruning
            List<SokobanState> successors = generateSuccessorsOptimized(current);
            
            for (SokobanState successor : successors) {
                String successorId = successor.getStateId();
                
                if (closedList.contains(successorId)) {
                    continue;
                }
                
                int newGCost = successor.getGCost();
                Integer bestGCost = bestGCosts.get(successorId);
                
                if (bestGCost == null || newGCost < bestGCost) {
                    bestGCosts.put(successorId, newGCost);
                    openList.add(successor);
                }
            }
        }
        
        endTime = System.currentTimeMillis();
        return null;
    }
    
    /**
     * Génération optimisée des successeurs
     */
    private List<SokobanState> generateSuccessorsOptimized(SokobanState state) {
        List<SokobanState> successors = new ArrayList<>();
        char[][] grid = state.getGrid();
        int px = state.getPlayerX();
        int py = state.getPlayerY();
        
        for (int i = 0; i < DIRECTIONS.length; i++) {
            int[] dir = DIRECTIONS[i];
            int newPx = px + dir[0];
            int newPy = py + dir[1];
            
            if (newPy < 0 || newPy >= grid.length || newPx < 0 || newPx >= grid[0].length) {
                continue;
            }
            
            char targetCell = grid[newPy][newPx];
            
            if (targetCell == '■') {
                continue;
            }
            
            if (targetCell == '□' || targetCell == 'T') {
                SokobanState newState = movePlayer(state, newPx, newPy, DIRECTION_NAMES[i]);
                if (newState != null) {
                    successors.add(newState);
                }
            }
            else if (targetCell == '$' || targetCell == '*') {
                int boxNewX = newPx + dir[0];
                int boxNewY = newPy + dir[1];
                
                if (boxNewY >= 0 && boxNewY < grid.length && 
                    boxNewX >= 0 && boxNewX < grid[0].length) {
                    
                    char boxTargetCell = grid[boxNewY][boxNewX];
                    
                    if (boxTargetCell == '□' || boxTargetCell == 'T') {
                        // Vérification rapide deadlock
                        if (isDeadlockPosition(boxNewX, boxNewY, grid)) {
                            continue; // Skip ce mouvement
                        }
                        
                        SokobanState newState = pushBox(state, newPx, newPy, 
                                                        boxNewX, boxNewY, DIRECTION_NAMES[i]);
                        if (newState != null && !hasAdvancedDeadlock(newState)) {
                            successors.add(newState);
                        }
                    }
                }
            }
        }
        
        return successors;
    }
    
    /**
     * Détecte les positions deadlock statiques (précalcul)
     */
    private void detectStaticDeadlocks(char[][] grid) {
        for (int y = 1; y < grid.length - 1; y++) {
            for (int x = 1; x < grid[y].length - 1; x++) {
                if (grid[y][x] == '□') {
                    // Vérifier si c'est une position deadlock
                    if (isStaticDeadlock(x, y, grid)) {
                        deadlockPositions.add(x + "," + y);
                    }
                }
            }
        }
    }
    
    /**
     * Vérifie si une position est un deadlock statique
     */
    private boolean isStaticDeadlock(int x, int y, char[][] grid) {
        // Si c'est une cible, pas deadlock
        if (grid[y][x] == 'T' || grid[y][x] == '*' || grid[y][x] == '+') {
            return false;
        }
        
        // Deadlock de coin
        boolean topWall = (grid[y-1][x] == '■');
        boolean bottomWall = (grid[y+1][x] == '■');
        boolean leftWall = (grid[y][x-1] == '■');
        boolean rightWall = (grid[y][x+1] == '■');
        
        if ((topWall && leftWall) || (topWall && rightWall) || 
            (bottomWall && leftWall) || (bottomWall && rightWall)) {
            return true;
        }
        
        // Deadlock de ligne (contre un mur sans cibles)
        if (topWall || bottomWall) {
            // Vérifier la ligne horizontale
            boolean hasTarget = false;
            for (int[] target : targets) {
                if (target[1] == y) {
                    hasTarget = true;
                    break;
                }
            }
            if (!hasTarget && (topWall || bottomWall)) {
                return true;
            }
        }
        
        if (leftWall || rightWall) {
            // Vérifier la ligne verticale
            boolean hasTarget = false;
            for (int[] target : targets) {
                if (target[0] == x) {
                    hasTarget = true;
                    break;
                }
            }
            if (!hasTarget && (leftWall || rightWall)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Vérifie rapidement si position est deadlock
     */
    private boolean isDeadlockPosition(int x, int y, char[][] grid) {
        // Si c'est une cible, OK
        if (grid[y][x] == 'T') {
            return false;
        }
        
        // Vérifier cache
        if (deadlockPositions.contains(x + "," + y)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Détection avancée des deadlocks
     */
    private boolean hasAdvancedDeadlock(SokobanState state) {
        // Vérification rapide des deadlocks de base
        if (state.hasDeadlock()) {
            return true;
        }
        
        char[][] grid = state.getGrid();
        
        // Vérifier les caisses côte à côte contre un mur
        for (String boxPos : state.getBoxPositions()) {
            String[] coords = boxPos.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            
            if (grid[y][x] != '*') { // Si pas sur cible
                // Vérifier freeze deadlock (2x2 de caisses)
                if (isFreezeDeadlock(x, y, grid)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Détecte les freeze deadlocks (2x2 boxes)
     */
    private boolean isFreezeDeadlock(int x, int y, char[][] grid) {
        // Vérifier 2x2 de caisses non placées
        if (y + 1 < grid.length && x + 1 < grid[y].length) {
            char topLeft = grid[y][x];
            char topRight = grid[y][x+1];
            char bottomLeft = grid[y+1][x];
            char bottomRight = grid[y+1][x+1];
            
            if ((topLeft == '$' || topLeft == '*') &&
                (topRight == '$' || topRight == '*') &&
                (bottomLeft == '$' || bottomLeft == '*') &&
                (bottomRight == '$' || bottomRight == '*')) {
                
                // Si au moins une n'est pas sur cible = deadlock
                if (topLeft == '$' || topRight == '$' || 
                    bottomLeft == '$' || bottomRight == '$') {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * HEURISTIQUE 
     */
    private int calculateAdvancedHeuristic(SokobanState state) {
        List<int[]> boxes = new ArrayList<>();
        char[][] grid = state.getGrid();
        
        // Extraire caisses non placées
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == '$') {
                    boxes.add(new int[]{j, i});
                }
            }
        }
        
        if (boxes.isEmpty()) {
            return 0;
        }
        
        // Hungarian assignment simplifié
        int totalDist = hungarianAssignment(boxes);
        
        // Ajouter pénalités
        int penalty = 0;
        
        // Pénalité pour caisses dans les coins
        for (int[] box : boxes) {
            if (isNearWall(box[0], box[1], grid)) {
                penalty += 5;
            }
        }
        
        // Pénalité pour distance du joueur à la caisse la plus proche
        int px = state.getPlayerX();
        int py = state.getPlayerY();
        int minPlayerDist = Integer.MAX_VALUE;
        for (int[] box : boxes) {
            int dist = Math.abs(px - box[0]) + Math.abs(py - box[1]);
            minPlayerDist = Math.min(minPlayerDist, dist);
        }
        penalty += minPlayerDist / 2;
        
        return totalDist + penalty;
    }
    
    /**
     * Affectation hongroise simplifiée (greedy)
     */
    private int hungarianAssignment(List<int[]> boxes) {
        int totalDist = 0;
        List<int[]> availableTargets = new ArrayList<>(targets);
        
        // Tri des caisses par distance à la cible la plus proche
        boxes.sort((b1, b2) -> {
            int min1 = Integer.MAX_VALUE;
            int min2 = Integer.MAX_VALUE;
            for (int[] t : targets) {
                min1 = Math.min(min1, Math.abs(b1[0] - t[0]) + Math.abs(b1[1] - t[1]));
                min2 = Math.min(min2, Math.abs(b2[0] - t[0]) + Math.abs(b2[1] - t[1]));
            }
            return Integer.compare(min1, min2);
        });
        
        for (int[] box : boxes) {
            int minDist = Integer.MAX_VALUE;
            int[] bestTarget = null;
            
            for (int[] target : availableTargets) {
                int dist = Math.abs(box[0] - target[0]) + Math.abs(box[1] - target[1]);
                if (dist < minDist) {
                    minDist = dist;
                    bestTarget = target;
                }
            }
            
            if (bestTarget != null) {
                totalDist += minDist;
                availableTargets.remove(bestTarget);
            }
        }
        
        return totalDist;
    }
    
    /**
     * Vérifie si case près d'un mur
     */
    private boolean isNearWall(int x, int y, char[][] grid) {
        if (y > 0 && grid[y-1][x] == '■') return true;
        if (y < grid.length-1 && grid[y+1][x] == '■') return true;
        if (x > 0 && grid[y][x-1] == '■') return true;
        if (x < grid[y].length-1 && grid[y][x+1] == '■') return true;
        return false;
    }
    
    private SokobanState movePlayer(SokobanState state, int newPx, int newPy, String direction) {
        char[][] newGrid = deepCopyGrid(state.getGrid());
        int oldPx = state.getPlayerX();
        int oldPy = state.getPlayerY();
        
        if (newGrid[oldPy][oldPx] == '@') {
            newGrid[oldPy][oldPx] = '□';
        } else if (newGrid[oldPy][oldPx] == '+') {
            newGrid[oldPy][oldPx] = 'T';
        }
        
        if (newGrid[newPy][newPx] == '□') {
            newGrid[newPy][newPx] = '@';
        } else if (newGrid[newPy][newPx] == 'T') {
            newGrid[newPy][newPx] = '+';
        }
        
        SokobanState newState = new SokobanState(newGrid, state.getGCost() + 1, 0, 
                                                  state, direction);
        newState.setHCost(calculateAdvancedHeuristic(newState));
        
        return newState;
    }
    
    private SokobanState pushBox(SokobanState state, int newPx, int newPy, 
                                  int boxNewX, int boxNewY, String direction) {
        char[][] newGrid = deepCopyGrid(state.getGrid());
        int oldPx = state.getPlayerX();
        int oldPy = state.getPlayerY();
        
        if (newGrid[oldPy][oldPx] == '@') {
            newGrid[oldPy][oldPx] = '□';
        } else if (newGrid[oldPy][oldPx] == '+') {
            newGrid[oldPy][oldPx] = 'T';
        }
        
        if (newGrid[newPy][newPx] == '$') {
            newGrid[newPy][newPx] = '□';
        } else if (newGrid[newPy][newPx] == '*') {
            newGrid[newPy][newPx] = 'T';
        }
        
        if (newGrid[newPy][newPx] == '□') {
            newGrid[newPy][newPx] = '@';
        } else if (newGrid[newPy][newPx] == 'T') {
            newGrid[newPy][newPx] = '+';
        }
        
        if (newGrid[boxNewY][boxNewX] == '□') {
            newGrid[boxNewY][boxNewX] = '$';
        } else if (newGrid[boxNewY][boxNewX] == 'T') {
            newGrid[boxNewY][boxNewX] = '*';
        }
        
        SokobanState newState = new SokobanState(newGrid, state.getGCost() + 1, 0, 
                                                  state, direction + " (pousse)");
        newState.setHCost(calculateAdvancedHeuristic(newState));
        
        return newState;
    }
    
    private char[][] deepCopyGrid(char[][] original) {
        char[][] copy = new char[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return copy;
    }
    
    public int getNodesExplored() { return nodesExplored; }
    public long getExecutionTime() { return endTime - startTime; }
}