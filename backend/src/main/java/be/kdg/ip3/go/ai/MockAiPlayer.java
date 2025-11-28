package be.kdg.ip3.go.ai;

import be.kdg.ip3.go.api.dto.AiMoveResponseDto;
import be.kdg.ip3.go.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * AI player for Go using strategic move selection.
 * Priority order:
 * 1. Capture opponent stones when possible
 * 2. Extend own groups to increase liberties
 * 3. Play toward the center/strategic points
 * 4. Avoid suicide moves
 * 5. Slight randomization to make the AI less predictable
 */
@Component
public class MockAiPlayer {

    private static final Logger log = LoggerFactory.getLogger(MockAiPlayer.class);
    private static final Random random = new Random();
    private static final double BLUNDER_PROBABILITY = 0.10;

    public AiMoveResponseDto generateMove(GoGame game, StoneColor aiColor) {
        Board board = game.getBoard();
        int boardSize = game.getBoardSize();

        log.info("AI {} generating move for board size {}", aiColor, boardSize);

        List<MoveCandidate> allValidMoves = findAllValidMoves(board, boardSize, aiColor);

        if (allValidMoves.isEmpty()) {
            log.info("AI player {} has no valid moves available, will pass", aiColor);
            return AiMoveResponseDto.pass();
        }

        log.debug("Found {} valid moves for AI", allValidMoves.size());

        allValidMoves.sort((a, b) -> Double.compare(b.score, a.score));

        MoveCandidate chosen;

        if (shouldBlunder(allValidMoves.size())) {
            int randomIndex = random.nextInt(Math.min(10, allValidMoves.size()));
            chosen = allValidMoves.get(randomIndex);
            log.info("🎲 AI blundered! Chose move {} instead of best move", randomIndex);
        } else {
            chosen = selectFromTopMoves(allValidMoves);
        }

        log.info("AI chose position ({}, {}) with score={}", 
                chosen.position.row(), chosen.position.col(), chosen.score);

        return AiMoveResponseDto.move(chosen.position.row(), chosen.position.col());
    }

    private List<MoveCandidate> findAllValidMoves(Board board, int boardSize, StoneColor color) {
        List<MoveCandidate> validMoves = new ArrayList<>();

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Position pos = Position.of(row, col);
                
                if (!board.getStoneAt(pos).isEmpty()) {
                    continue;
                }

                try {
                    Board testBoard = board.withMove(pos, color);
                    double score = calculateMoveScore(board, testBoard, pos, boardSize, color);
                    validMoves.add(new MoveCandidate(pos, score));
                } catch (IllegalStateException | IllegalArgumentException e) {
                }
            }
        }

        return validMoves;
    }

    private double calculateMoveScore(Board oldBoard, Board newBoard, Position pos, 
                                      int boardSize, StoneColor color) {
        double score = 0;

        // Priority 1: Prefer captures (huge bonus)
        int capturedStones = countCapturedStones(oldBoard, newBoard, color.opposite());
        score += capturedStones * 50.0;

        // Priority 2: Prefer moves that increase liberties of own groups
        Group newGroup = newBoard.getGroup(pos);
        int liberties = newGroup.getLiberties(newBoard).size();
        score += liberties * 5.0;

        // Priority 3: Prefer moves toward the center and strategic points
        double centerScore = calculateCenterScore(pos, boardSize);
        score += centerScore;

        // Priority 4: Bonus for star points (strategic intersections)
        if (isStarPoint(pos, boardSize)) {
            score += 8.0;
        }

        // Priority 5: Prefer connecting to own stones
        int adjacentOwnStones = countAdjacentStones(newBoard, pos, color, boardSize);
        score += adjacentOwnStones * 3.0;

        // Priority 6: Penalize moves near opponent's strong groups
        int adjacentOpponentStones = countAdjacentStones(newBoard, pos, color.opposite(), boardSize);
        if (adjacentOpponentStones >= 3 && capturedStones == 0) {
            score -= 5.0;
        }

        // Add small random factor for variety
        score += random.nextDouble() * 2.0;

        return score;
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

    private double calculateCenterScore(Position pos, int boardSize) {
        double center = (boardSize - 1) / 2.0;
        double distanceFromCenter = Math.sqrt(
            Math.pow(pos.row() - center, 2) + Math.pow(pos.col() - center, 2)
        );
        double maxDistance = Math.sqrt(2 * Math.pow(center, 2));
        return (maxDistance - distanceFromCenter) / maxDistance * 10.0;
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

        double topScore = sortedMoves.get(0).score;
        double threshold = topScore * 0.90;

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
        if (numValidMoves <= 3) {
            return false;
        }
        return random.nextDouble() < BLUNDER_PROBABILITY;
    }

    private record MoveCandidate(Position position, double score) {}
}
