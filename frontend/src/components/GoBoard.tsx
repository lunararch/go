import {Box, useTheme} from "@mui/material";

interface TerritoryPosition {
    row: number;
    col: number;
}

interface GoBoardProps {
    board: string[][];
    boardSize: number;
    onCellClick: (row: number, col: number) => void;
    disabled?: boolean;
    deadStones?: Array<{ row: number; col: number }>;
    blackTerritory?: TerritoryPosition[];
    whiteTerritory?: TerritoryPosition[];
    neutralTerritory?: TerritoryPosition[];
    showTerritory?: boolean;
    showCoordinates?: boolean;
}

export default function GoBoard({
                                    board,
                                    boardSize,
                                    onCellClick,
                                    disabled,
                                    deadStones = [],
                                    blackTerritory = [],
                                    whiteTerritory = [],
                                    neutralTerritory = [],
                                    showTerritory = false,
                                    showCoordinates = true
                                }: GoBoardProps) {
    const theme = useTheme();

    const getColumnLabel = (col: number): string => {
        const letters = 'ABCDEFGHJKLMNOPQRST';
        return letters[col] || '';
    };

    const getRowLabel = (row: number): string => {
        return String(boardSize - row);
    };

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

    const isDead = (row: number, col: number) =>
        deadStones.some(ds => ds.row === row && ds.col === col);

    const isBlackTerritory = (row: number, col: number) =>
        showTerritory && blackTerritory.some(t => t.row === row && t.col === col);

    const isWhiteTerritory = (row: number, col: number) =>
        showTerritory && whiteTerritory.some(t => t.row === row && t.col === col);

    const isNeutralTerritory = (row: number, col: number) =>
        showTerritory && neutralTerritory.some(t => t.row === row && t.col === col);

    const getTerritoryColor = (row: number, col: number): string | undefined => {
        if (isBlackTerritory(row, col)) return 'rgba(0, 0, 0, 0.2)';
        if (isWhiteTerritory(row, col)) return 'rgba(255, 255, 255, 0.5)';
        if (isNeutralTerritory(row, col)) return 'rgba(128, 128, 128, 0.3)';
        return undefined;
    };

    const handleClick = (row: number, col: number) => {
        console.log(`Click at (${row}, ${col}), board value: "${board[row]?.[col]}", disabled: ${disabled}`);
        if (!disabled) {
            console.log(`Placing stone at (${row}, ${col})`);
            onCellClick(row, col);
        } else {
            console.log(`Cannot place: disabled=${disabled}, cell=${board[row]?.[col]}`);
        }
    };

    const cellSize = Math.min(600 / boardSize, 40);
    const coordinateSize = showCoordinates ? 20 : 0;

    return (
        <Box
            sx={{
                display: 'flex',
                justifyContent: 'center',
                alignItems: 'center',
                width: '100%',
                maxWidth: '600px',
                margin: '0 auto',
            }}
        >
            <Box
                sx={{
                    display: 'grid',
                    gridTemplateColumns: showCoordinates 
                        ? `${coordinateSize}px repeat(${boardSize}, ${cellSize}px) ${coordinateSize}px`
                        : `repeat(${boardSize}, ${cellSize}px)`,
                    gridTemplateRows: showCoordinates
                        ? `${coordinateSize}px repeat(${boardSize}, ${cellSize}px) ${coordinateSize}px`
                        : `repeat(${boardSize}, ${cellSize}px)`,
                    bgcolor: theme.palette.mode === 'dark' ? '#D4A574' : '#DCB',
                    padding: 2,
                    borderRadius: 1,
                    boxShadow: 3,
                }}
            >
                {showCoordinates && <Box />}

                {showCoordinates && Array.from({length: boardSize}).map((_, col) => (
                    <Box
                        key={`top-col-${col}`}
                        sx={{
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            fontSize: '0.75rem',
                            fontWeight: 'bold',
                            color: theme.palette.mode === 'dark' ? '#3d2914' : '#3d2914',
                            userSelect: 'none',
                        }}
                    >
                        {getColumnLabel(col)}
                    </Box>
                ))}

                {showCoordinates && <Box />}

                {Array.from({length: boardSize}).map((_, row) => [
                    showCoordinates && (
                        <Box
                            key={`left-row-${row}`}
                            sx={{
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                fontSize: '0.75rem',
                                fontWeight: 'bold',
                                color: theme.palette.mode === 'dark' ? '#3d2914' : '#3d2914',
                                userSelect: 'none',
                            }}
                        >
                            {getRowLabel(row)}
                        </Box>
                    ),
                    ...Array.from({length: boardSize}).map((_, col) => {
                        const stone = board[row]?.[col] || "EMPTY";
                        const canPlace = stone === "EMPTY" && !disabled;

                        const isLeftEdge = col === 0;
                        const isRightEdge = col === boardSize - 1;
                        const isTopEdge = row === 0;
                        const isBottomEdge = row === boardSize - 1;
                        const territoryColor = getTerritoryColor(row, col);

                        return (
                            <Box
                                key={`${row}-${col}`}
                                onClick={() => handleClick(row, col)}
                                sx={{
                                    position: 'relative',
                                    cursor: canPlace ? 'pointer' : 'default',
                                    bgcolor: territoryColor,
                                    '&:hover': canPlace ? {
                                        '&::after': {
                                            content: '""',
                                            position: 'absolute',
                                            top: '50%',
                                            left: '50%',
                                            transform: 'translate(-50%, -50%)',
                                            width: '70%',
                                            height: '70%',
                                            borderRadius: '50%',
                                            bgcolor: 'rgba(0, 0, 0, 0.1)',
                                        }
                                    } : {},
                                }}
                            >
                                <Box
                                    sx={{
                                        position: 'absolute',
                                        top: isTopEdge ? '50%' : 0,
                                        bottom: isBottomEdge ? '50%' : 0,
                                        left: '50%',
                                        width: '1px',
                                        bgcolor: '#000',
                                        transform: 'translateX(-50%)',
                                    }}
                                />
                                <Box
                                    sx={{
                                        position: 'absolute',
                                        left: isLeftEdge ? '50%' : 0,
                                        right: isRightEdge ? '50%' : 0,
                                        top: '50%',
                                        height: '1px',
                                        bgcolor: '#000',
                                        transform: 'translateY(-50%)',
                                    }}
                                />

                                {isHoshi(row, col) && (
                                    <Box
                                        sx={{
                                            position: 'absolute',
                                            top: '50%',
                                            left: '50%',
                                            transform: 'translate(-50%, -50%)',
                                            width: '6px',
                                            height: '6px',
                                            borderRadius: '50%',
                                            bgcolor: '#000',
                                        }}
                                    />
                                )}

                                {stone === "EMPTY" && showTerritory && territoryColor && (
                                    <Box
                                        sx={{
                                            position: 'absolute',
                                            top: '50%',
                                            left: '50%',
                                            transform: 'translate(-50%, -50%)',
                                            width: '30%',
                                            height: '30%',
                                            borderRadius: '50%',
                                            bgcolor: isBlackTerritory(row, col) ? '#000' : '#fff',
                                            opacity: 0.6,
                                        }}
                                    />
                                )}

                                {stone !== "EMPTY" && (
                                    <Box
                                        sx={{
                                            position: 'absolute',
                                            top: '50%',
                                            left: '50%',
                                            transform: 'translate(-50%, -50%)',
                                            width: '85%',
                                            height: '85%',
                                            borderRadius: '50%',
                                            bgcolor: stone === 'BLACK' ? '#1a1a1a' : '#ffffff',
                                            border: '1px solid #000',
                                            boxShadow: isDead(row, col) ? 'none' : '0 2px 4px rgba(0,0,0,0.3)',
                                            opacity: isDead(row, col) ? 0.5 : 1,
                                            display: 'flex',
                                            alignItems: 'center',
                                            justifyContent: 'center',
                                        }}
                                    >
                                        {isDead(row, col) && (
                                            <Box
                                                sx={{
                                                    fontSize: '1.2rem',
                                                    fontWeight: 'bold',
                                                    color: stone === 'BLACK' ? '#fff' : '#000',
                                                }}
                                            >
                                                ✕
                                            </Box>
                                        )}
                                    </Box>
                                )}
                            </Box>
                        );
                    }),
                    showCoordinates && (
                        <Box
                            key={`right-row-${row}`}
                            sx={{
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                fontSize: '0.75rem',
                                fontWeight: 'bold',
                                color: theme.palette.mode === 'dark' ? '#3d2914' : '#3d2914',
                                userSelect: 'none',
                            }}
                        >
                            {getRowLabel(row)}
                        </Box>
                    ),
                ])}

                {showCoordinates && <Box />}

                {showCoordinates && Array.from({length: boardSize}).map((_, col) => (
                    <Box
                        key={`bottom-col-${col}`}
                        sx={{
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            fontSize: '0.75rem',
                            fontWeight: 'bold',
                            color: theme.palette.mode === 'dark' ? '#3d2914' : '#3d2914',
                            userSelect: 'none',
                        }}
                    >
                        {getColumnLabel(col)}
                    </Box>
                ))}

                {showCoordinates && <Box />}
            </Box>
        </Box>
    );
}

