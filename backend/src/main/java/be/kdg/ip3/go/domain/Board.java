package be.kdg.ip3.go.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.io.Serializable;
import java.util.*;

@ValueObject
public class Board implements Serializable {
    private final int size;
    private final StoneColor[][] grid;
    private final String boardHash;

    public static final int STANDARD_SIZE = 19;
    public static final int MEDIUM_SIZE = 13;
    public static final int SMALL_SIZE = 9;

    public Board(int size) {
        if (size != SMALL_SIZE && size != MEDIUM_SIZE && size != STANDARD_SIZE) {
            throw new IllegalArgumentException("Board size must be 9, 13, or 19");
        }
        this.size = size;
        this.grid = new StoneColor[size][size];
        for (int i = 0; i < size; i++) {
            Arrays.fill(grid[i], StoneColor.EMPTY);
        }
        this.boardHash = calculateHash();
    }

    private Board(int size, StoneColor[][] grid) {
        this.size = size;
        this.grid = grid;
        this.boardHash = calculateHash();
    }

    public Board withMove(Position position, StoneColor color) {
        if (!position.isValid(size)) {
            throw new IllegalArgumentException("Position out of bounds");
        }
        if (color.isEmpty()) {
            throw new IllegalArgumentException("Cannot place empty stone");
        }
        if (!getStoneAt(position).isEmpty()) {
            throw new IllegalStateException("Position already occupied");
        }

        StoneColor[][] newGrid = copyGrid();
        newGrid[position.row()][position.col()] = color;

        Board boardAfterCaptures = new Board(size, newGrid).removeCaptures(color.opposite());

        if (boardAfterCaptures.getGroup(position).getLiberties(boardAfterCaptures).isEmpty()) {
            if (Arrays.deepEquals(newGrid, boardAfterCaptures.grid)) {
                throw new IllegalStateException("Suicide move - stone would have no liberties");
            }
        }

        return boardAfterCaptures;
    }

    private Board removeCaptures(StoneColor color) {
        StoneColor[][] newGrid = copyGrid();
        boolean[][] visited = new boolean[size][size];

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (!visited[row][col] && newGrid[row][col] == color) {
                    Position pos = Position.of(row, col);
                    Group group = getGroup(pos);
                    
                    if (group.getLiberties(this).isEmpty()) {
                        for (Position groupPos : group.getStones()) {
                            newGrid[groupPos.row()][groupPos.col()] = StoneColor.EMPTY;
                        }
                    }

                    for (Position groupPos : group.getStones()) {
                        visited[groupPos.row()][groupPos.col()] = true;
                    }
                }
            }
        }

        return new Board(size, newGrid);
    }

    public Group getGroup(Position position) {
        StoneColor color = getStoneAt(position);
        if (color.isEmpty()) {
            return new Group(Set.of());
        }

        Set<Position> groupStones = new HashSet<>();
        Queue<Position> toProcess = new LinkedList<>();
        toProcess.add(position);
        groupStones.add(position);

        while (!toProcess.isEmpty()) {
            Position current = toProcess.poll();

            for (Position adjacent : current.getAdjacent()) {
                if (adjacent.isValid(size) 
                    && !groupStones.contains(adjacent)
                    && getStoneAt(adjacent) == color) {
                    groupStones.add(adjacent);
                    toProcess.add(adjacent);
                }
            }
        }

        return new Group(groupStones);
    }

    public StoneColor getStoneAt(Position position) {
        if (!position.isValid(size)) {
            throw new IllegalArgumentException("Position out of bounds");
        }
        return grid[position.row()][position.col()];
    }

    private String calculateHash() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                sb.append(grid[row][col].ordinal());
            }
        }
        return sb.toString();
    }

    private StoneColor[][] copyGrid() {
        StoneColor[][] newGrid = new StoneColor[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(grid[i], 0, newGrid[i], 0, size);
        }
        return newGrid;
    }

    public String[][] toStringArray() {
        String[][] result = new String[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                result[row][col] = grid[row][col].name();
            }
        }
        return result;
    }

    public boolean isFull() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public int getSize() {
        return size;
    }

    public String getBoardHash() {
        return boardHash;
    }

    public StoneColor[][] getGrid() {
        return copyGrid();
    }

    public static Board fromStringArray(String[][] boardData) {
        int size = boardData.length;
        StoneColor[][] grid = new StoneColor[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                grid[row][col] = StoneColor.valueOf(boardData[row][col]);
            }
        }
        return new Board(size, grid);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Board board = (Board) o;
        return size == board.size && Arrays.deepEquals(grid, board.grid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(size, Arrays.deepHashCode(grid));
    }
}
