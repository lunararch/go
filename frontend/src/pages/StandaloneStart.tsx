import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
    Box,
    Button,
    Container,
    FormControl,
    InputLabel,
    MenuItem,
    Paper,
    Select,
    Stack,
    Typography,
} from "@mui/material";
import { ThemeSwitcher } from "../components/ThemeSwitcher";

const generateId = (): string => {
    return `${Date.now().toString(36)}-${Math.random().toString(36).substring(2, 11)}`;
};

export default function StandaloneStart() {
    const navigate = useNavigate();
    const [boardSize, setBoardSize] = useState<9 | 13 | 19>(9);

    const handleStartGame = () => {
        const gameId = generateId();
        const playerId = `local-player-${generateId().slice(0, 8)}`;
        
        sessionStorage.setItem('standalone_player_id', playerId);
        sessionStorage.setItem('standalone_board_size', boardSize.toString());
        
        navigate(`/game/${gameId}?standalone=true&myId=${playerId}`);
    };

    return (
        <Box
            sx={{
                minHeight: "100vh",
                bgcolor: "background.default",
                display: "flex",
                flexDirection: "column",
            }}
        >
            <Box
                sx={{
                    display: "flex",
                    justifyContent: "flex-end",
                    p: 2,
                }}
            >
                <ThemeSwitcher />
            </Box>

            <Container maxWidth="sm" sx={{ flex: 1, display: "flex", alignItems: "center" }}>
                <Paper
                    elevation={3}
                    sx={{
                        p: 4,
                        width: "100%",
                        textAlign: "center",
                    }}
                >
                    <Typography variant="h3" component="h1" gutterBottom>
                        ⚫ Go Game ⚪
                    </Typography>
                    
                    <Typography variant="body1" color="text.secondary" sx={{ mb: 4 }}>
                        Play Go against the AI without needing an account.
                        Just pick your board size and start playing!
                    </Typography>

                    <Stack spacing={3} sx={{ mb: 4 }}>
                        <FormControl fullWidth>
                            <InputLabel id="board-size-label">Board Size</InputLabel>
                            <Select
                                labelId="board-size-label"
                                value={boardSize}
                                label="Board Size"
                                onChange={(e) => setBoardSize(e.target.value as 9 | 13 | 19)}
                            >
                                <MenuItem value={9}>9×9 (Quick Game - ~15 min)</MenuItem>
                                <MenuItem value={13}>13×13 (Medium Game - ~30 min)</MenuItem>
                                <MenuItem value={19}>19×19 (Standard Game - ~1 hour)</MenuItem>
                            </Select>
                        </FormControl>
                    </Stack>

                    <Button
                        variant="contained"
                        size="large"
                        onClick={handleStartGame}
                        sx={{ px: 6, py: 1.5 }}
                    >
                        🎮 Start Game vs AI
                    </Button>

                    <Typography variant="caption" display="block" sx={{ mt: 3 }} color="text.secondary">
                        You will play as Black (first move). The AI will play as White.
                    </Typography>
                </Paper>
            </Container>
        </Box>
    );
}
