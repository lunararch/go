import {Box, LinearProgress, Typography} from "@mui/material";

interface PlayerTimerProps {
  color: 'BLACK' | 'WHITE';
  timeFormatted: string;
  isActive: boolean;
  timeMs: number;
}

export default function PlayerTimer({
  color,
  timeFormatted,
  isActive,
  timeMs,
}: PlayerTimerProps) {
    const initialTimeMs = 10 * 60 * 1000;
    const timePercent = Math.max(0, Math.min(100, (timeMs / initialTimeMs) * 100));
  const isLowTime = timeMs < 60000;
  const isCriticalTime = timeMs < 30000;
  const isExpired = timeMs <= 0;

  return (
      <Box
          sx={{
              p: 2,
              borderRadius: 1,
              bgcolor: isActive ? 'action.selected' : 'background.paper',
              border: 2,
              borderColor: isActive ? 'primary.main' : 'divider',
              transition: 'all 0.3s ease',
          }}
    >
          <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 1}}>
              <Box
                  sx={{
                      width: 20,
                      height: 20,
                      borderRadius: '50%',
                      bgcolor: color === 'BLACK' ? '#1a1a1a' : '#ffffff',
                      border: '1px solid #000',
                  }}
              />
              <Typography variant="body2" fontWeight="medium">
                  {color}
              </Typography>
              {isActive && !isExpired && (
                  <Box
                      sx={{
                          width: 8,
                          height: 8,
                          borderRadius: '50%',
                          bgcolor: 'success.main',
                          ml: 'auto',
                          animation: 'pulse 1.5s ease-in-out infinite',
                          '@keyframes pulse': {
                              '0%, 100%': {opacity: 1},
                              '50%': {opacity: 0.3},
                          },
                      }}
                  />
              )}
          </Box>
          <Typography
              variant="h6"
              sx={{
                  fontFamily: 'monospace',
                  color: isExpired ? 'error.main' : isCriticalTime ? 'warning.main' : isLowTime ? 'warning.dark' : 'text.primary',
                  fontWeight: isActive ? 'bold' : 'normal',
              }}
          >
              {isExpired ? 'TIME!' : timeFormatted}
          </Typography>
          <LinearProgress
              variant="determinate"
              value={timePercent}
              color={isExpired || isCriticalTime ? 'error' : isLowTime ? 'warning' : 'primary'}
              sx={{mt: 1, height: 6, borderRadius: 3}}
          />
      </Box>
  );
}
