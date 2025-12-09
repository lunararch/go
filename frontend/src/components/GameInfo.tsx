import {Box, Card, CardContent, Chip, Divider, Stack, Typography} from "@mui/material";
import PlayerTimer from "./PlayerTimer";

interface GameInfoProps {
  blackCaptures: number;
  whiteCaptures: number;
  currentPlayer: string;
  status: string;
  consecutivePasses: number;
  komi: number;
  boardSize: number;
  myColor: string | null;
  scoringSystem?: string;
  blackTimeMs?: number;
  whiteTimeMs?: number;
  blackTimeFormatted?: string;
  whiteTimeFormatted?: string;
  isBlackTimerActive?: boolean;
  isWhiteTimerActive?: boolean;
}

export default function GameInfo({
  blackCaptures,
  whiteCaptures,
  currentPlayer,
  status,
  consecutivePasses,
  komi,
  boardSize,
  myColor,
  scoringSystem,
  blackTimeMs,
  whiteTimeMs,
  blackTimeFormatted,
  whiteTimeFormatted,
  isBlackTimerActive,
  isWhiteTimerActive,
}: GameInfoProps) {
  const isGameOver = status !== "IN_PROGRESS" && status !== "SCORING";
  const isInScoringPhase = status === "SCORING";
  const isMyTurn = currentPlayer === myColor && !isGameOver && !isInScoringPhase;
  const showTimers = blackTimeFormatted !== undefined && whiteTimeFormatted !== undefined;

  const formatStatus = (s: string) => {
    if (s === "IN_PROGRESS") return `${currentPlayer}'s Turn`;
    if (s === "SCORING") return "Scoring Phase";
    return s.replace(/_/g, " ");
  };

    const getStatusColor = () => {
        if (isGameOver) return "default";
        if (isInScoringPhase) return "warning";
        return "primary";
    };

  return (
      <Stack spacing={2}>
          <Card elevation={2}>
              <CardContent>
                  <Typography variant="h5" gutterBottom>
                      Go ({boardSize}×{boardSize})
                  </Typography>

                  <Chip
                      label={formatStatus(status)}
                      color={getStatusColor()}
                      sx={{width: '100%', mt: 1, mb: 1}}
                  />

                  {isMyTurn && (
                      <Chip
                          label="⚡ Your Turn!"
                          color="success"
                          sx={{width: '100%', mt: 1}}
                      />
                  )}
                  {isInScoringPhase && (
                      <Chip
                          label="📊 Mark dead stones"
                          color="info"
                          sx={{width: '100%', mt: 1}}
                      />
                  )}
              </CardContent>
          </Card>

      {showTimers && (
          <Card elevation={2}>
              <CardContent>
                  <Typography variant="h6" gutterBottom>
                      ⏱️ Time
                  </Typography>
                  <Stack spacing={2}>
                      <PlayerTimer
                          color="BLACK"
                          timeFormatted={blackTimeFormatted}
                          isActive={isBlackTimerActive ?? false}
                          timeMs={blackTimeMs ?? 0}
                      />
                      <PlayerTimer
                          color="WHITE"
                          timeFormatted={whiteTimeFormatted}
                          isActive={isWhiteTimerActive ?? false}
                          timeMs={whiteTimeMs ?? 0}
                      />
                  </Stack>
              </CardContent>
          </Card>
      )}

          <Card elevation={2}>
              <CardContent>
                  <Typography variant="h6" gutterBottom>
                      Captures
                  </Typography>
                  <Stack spacing={2}>
                      <Box sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}>
                          <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                              <Box
                                  sx={{
                                      width: 24,
                                      height: 24,
                                      borderRadius: '50%',
                                      bgcolor: '#1a1a1a',
                                      border: '1px solid #000',
                                  }}
                              />
                              <Typography>Black</Typography>
                          </Box>
                          <Chip label={blackCaptures} size="small"/>
                      </Box>
                      <Box sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}>
                          <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                              <Box
                                  sx={{
                                      width: 24,
                                      height: 24,
                                      borderRadius: '50%',
                                      bgcolor: '#ffffff',
                                      border: '1px solid #000',
                                  }}
                              />
                              <Typography>White</Typography>
                          </Box>
                          <Chip label={whiteCaptures} size="small"/>
                      </Box>
                  </Stack>
              </CardContent>
          </Card>

          <Card elevation={2}>
              <CardContent>
                  <Typography variant="h6" gutterBottom>
                      Game Details
                  </Typography>
                  <Stack spacing={1.5}>
                      <Box sx={{display: 'flex', justifyContent: 'space-between'}}>
                          <Typography color="text.secondary">Komi</Typography>
                          <Typography fontWeight="medium">{komi}</Typography>
                      </Box>
                      <Box sx={{display: 'flex', justifyContent: 'space-between'}}>
                          <Typography color="text.secondary">Passes</Typography>
                          <Typography fontWeight="medium">{consecutivePasses} / 2</Typography>
                      </Box>
                      {scoringSystem && (
                          <Box sx={{display: 'flex', justifyContent: 'space-between'}}>
                              <Typography color="text.secondary">Scoring</Typography>
                              <Typography fontWeight="medium">
                                  {scoringSystem === 'CHINESE' ? '🇨🇳 Chinese' : '🇯🇵 Japanese'}
                              </Typography>
                          </Box>
                      )}
                  </Stack>
                  {myColor && (
                      <>
                          <Divider sx={{my: 2}}/>
                          <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                              <Box
                                  sx={{
                                      width: 24,
                                      height: 24,
                                      borderRadius: '50%',
                                      bgcolor: myColor === 'BLACK' ? '#1a1a1a' : '#ffffff',
                                      border: '1px solid #000',
                                  }}
                              />
                              <Typography>You play as {myColor}</Typography>
                          </Box>
                      </>
                  )}
              </CardContent>
          </Card>
      </Stack>
  );
}
