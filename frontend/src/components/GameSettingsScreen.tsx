import * as React from 'react';
import {useState} from 'react';
import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    CircularProgress,
    Container,
    Divider,
    List,
    ListItem,
    ListItemText,
    Stack,
    TextField,
    ToggleButton,
    ToggleButtonGroup,
    Typography,
} from '@mui/material';
import type {GameSettings, ScoringSystem,} from '../types';
import {
    BOARD_SIZE_OPTIONS,
    DEFAULT_GAME_SETTINGS,
    HANDICAP_OPTIONS,
    KOMI_PRESETS,
    TIME_CONTROL_OPTIONS,
} from '../types';

interface GameSettingsScreenProps {
  isHost: boolean;
  isLoading?: boolean;
  onStartGame: (settings: GameSettings) => void;
  onCancel?: () => void;
}

export default function GameSettingsScreen({
  isHost,
  isLoading = false,
  onStartGame,
  onCancel,
}: GameSettingsScreenProps) {
  const [settings, setSettings] = useState<GameSettings>(DEFAULT_GAME_SETTINGS);
  const [customKomi, setCustomKomi] = useState(false);

    const handleBoardSizeChange = (_event: React.MouseEvent<HTMLElement>, size: 9 | 13 | 19 | null) => {
        if (size !== null) {
            setSettings((prev) => ({...prev, boardSize: size}));
        }
  };

    const handleScoringSystemChange = (_event: React.MouseEvent<HTMLElement>, system: ScoringSystem | null) => {
        if (system !== null) {
            setSettings((prev) => {
                const defaultKomi = system === 'CHINESE' ? 7.5 : 6.5;
                return {
                    ...prev,
                    scoringSystem: system,
                    komi: customKomi ? prev.komi : defaultKomi,
                };
            });
        }
  };

    const handleKomiChange = (_event: React.MouseEvent<HTMLElement>, komi: number | null) => {
        if (komi !== null) {
            setSettings((prev) => ({...prev, komi}));
            setCustomKomi(false);
        }
  };

  const handleCustomKomiChange = (value: string) => {
    const komi = parseFloat(value);
    if (!isNaN(komi) && komi >= 0 && komi <= 100) {
      setSettings((prev) => ({ ...prev, komi }));
      setCustomKomi(true);
    }
  };

    const handleTimeControlChange = (_event: React.MouseEvent<HTMLElement>, minutes: number | null) => {
        if (minutes !== null) {
            setSettings((prev) => ({...prev, timeControlMinutes: minutes}));
        }
  };

    const handleHandicapChange = (_event: React.MouseEvent<HTMLElement>, handicap: number | null) => {
        if (handicap !== null) {
            setSettings((prev) => ({...prev, handicap}));
        }
  };

  const handleStartGame = () => {
    onStartGame(settings);
  };

  if (!isHost) {
    return (
        <Container maxWidth="sm">
            <Box
                sx={{
                    display: 'flex',
                    flexDirection: 'column',
                    alignItems: 'center',
                    justifyContent: 'center',
                    minHeight: '100vh',
                    gap: 3,
                }}
            >
                <Card elevation={3} sx={{width: '100%'}}>
                    <CardContent sx={{textAlign: 'center', p: 4}}>
                        <Typography variant="h4" gutterBottom>
                            ⏳ Waiting for Host
                        </Typography>
                        <Typography variant="body1" color="text.secondary" paragraph>
                            The game host is configuring the settings...
                        </Typography>
                        <Box sx={{display: 'flex', justifyContent: 'center', gap: 2, my: 3}}>
                            <Box
                                sx={{
                                    width: 40,
                                    height: 40,
                                    borderRadius: '50%',
                                    bgcolor: '#1a1a1a',
                                    border: '2px solid #000',
                                    animation: 'bounce 1s ease-in-out infinite',
                                    '@keyframes bounce': {
                                        '0%, 100%': {transform: 'translateY(0)'},
                                        '50%': {transform: 'translateY(-10px)'},
                                    },
                                }}
                            />
                            <Box
                                sx={{
                                    width: 40,
                                    height: 40,
                                    borderRadius: '50%',
                                    bgcolor: '#ffffff',
                                    border: '2px solid #000',
                                    animation: 'bounce 1s ease-in-out infinite 0.5s',
                                    '@keyframes bounce': {
                                        '0%, 100%': {transform: 'translateY(0)'},
                                        '50%': {transform: 'translateY(-10px)'},
                                    },
                                }}
                            />
                        </Box>
                        {onCancel && (
                            <Button variant="outlined" onClick={onCancel} fullWidth>
                                Leave Lobby
                            </Button>
                        )}
                    </CardContent>
                </Card>
            </Box>
        </Container>
    );
  }

  return (
      <Container maxWidth="md">
          <Box sx={{py: 4}}>
              <Card elevation={3}>
                  <CardContent sx={{p: 4}}>
                      <Typography variant="h4" gutterBottom>
                          ⚙️ Game Settings
                      </Typography>
                      <Typography variant="body2" color="text.secondary" paragraph>
                          Configure the game before starting
                      </Typography>

                      <Stack spacing={4} sx={{mt: 3}}>
                          <Box>
                              <Typography variant="h6" gutterBottom>
                                  Board Size
                              </Typography>
                              <ToggleButtonGroup
                                  value={settings.boardSize}
                                  exclusive
                                  onChange={handleBoardSizeChange}
                                  fullWidth
                              >
                                  {BOARD_SIZE_OPTIONS.map((size) => (
                                      <ToggleButton key={size} value={size}>
                                          {size}×{size}
                                      </ToggleButton>
                                  ))}
                              </ToggleButtonGroup>
                          </Box>

                          <Box>
                              <Typography variant="h6" gutterBottom>
                                  Scoring System
                              </Typography>
                              <ToggleButtonGroup
                                  value={settings.scoringSystem}
                                  exclusive
                                  onChange={handleScoringSystemChange}
                                  fullWidth
                              >
                                  <ToggleButton value="CHINESE">🇨🇳 Chinese</ToggleButton>
                                  <ToggleButton value="JAPANESE">🇯🇵 Japanese</ToggleButton>
                              </ToggleButtonGroup>
                              <Alert severity="info" sx={{mt: 1}}>
                                  {settings.scoringSystem === 'CHINESE'
                                      ? 'Chinese: Score = Stones on board + Territory'
                                      : 'Japanese: Score = Captured stones + Territory'}
                              </Alert>
                          </Box>

                          <Box>
                              <Typography variant="h6" gutterBottom>
                                  Komi (White&apos;s compensation)
                              </Typography>
                              <Stack direction="row" spacing={1} sx={{mb: 1}}>
                                  <ToggleButtonGroup
                                      value={!customKomi ? settings.komi : null}
                                      exclusive
                                      onChange={handleKomiChange}
                                      sx={{flexGrow: 1}}
                                  >
                                      {KOMI_PRESETS[settings.scoringSystem].map((komi) => (
                                          <ToggleButton key={komi} value={komi}>
                                              {komi}
                                          </ToggleButton>
                                      ))}
                                  </ToggleButtonGroup>
                                  <TextField
                                      type="number"
                                      inputProps={{step: 0.5, min: 0, max: 100}}
                                      value={customKomi ? settings.komi : ''}
                                      placeholder="Custom"
                                      onChange={(e) => handleCustomKomiChange(e.target.value)}
                                      sx={{width: 100}}
                                      size="small"
                                  />
                              </Stack>
                          </Box>

                          <Box>
                              <Typography variant="h6" gutterBottom>
                                  ⏱️ Time Control (per player)
                              </Typography>
                              <ToggleButtonGroup
                                  value={settings.timeControlMinutes}
                                  exclusive
                                  onChange={handleTimeControlChange}
                                  fullWidth
                              >
                                  {TIME_CONTROL_OPTIONS.map((option) => (
                                      <ToggleButton key={option.value} value={option.value}>
                                          {option.label}
                                      </ToggleButton>
                                  ))}
                              </ToggleButtonGroup>
                          </Box>

                          <Box>
                              <Typography variant="h6" gutterBottom>
                                  Handicap Stones
                              </Typography>
                              <ToggleButtonGroup
                                  value={settings.handicap}
                                  exclusive
                                  onChange={handleHandicapChange}
                                  fullWidth
                              >
                                  {HANDICAP_OPTIONS.map((h) => (
                                      <ToggleButton key={h} value={h}>
                                          {h === 0 ? 'None' : h}
                                      </ToggleButton>
                                  ))}
                              </ToggleButtonGroup>
                              {settings.handicap > 0 && (
                                  <Alert severity="info" sx={{mt: 1}}>
                                      Black starts with {settings.handicap} stones placed on the board
                                  </Alert>
                              )}
                          </Box>

                          <Divider/>

                          <Box>
                              <Typography variant="h6" gutterBottom>
                                  📋 Game Summary
                              </Typography>
                              <List dense>
                                  <ListItem>
                                      <ListItemText
                                          primary="Board"
                                          secondary={`${settings.boardSize}×${settings.boardSize}`}
                                      />
                                  </ListItem>
                                  <ListItem>
                                      <ListItemText
                                          primary="Scoring"
                                          secondary={settings.scoringSystem}
                                      />
                                  </ListItem>
                                  <ListItem>
                                      <ListItemText
                                          primary="Komi"
                                          secondary={`${settings.komi} points`}
                                      />
                                  </ListItem>
                                  <ListItem>
                                      <ListItemText
                                          primary="Time"
                                          secondary={`${settings.timeControlMinutes} minutes per player`}
                                      />
                                  </ListItem>
                                  {settings.handicap > 0 && (
                                      <ListItem>
                                          <ListItemText
                                              primary="Handicap"
                                              secondary={`${settings.handicap} stones`}
                                          />
                                      </ListItem>
                                  )}
                              </List>
                          </Box>

                          <Stack direction="row" spacing={2}>
                              <Button
                                  variant="contained"
                                  size="large"
                                  onClick={handleStartGame}
                                  disabled={isLoading}
                                  fullWidth
                                  startIcon={isLoading ? <CircularProgress size={20}/> : null}
                              >
                                  {isLoading ? 'Creating Game...' : '🎮 Start Game'}
                              </Button>
                              {onCancel && (
                                  <Button
                                      variant="outlined"
                                      size="large"
                                      onClick={onCancel}
                                      disabled={isLoading}
                                      fullWidth
                                  >
                                      Cancel
                                  </Button>
                              )}
                          </Stack>
                      </Stack>
                  </CardContent>
              </Card>
          </Box>
      </Container>
  );
}
