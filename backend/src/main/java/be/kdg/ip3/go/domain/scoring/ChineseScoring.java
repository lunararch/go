package be.kdg.ip3.go.domain.scoring;

import be.kdg.ip3.go.domain.*;

import java.util.*;

/**
 * Chinese scoring counts:
 * - All stones of a player's color on the board
 * - All empty points surrounded entirely by that player's stones (territory)
 * - Dead stones are removed from the board and count as opponent's territory
 * - Komi (compensation points) is added to White's score
 */
public class ChineseScoring {

    public ScoringResult calculate(Board board, DeadStones deadStones, double komi) {
        int boardSize = board.getSize();
        
        StoneColor[][] workingGrid = createWorkingGrid(board, deadStones);
        
        int blackStones = 0;
        int whiteStones = 0;
        int blackDeadCaptured = 0;
        int whiteDeadCaptured = 0;
        
        Map<Position, StoneColor> deadStonesMap = new HashMap<>();
        
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Position pos = Position.of(row, col);
                StoneColor originalStone = board.getStoneAt(pos);
                
                if (deadStones.isDead(pos)) {
                    if (originalStone == StoneColor.BLACK) {
                        whiteDeadCaptured++;
                        deadStonesMap.put(pos, StoneColor.BLACK);
                    } else if (originalStone == StoneColor.WHITE) {
                        blackDeadCaptured++;
                        deadStonesMap.put(pos, StoneColor.WHITE);
                    }
                } else {
                    if (originalStone == StoneColor.BLACK) {
                        blackStones++;
                    } else if (originalStone == StoneColor.WHITE) {
                        whiteStones++;
                    }
                }
            }
        }
        
        TerritoryResult territory = calculateTerritory(workingGrid, boardSize);

        double blackScore = blackStones + territory.blackTerritory;
        double whiteScore = whiteStones + territory.whiteTerritory + komi;
        
        StoneColor winner = ScoringResult.determineWinner(blackScore, whiteScore);
        double scoreDifference = Math.abs(blackScore - whiteScore);
        
        return new ScoringResult(
                blackScore,
                whiteScore,
                territory.blackTerritory,
                territory.whiteTerritory,
                blackStones,
                whiteStones,
                blackDeadCaptured,
                whiteDeadCaptured,
                komi,
                winner,
                scoreDifference,
                territory.blackTerritoryPositions,
                territory.whiteTerritoryPositions,
                territory.neutralPositions,
                deadStonesMap
        );
    }

    private StoneColor[][] createWorkingGrid(Board board, DeadStones deadStones) {
        int size = board.getSize();
        StoneColor[][] grid = new StoneColor[size][size];
        
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Position pos = Position.of(row, col);
                if (deadStones.isDead(pos)) {
                    grid[row][col] = StoneColor.EMPTY;
                } else {
                    grid[row][col] = board.getStoneAt(pos);
                }
            }
        }
        
        return grid;
    }

    private TerritoryResult calculateTerritory(StoneColor[][] grid, int boardSize) {
        boolean[][] visited = new boolean[boardSize][boardSize];
        
        Set<Position> blackTerritory = new HashSet<>();
        Set<Position> whiteTerritory = new HashSet<>();
        Set<Position> neutral = new HashSet<>();
        
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (!visited[row][col] && grid[row][col] == StoneColor.EMPTY) {
                    RegionResult region = floodFillRegion(grid, boardSize, row, col, visited);
                    
                    if (region.touchesBlack && !region.touchesWhite) {
                        blackTerritory.addAll(region.positions);
                    } else if (region.touchesWhite && !region.touchesBlack) {
                        whiteTerritory.addAll(region.positions);
                    } else {
                        neutral.addAll(region.positions);
                    }
                } else {
                    visited[row][col] = true;
                }
            }
        }
        
        return new TerritoryResult(
                blackTerritory.size(),
                whiteTerritory.size(),
                blackTerritory,
                whiteTerritory,
                neutral
        );
    }

    private RegionResult floodFillRegion(StoneColor[][] grid, int boardSize, 
                                          int startRow, int startCol, boolean[][] visited) {
        Set<Position> positions = new HashSet<>();
        boolean touchesBlack = false;
        boolean touchesWhite = false;
        
        Queue<Position> queue = new LinkedList<>();
        Position start = Position.of(startRow, startCol);
        queue.add(start);
        visited[startRow][startCol] = true;
        
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            positions.add(current);
            
            for (Position adjacent : current.getAdjacent()) {
                if (!adjacent.isValid(boardSize)) {
                    continue;
                }
                
                int adjRow = adjacent.row();
                int adjCol = adjacent.col();
                StoneColor adjColor = grid[adjRow][adjCol];
                
                if (adjColor == StoneColor.BLACK) {
                    touchesBlack = true;
                } else if (adjColor == StoneColor.WHITE) {
                    touchesWhite = true;
                } else if (!visited[adjRow][adjCol]) {
                    visited[adjRow][adjCol] = true;
                    queue.add(adjacent);
                }
            }
        }
        
        return new RegionResult(positions, touchesBlack, touchesWhite);
    }

    private record TerritoryResult(
            int blackTerritory,
            int whiteTerritory,
            Set<Position> blackTerritoryPositions,
            Set<Position> whiteTerritoryPositions,
            Set<Position> neutralPositions
    ) {}

    private record RegionResult(
            Set<Position> positions,
            boolean touchesBlack,
            boolean touchesWhite
    ) {}
}
