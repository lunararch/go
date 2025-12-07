import { useState } from 'react';
import type {
  GameSettings,
  ScoringSystem,
} from '../types/gameSettings';
import {
  DEFAULT_GAME_SETTINGS,
  BOARD_SIZE_OPTIONS,
  KOMI_PRESETS,
  TIME_CONTROL_OPTIONS,
  HANDICAP_OPTIONS,
} from '../types/gameSettings';
import './GameSettingsScreen.css';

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

  const handleBoardSizeChange = (size: 9 | 13 | 19) => {
    setSettings((prev) => ({ ...prev, boardSize: size }));
  };

  const handleScoringSystemChange = (system: ScoringSystem) => {
    setSettings((prev) => {
      const defaultKomi = system === 'CHINESE' ? 7.5 : 6.5;
      return {
        ...prev,
        scoringSystem: system,
        komi: customKomi ? prev.komi : defaultKomi,
      };
    });
  };

  const handleKomiChange = (komi: number) => {
    setSettings((prev) => ({ ...prev, komi }));
    setCustomKomi(false);
  };

  const handleCustomKomiChange = (value: string) => {
    const komi = parseFloat(value);
    if (!isNaN(komi) && komi >= 0 && komi <= 100) {
      setSettings((prev) => ({ ...prev, komi }));
      setCustomKomi(true);
    }
  };

  const handleTimeControlChange = (minutes: number) => {
    setSettings((prev) => ({ ...prev, timeControlMinutes: minutes }));
  };

  const handleHandicapChange = (handicap: number) => {
    setSettings((prev) => ({ ...prev, handicap }));
  };

  const handleStartGame = () => {
    onStartGame(settings);
  };

  if (!isHost) {
    return (
      <div className="game-settings-screen">
        <div className="settings-container waiting">
          <h2>⏳ Waiting for Host</h2>
          <p>The game host is configuring the settings...</p>
          <div className="waiting-animation">
            <div className="stone black"></div>
            <div className="stone white"></div>
          </div>
          {onCancel && (
            <button onClick={onCancel} className="cancel-button">
              Leave Lobby
            </button>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="game-settings-screen">
      <div className="settings-container">
        <h2>⚙️ Game Settings</h2>
        <p className="settings-subtitle">Configure the game before starting</p>

        {/* Board Size */}
        <div className="setting-group">
          <label className="setting-label">Board Size</label>
          <div className="button-group">
            {BOARD_SIZE_OPTIONS.map((size) => (
              <button
                key={size}
                className={`option-button ${settings.boardSize === size ? 'active' : ''}`}
                onClick={() => handleBoardSizeChange(size)}
              >
                {size}×{size}
              </button>
            ))}
          </div>
        </div>

        <div className="setting-group">
          <label className="setting-label">Scoring System</label>
          <div className="button-group">
            <button
              className={`option-button ${settings.scoringSystem === 'CHINESE' ? 'active' : ''}`}
              onClick={() => handleScoringSystemChange('CHINESE')}
            >
              🇨🇳 Chinese
            </button>
            <button
              className={`option-button ${settings.scoringSystem === 'JAPANESE' ? 'active' : ''}`}
              onClick={() => handleScoringSystemChange('JAPANESE')}
            >
              🇯🇵 Japanese
            </button>
          </div>
          <p className="setting-description">
            {settings.scoringSystem === 'CHINESE'
              ? 'Chinese: Score = Stones on board + Territory'
              : 'Japanese: Score = Captured stones + Territory'}
          </p>
        </div>

        <div className="setting-group">
          <label className="setting-label">Komi (White's compensation)</label>
          <div className="button-group">
            {KOMI_PRESETS[settings.scoringSystem].map((komi) => (
              <button
                key={komi}
                className={`option-button ${settings.komi === komi && !customKomi ? 'active' : ''}`}
                onClick={() => handleKomiChange(komi)}
              >
                {komi}
              </button>
            ))}
            <div className="custom-input-wrapper">
              <input
                type="number"
                step="0.5"
                min="0"
                max="100"
                value={customKomi ? settings.komi : ''}
                placeholder="Custom"
                onChange={(e) => handleCustomKomiChange(e.target.value)}
                className={`custom-input ${customKomi ? 'active' : ''}`}
              />
            </div>
          </div>
        </div>

        <div className="setting-group">
          <label className="setting-label">⏱️ Time Control (per player)</label>
          <div className="button-group time-control">
            {TIME_CONTROL_OPTIONS.map((option) => (
              <button
                key={option.value}
                className={`option-button ${settings.timeControlMinutes === option.value ? 'active' : ''}`}
                onClick={() => handleTimeControlChange(option.value)}
              >
                {option.label}
              </button>
            ))}
          </div>
        </div>

        {/* Handicap */}
        <div className="setting-group">
          <label className="setting-label">Handicap Stones</label>
          <div className="button-group handicap">
            {HANDICAP_OPTIONS.map((h) => (
              <button
                key={h}
                className={`option-button ${settings.handicap === h ? 'active' : ''}`}
                onClick={() => handleHandicapChange(h)}
              >
                {h === 0 ? 'None' : h}
              </button>
            ))}
          </div>
          {settings.handicap > 0 && (
            <p className="setting-description">
              Black starts with {settings.handicap} stones placed on the board
            </p>
          )}
        </div>

        <div className="settings-summary">
          <h3>📋 Game Summary</h3>
          <ul>
            <li><strong>Board:</strong> {settings.boardSize}×{settings.boardSize}</li>
            <li><strong>Scoring:</strong> {settings.scoringSystem}</li>
            <li><strong>Komi:</strong> {settings.komi} points</li>
            <li><strong>Time:</strong> {settings.timeControlMinutes} minutes per player</li>
            {settings.handicap > 0 && <li><strong>Handicap:</strong> {settings.handicap} stones</li>}
          </ul>
        </div>

        <div className="settings-actions">
          <button onClick={handleStartGame} className="start-button" disabled={isLoading}>
            {isLoading ? '⏳ Creating Game...' : '🎮 Start Game'}
          </button>
          {onCancel && (
            <button onClick={onCancel} className="cancel-button" disabled={isLoading}>
              Cancel
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
