package be.kdg.ip3.go.ai;

import be.kdg.ip3.go.api.dto.AiGameStateRequest;
import be.kdg.ip3.go.api.dto.AiMoveResponse;
import be.kdg.ip3.go.api.dto.AiMoveResponseDto;
import be.kdg.ip3.go.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Aggressive AI player for Go using tactical and strategic move selection.
 * 
 * This AI can work in two modes:
 * 1. Direct domain object mode: generateMove(GoGame, StoneColor)
 * 2. JSON mode: generateMoveFromJson(AiGameStateRequest) - for external AI compatibility
 * 
 * Priority order:
 * 1. Capture opponent stones (atari and killing moves)
 * 2. Attack weak opponent groups (reduce their liberties)
 * 3. Defend own groups in atari
 * 4. Invade opponent territory
 * 5. Extend influence and build territory
 * 6. Strategic star points in opening
 */
@Component
public class MockAiPlayer {

    private static final Logger log = LoggerFactory.getLogger(MockAiPlayer.class);
    private static final Random random = new Random();
    private static final double BLUNDER_PROBABILITY = 0.03;

    public List<Position> getCandidateMoves(GoGame game, StoneColor aiColor, int maxCandidates) {
        Board board = game.getBoard();
        int boardSize = game.getBoardSize();
        String lastBoardHash = game.getLastBoardHash();

        log.info("AI {} generating {} candidate moves for board size {}", aiColor, maxCandidates, boardSize);

        List<MoveCandidate> allValidMoves = findAllValidMoves(board, boardSize, aiColor, lastBoardHash);

        if (allValidMoves.isEmpty()) {
            log.info("AI player {} has no valid moves available", aiColor);
            return List.of();
        }

        log.debug("Found {} valid moves for AI", allValidMoves.size());

        allValidMoves.sort((a, b) -> Double.compare(b.score, a.score));

        return allValidMoves.stream()
                .limit(maxCandidates)
                .map(mc -> mc.position)
                .toList();
    }

    public AiMoveResponseDto generateMove(GoGame game, StoneColor aiColor) {
        Board board = game.getBoard();
        int boardSize = game.getBoardSize();
        String lastBoardHash = game.getLastBoardHash();

        log.info("AI {} generating aggressive move for board size {}", aiColor, boardSize);

        List<MoveCandidate> allValidMoves = findAllValidMoves(board, boardSize, aiColor, lastBoardHash);

        if (allValidMoves.isEmpty()) {
            log.info("AI player {} has no valid moves available, will pass", aiColor);
            return AiMoveResponseDto.pass();
        }

        log.debug("Found {} valid moves for AI", allValidMoves.size());

        allValidMoves.sort((a, b) -> Double.compare(b.score, a.score));

        MoveCandidate chosen;

        if (shouldBlunder(allValidMoves.size())) {
            int randomIndex = random.nextInt(Math.min(5, allValidMoves.size()));
            chosen = allValidMoves.get(randomIndex);
            log.info("🎲 AI blundered! Chose move {} instead of best move", randomIndex);
        } else {
            chosen = selectFromTopMoves(allValidMoves);
        }

        log.info("AI chose position ({}, {}) with score={}", 
                chosen.position.row(), chosen.position.col(), chosen.score);

        return AiMoveResponseDto.move(chosen.position.row(), chosen.position.col());
    }

    public AiMoveResponse generateMoveFromJson(AiGameStateRequest gameState) {
        return generateMoveFromJson(gameState, null);
    }
    
    public AiMoveResponse generateMoveFromJson(AiGameStateRequest gameState, String lastBoardHash) {
        log.info("AI generating move from JSON for game {} ({}x{} board)", 
                gameState.gameId(), gameState.boardSize(), gameState.boardSize());
        
        Board board = convertJsonBoardToDomain(gameState);
        StoneColor aiColor = gameState.getCurrentPlayerColor();
        int boardSize = gameState.boardSize();
        
        log.info("AI {} generating aggressive move for board size {}", aiColor, boardSize);

        List<MoveCandidate> allValidMoves = findAllValidMoves(board, boardSize, aiColor, lastBoardHash);

        if (allValidMoves.isEmpty()) {
            log.info("AI player {} has no valid moves available, will pass", aiColor);
            return AiMoveResponse.pass("No valid moves available");
        }

        log.debug("Found {} valid moves for AI", allValidMoves.size());

        allValidMoves.sort((a, b) -> Double.compare(b.score, a.score));

        MoveCandidate chosen;
        String reasoning;

        if (shouldBlunder(allValidMoves.size())) {
            int randomIndex = random.nextInt(Math.min(5, allValidMoves.size()));
            chosen = allValidMoves.get(randomIndex);
            reasoning = "Exploratory move at position (" + chosen.position.row() + "," + chosen.position.col() + ")";
            log.info("🎲 AI blundered! Chose move {} instead of best move", randomIndex);
        } else {
            chosen = selectFromTopMoves(allValidMoves);
            reasoning = generateReasoning(chosen, allValidMoves.size());
        }

        double confidence = calculateConfidence(chosen, allValidMoves);

        log.info("AI chose position ({}, {}) with score={}, confidence={}", 
                chosen.position.row(), chosen.position.col(), chosen.score, confidence);

        return AiMoveResponse.move(chosen.position.row(), chosen.position.col(), confidence, reasoning);
    }

    private Board convertJsonBoardToDomain(AiGameStateRequest gameState) {
        return Board.fromStringArray(gameState.board());
    }

    private String generateReasoning(MoveCandidate chosen, int totalMoves) {
        StringBuilder reason = new StringBuilder();
        reason.append("Selected move at (").append(chosen.position.row())
              .append(",").append(chosen.position.col()).append(")");
        
        if (chosen.score >= 150) {
            reason.append(" - Capturing move with high tactical value");
        } else if (chosen.score >= 80) {
            reason.append(" - Strong attacking/defensive move");
        } else if (chosen.score >= 40) {
            reason.append(" - Strategic positioning move");
        } else if (chosen.score >= 15) {
            reason.append(" - Opening/influence move");
        } else {
            reason.append(" - Best available move");
        }
        
        reason.append(" (score: ").append(String.format("%.1f", chosen.score))
              .append(", evaluated ").append(totalMoves).append(" moves)");
        
        return reason.toString();
    }

    private double calculateConfidence(MoveCandidate chosen, List<MoveCandidate> allMoves) {
        if (allMoves.isEmpty() || allMoves.size() == 1) {
            return 1.0;
        }
        
        double topScore = allMoves.getFirst().score;
        double secondScore = allMoves.size() > 1 ? allMoves.get(1).score : 0;
        
        double scoreDiff = topScore - secondScore;
        double baseConfidence = Math.min(1.0, chosen.score / 100.0);
        double diffBonus = Math.min(0.3, scoreDiff / 50.0);
        
        return Math.min(1.0, Math.max(0.1, baseConfidence + diffBonus));
    }

    private List<MoveCandidate> findAllValidMoves(Board board, int boardSize, StoneColor color, String lastBoardHash) {
        List<MoveCandidate> validMoves = new ArrayList<>();

        Set<Position> opponentAtariPoints = findAtariPoints(board, boardSize, color.opposite());
        Set<Position> ownAtariPoints = findAtariPoints(board, boardSize, color);
        Set<Position> opponentWeakGroupLiberties = findWeakGroupLiberties(board, boardSize, color.opposite());

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Position pos = Position.of(row, col);
                
                if (!board.getStoneAt(pos).isEmpty()) {
                    continue;
                }

                try {
                    Board testBoard = board.withMove(pos, color);
                    
                    if (lastBoardHash != null && testBoard.getBoardHash().equals(lastBoardHash)) {
                        log.trace("Skipping Ko violation at ({}, {})", row, col);
                        continue;
                    }
                    
                    double score = calculateMoveScore(board, testBoard, pos, boardSize, color,
                            opponentAtariPoints, ownAtariPoints, opponentWeakGroupLiberties);
                    validMoves.add(new MoveCandidate(pos, score));
                } catch (IllegalStateException | IllegalArgumentException e) {
                    log.trace("Invalid move at ({}, {}): {}", row, col, e.getMessage());
                }
            }
        }

        return validMoves;
    }

    private Set<Position> findAtariPoints(Board board, int boardSize, StoneColor targetColor) {
        Set<Position> atariPoints = new HashSet<>();
        Set<Position> visitedGroups = new HashSet<>();

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Position pos = Position.of(row, col);
                if (board.getStoneAt(pos) == targetColor && !visitedGroups.contains(pos)) {
                    Group group = board.getGroup(pos);
                    visitedGroups.addAll(group.getStones());
                    
                    Set<Position> liberties = group.getLiberties(board);
                    if (liberties.size() == 1) {
                        atariPoints.addAll(liberties);
                    }
                }
            }
        }
        return atariPoints;
    }

    private Set<Position> findWeakGroupLiberties(Board board, int boardSize, StoneColor targetColor) {
        Set<Position> weakLiberties = new HashSet<>();
        Set<Position> visitedGroups = new HashSet<>();

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Position pos = Position.of(row, col);
                if (board.getStoneAt(pos) == targetColor && !visitedGroups.contains(pos)) {
                    Group group = board.getGroup(pos);
                    visitedGroups.addAll(group.getStones());
                    
                    Set<Position> liberties = group.getLiberties(board);
                    if (liberties.size() >= 2 && liberties.size() <= 3) {
                        weakLiberties.addAll(liberties);
                    }
                }
            }
        }
        return weakLiberties;
    }

    private double calculateMoveScore(Board oldBoard, Board newBoard, Position pos, 
                                      int boardSize, StoneColor color,
                                      Set<Position> opponentAtariPoints,
                                      Set<Position> ownAtariPoints,
                                      Set<Position> opponentWeakGroupLiberties) {
        double score = 0;

        // === TACTICAL PRIORITIES (highest scores) ===
        
        // Priority 1: CAPTURE - Capturing stones is almost always good (huge bonus)
        int capturedStones = countCapturedStones(oldBoard, newBoard, color.opposite());
        score += capturedStones * 100.0; // Increased from 50

        // Priority 2: PUT OPPONENT IN ATARI - Very aggressive, threatens capture
        int atarisCreated = countNewAtaris(oldBoard, newBoard, pos, boardSize, color);
        score += atarisCreated * 80.0;

        // Priority 3: SAVE OWN GROUP FROM ATARI - Defensive but critical
        if (ownAtariPoints.contains(pos)) {
            // Check if this move actually saves the group
            Group savedGroup = newBoard.getGroup(pos);
            if (savedGroup.getLiberties(newBoard).size() > 1) {
                score += 90.0; // High priority to save our stones
            }
        }

        // Priority 4: ATTACK WEAK OPPONENT GROUPS - Reduce their liberties
        if (opponentWeakGroupLiberties.contains(pos)) {
            score += 40.0; // Aggressive pressure on weak groups
        }

        // === STRATEGIC PRIORITIES ===

        // Priority 5: KILL MOVE - If we can capture on the killing liberty
        if (opponentAtariPoints.contains(pos) && capturedStones > 0) {
            score += 150.0; // Guaranteed capture is huge
        }

        // Priority 6: Cutting moves - separate opponent groups
        int cuttingBonus = calculateCuttingBonus(newBoard, pos, boardSize, color);
        score += cuttingBonus;

        // Priority 7: Connection moves - connect own groups
        int connectionBonus = calculateConnectionBonus(oldBoard, newBoard, pos, boardSize, color);
        score += connectionBonus;

        // Priority 8: Influence and territory
        double influenceScore = calculateInfluenceScore(newBoard, pos, boardSize, color);
        score += influenceScore;

        // Priority 9: Invasion of opponent's area
        double invasionScore = calculateInvasionScore(oldBoard, pos, boardSize, color);
        score += invasionScore;

        // Priority 10: Liberties of own group (survival)
        Group newGroup = newBoard.getGroup(pos);
        int liberties = newGroup.getLiberties(newBoard).size();
        score += liberties * 3.0;

        // Priority 11: Strategic star points (especially in opening)
        int totalStones = countTotalStones(oldBoard, boardSize);
        if (totalStones < boardSize * 2 && isStarPoint(pos, boardSize)) {
            score += 15.0; // Opening bonus for star points
        }

        // Priority 12: Edge and corner positions in opening
        if (totalStones < boardSize && isGoodOpeningMove(pos, boardSize)) {
            score += 12.0;
        }

        // PENALTY: Playing too close to strong opponent groups without capturing
        int adjacentOpponentStones = countAdjacentStones(newBoard, pos, color.opposite(), boardSize);
        if (adjacentOpponentStones >= 3 && capturedStones == 0 && atarisCreated == 0) {
            score -= 15.0; // Avoid dangerous contact without purpose
        }

        score += random.nextDouble() * 1.5;

        return score;
    }

    private int countNewAtaris(Board oldBoard, Board newBoard, Position pos, int boardSize, StoneColor color) {
        int atariCount = 0;
        Set<Position> checkedGroups = new HashSet<>();
        
        for (Position adjacent : pos.getAdjacent()) {
            if (!adjacent.isValid(boardSize)) continue;
            if (newBoard.getStoneAt(adjacent) == color.opposite() && !checkedGroups.contains(adjacent)) {
                Group opponentGroup = newBoard.getGroup(adjacent);
                checkedGroups.addAll(opponentGroup.getStones());
                
                Set<Position> oldLiberties = oldBoard.getGroup(adjacent).getLiberties(oldBoard);
                Set<Position> newLiberties = opponentGroup.getLiberties(newBoard);
                
                if (newLiberties.size() == 1 && oldLiberties.size() > 1) {
                    atariCount++;
                }
            }
        }
        return atariCount;
    }

    private int calculateCuttingBonus(Board board, Position pos, int boardSize, StoneColor color) {
        int bonus = 0;
        Set<Group> adjacentOpponentGroups = new HashSet<>();
        
        for (Position adjacent : pos.getAdjacent()) {
            if (adjacent.isValid(boardSize) && board.getStoneAt(adjacent) == color.opposite()) {
                adjacentOpponentGroups.add(board.getGroup(adjacent));
            }
        }
        
        if (adjacentOpponentGroups.size() >= 2) {
            bonus = 25 * adjacentOpponentGroups.size();
        }
        
        return bonus;
    }

    private int calculateConnectionBonus(Board oldBoard, Board newBoard, Position pos, int boardSize, StoneColor color) {
        Set<Group> adjacentOwnGroupsBefore = new HashSet<>();
        
        for (Position adjacent : pos.getAdjacent()) {
            if (adjacent.isValid(boardSize) && oldBoard.getStoneAt(adjacent) == color) {
                adjacentOwnGroupsBefore.add(oldBoard.getGroup(adjacent));
            }
        }
        
        if (adjacentOwnGroupsBefore.size() >= 2) {
            return 20 * adjacentOwnGroupsBefore.size();
        }
        
        return 0;
    }

    private double calculateInfluenceScore(Board board, Position pos, int boardSize, StoneColor color) {
        double influence = 0;
        int radius = 3;
        
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                if (dr == 0 && dc == 0) continue;
                
                Position nearby = Position.of(pos.row() + dr, pos.col() + dc);
                if (!nearby.isValid(boardSize)) continue;
                
                double distance = Math.sqrt(dr * dr + dc * dc);
                double weight = 1.0 / (distance + 1);
                
                StoneColor stone = board.getStoneAt(nearby);
                if (stone == color) {
                    influence += weight * 3;
                } else if (stone == color.opposite()) {
                    influence -= weight * 2;
                } else {
                    influence += weight * 0.5;
                }
            }
        }
        
        return influence;
    }

    private double calculateInvasionScore(Board board, Position pos, int boardSize, StoneColor color) {
        int opponentNearby = 0;
        int ownNearby = 0;
        int radius = 4;
        
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                Position nearby = Position.of(pos.row() + dr, pos.col() + dc);
                if (!nearby.isValid(boardSize)) continue;
                
                StoneColor stone = board.getStoneAt(nearby);
                if (stone == color.opposite()) opponentNearby++;
                else if (stone == color) ownNearby++;
            }
        }
        
        if (opponentNearby > ownNearby + 2 && opponentNearby >= 3) {
            return 20.0;
        }
        
        return 0;
    }

    private int countCapturedStones(Board oldBoard, Board newBoard, StoneColor opponentColor) {
        int oldCount = 0;
        int newCount = 0;
        int size = oldBoard.getSize();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Position p = Position.of(row, col);
                if (oldBoard.getStoneAt(p) == opponentColor) oldCount++;
                if (newBoard.getStoneAt(p) == opponentColor) newCount++;
            }
        }

        return oldCount - newCount;
    }

    private int countTotalStones(Board board, int boardSize) {
        int count = 0;
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (!board.getStoneAt(Position.of(row, col)).isEmpty()) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean isGoodOpeningMove(Position pos, int boardSize) {
        int row = pos.row();
        int col = pos.col();
        int thirdLine = 2;
        int fourthLine = 3;
        int maxThird = boardSize - 3;
        int maxFourth = boardSize - 4;
        
        boolean onGoodLine = (row == thirdLine || row == fourthLine || row == maxThird || row == maxFourth ||
                              col == thirdLine || col == fourthLine || col == maxThird || col == maxFourth);
        
        boolean inCornerArea = (row <= 4 || row >= boardSize - 5) && (col <= 4 || col >= boardSize - 5);
        
        return onGoodLine && inCornerArea;
    }

    private boolean isStarPoint(Position pos, int boardSize) {
        int[] starLines;
        if (boardSize == 19) {
            starLines = new int[]{3, 9, 15};
        } else if (boardSize == 13) {
            starLines = new int[]{3, 6, 9};
        } else if (boardSize == 9) {
            starLines = new int[]{2, 4, 6};
        } else {
            return false;
        }

        for (int r : starLines) {
            for (int c : starLines) {
                if (pos.row() == r && pos.col() == c) {
                    return true;
                }
            }
        }
        return false;
    }

    private int countAdjacentStones(Board board, Position pos, StoneColor color, int boardSize) {
        int count = 0;
        for (Position adjacent : pos.getAdjacent()) {
            if (adjacent.isValid(boardSize) && board.getStoneAt(adjacent) == color) {
                count++;
            }
        }
        return count;
    }

    private MoveCandidate selectFromTopMoves(List<MoveCandidate> sortedMoves) {
        if (sortedMoves.isEmpty()) {
            throw new IllegalStateException("No moves to select from");
        }

        double topScore = sortedMoves.getFirst().score;
        double threshold = topScore * 0.95;

        List<MoveCandidate> topMoves = new ArrayList<>();
        for (MoveCandidate move : sortedMoves) {
            if (move.score >= threshold) {
                topMoves.add(move);
            } else {
                break;
            }
        }

        return topMoves.get(random.nextInt(topMoves.size()));
    }

    private boolean shouldBlunder(int numValidMoves) {
        if (numValidMoves <= 5) {
            return false;
        }
        return random.nextDouble() < BLUNDER_PROBABILITY;
    }

    private record MoveCandidate(Position position, double score) {}
}
