import "./GoBoard.css";

interface GoBoardProps {
  board: string[][];
  boardSize: number;
  onCellClick: (row: number, col: number) => void;
  disabled?: boolean;
}

export default function GoBoard({ board, boardSize, onCellClick, disabled }: GoBoardProps) {
  const getHoshiPoints = (size: number): [number, number][] => {
    if (size === 19) {
      return [
        [3, 3], [3, 9], [3, 15],
        [9, 3], [9, 9], [9, 15],
        [15, 3], [15, 9], [15, 15]
      ];
    } else if (size === 13) {
      return [
        [3, 3], [3, 9],
        [6, 6],
        [9, 3], [9, 9]
      ];
    } else if (size === 9) {
      return [
        [2, 2], [2, 6],
        [4, 4],
        [6, 2], [6, 6]
      ];
    }
    return [];
  };

  const hoshiPoints = getHoshiPoints(boardSize);
  const isHoshi = (row: number, col: number) =>
    hoshiPoints.some(([r, c]) => r === row && c === col);

  const handleClick = (row: number, col: number) => {
    console.log(`Click at (${row}, ${col}), board value: "${board[row]?.[col]}", disabled: ${disabled}`);
    if (!disabled && board[row]?.[col] === "EMPTY") {
      console.log(`Placing stone at (${row}, ${col})`);
      onCellClick(row, col);
    } else {
      console.log(`Cannot place: disabled=${disabled}, cell=${board[row]?.[col]}`);
    }
  };

  return (
    <div className="go-board-container">
      <div
        className="go-board"
        style={{
          gridTemplateColumns: `repeat(${boardSize}, 1fr)`,
          gridTemplateRows: `repeat(${boardSize}, 1fr)`,
        }}
      >
        {Array.from({ length: boardSize }).map((_, row) =>
          Array.from({ length: boardSize }).map((_, col) => {
            const stone = board[row]?.[col] || "EMPTY";
            const canPlace = stone === "EMPTY" && !disabled;
            
            const isLeftEdge = col === 0;
            const isRightEdge = col === boardSize - 1;
            const isTopEdge = row === 0;
            const isBottomEdge = row === boardSize - 1;

            return (
              <div
                key={`${row}-${col}`}
                className={`go-cell ${canPlace ? "clickable" : ""}`}
                onClick={() => handleClick(row, col)}
              >
                <div className="grid-lines">
                  <div className={`line-vertical ${isTopEdge ? "top-edge" : ""} ${isBottomEdge ? "bottom-edge" : ""}`} />
                  <div className={`line-horizontal ${isLeftEdge ? "left-edge" : ""} ${isRightEdge ? "right-edge" : ""}`} />
                </div>

                {isHoshi(row, col) && <div className="hoshi-point" />}

                {stone !== "EMPTY" && (
                  <div className={`stone ${stone.toLowerCase()}`}>
                    <div className="stone-inner" />
                  </div>
                )}

                {canPlace && <div className="hover-indicator" />}
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}
