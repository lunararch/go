export type ScoringSystem = 'CHINESE' | 'JAPANESE';

export interface GameSettings {
  boardSize: 9 | 13 | 19;
  komi: number;
  scoringSystem: ScoringSystem;
  timeControlMinutes: number;
  handicap: number;
}

export const DEFAULT_GAME_SETTINGS: GameSettings = {
  boardSize: 19,
  komi: 7.5,
  scoringSystem: 'CHINESE',
  timeControlMinutes: 10,
  handicap: 0,
};

export const KOMI_PRESETS = {
  CHINESE: [0, 5.5, 6.5, 7.5],
  JAPANESE: [0, 5.5, 6.5],
};

export const BOARD_SIZE_OPTIONS = [9, 13, 19] as const;

export const TIME_CONTROL_OPTIONS = [
  { label: '5 minutes', value: 5 },
  { label: '10 minutes', value: 10 },
  { label: '15 minutes', value: 15 },
  { label: '20 minutes', value: 20 },
  { label: '30 minutes', value: 30 },
  { label: '60 minutes', value: 60 },
];

export const HANDICAP_OPTIONS = [0, 2, 3, 4, 5, 6, 7, 8, 9];
