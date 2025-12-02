import { useEffect, useRef, useState, useCallback } from 'react';


export interface OverlayMessage<T extends string = string, P = unknown> {
  readonly type: T;
  readonly payload: P;
  readonly timestamp: number;
  readonly source: string;
  readonly correlationId?: string;
}

export const OVERLAY_PROTOCOL = {
  MESSAGE_SOURCE: 'arc-overlay',
  TOGGLE_KEY: 'Tab',
  TOGGLE_MODIFIER: 'shift' as const,
} as const;

export interface ArcOverlaySDKConfig {
  gameId: string;
  gameName: string;
  version?: string;
  onOverlayVisibilityChange?: (visible: boolean) => void;
  onChatMessageReceived?: (senderId: string, senderName: string, message: string) => void;
  onPlatformCommand?: (command: 'pause' | 'resume' | 'exit' | 'screenshot') => void;
  onInitialized?: (userId: string, username: string) => void;
  onAchievementNotification?: (achievementId: string, name: string, description: string) => void;
}

export class ArcOverlaySDK {
  private config: ArcOverlaySDKConfig;
  private isConnected = false;
  private isEmbedded = false;
  private parentOrigin: string | null = null;
  private messageHandler: ((event: MessageEvent) => void) | null = null;

  constructor(config: ArcOverlaySDKConfig) {
    this.config = config;
    this.isEmbedded = this.checkIfEmbedded();
  }

  private checkIfEmbedded(): boolean {
    try {
      const urlParams = new URLSearchParams(window.location.search);
      if (urlParams.get('embedded') === 'true') {
        return true;
      }
      return window.self !== window.top;
    } catch {
      return true;
    }
  }

  connect(): void {
    if (!this.isEmbedded) {
      console.log('[ArcOverlaySDK] Not embedded in Arc platform, running standalone');
      return;
    }

    if (this.messageHandler) {
      this.disconnect();
    }

    this.messageHandler = (event: MessageEvent) => {
      this.handleMessage(event);
    };

    window.addEventListener('message', this.messageHandler);

    this.sendToParent('OVERLAY_READY', {
      gameId: this.config.gameId,
      gameName: this.config.gameName,
      version: this.config.version,
    });

    console.log('[ArcOverlaySDK] Connected and waiting for platform response');
  }

  disconnect(): void {
    if (this.messageHandler) {
      window.removeEventListener('message', this.messageHandler);
      this.messageHandler = null;
    }
    this.isConnected = false;
    this.parentOrigin = null;
  }

  isReady(): boolean {
    return this.isConnected;
  }

  isInPlatform(): boolean {
    return this.isEmbedded;
  }

  openOverlay(reason?: string): void {
    this.sendToParent('OVERLAY_OPEN', { reason });
  }

  closeOverlay(reason?: string): void {
    this.sendToParent('OVERLAY_CLOSE', { reason });
  }

  unlockAchievement(
    achievementId: string,
    achievementName: string,
    description?: string,
    points?: number
  ): void {
    this.sendToParent('ACHIEVEMENT_UNLOCKED', {
      achievementId,
      achievementName,
      description,
      points,
    });
  }

  updateGameState(
    state: 'playing' | 'paused' | 'waiting' | 'ended',
    options?: {
      currentPlayer?: string;
      turnNumber?: number;
      metadata?: Record<string, unknown>;
    }
  ): void {
    this.sendToParent('GAME_STATE_CHANGED', {
      state,
      currentPlayer: options?.currentPlayer,
      turnNumber: options?.turnNumber,
      metadata: options?.metadata,
    });
  }

  sendChatMessage(message: string, recipientId?: string): void {
    this.sendToParent('CHAT_MESSAGE_SEND', {
      message,
      recipientId,
    });
  }

  updatePlayerStatus(
    playerId: string,
    status: 'active' | 'idle' | 'disconnected'
  ): void {
    this.sendToParent('PLAYER_STATUS_UPDATE', {
      playerId,
      status,
    });
  }

  endGame(
    options: {
      winnerId?: string;
      loserId?: string;
      isDraw?: boolean;
      finalScores?: Record<string, number>;
    } = {}
  ): void {
    this.sendToParent('GAME_ENDED', {
      winnerId: options.winnerId,
      loserId: options.loserId,
      isDraw: options.isDraw ?? false,
      finalScores: options.finalScores,
    });
  }

  exitGame(reason?: string): void {
    this.sendToParent('EXIT_GAME', { reason });
  }

  private sendToParent(type: string, payload: unknown): void {
    if (!this.isEmbedded) {
      console.log(`[ArcOverlaySDK] Would send ${type}:`, payload);
      return;
    }

    const message: OverlayMessage = {
      type,
      payload,
      timestamp: Date.now(),
      source: OVERLAY_PROTOCOL.MESSAGE_SOURCE,
    };

    try {
      window.parent.postMessage(message, '*');
    } catch (error) {
      console.error('[ArcOverlaySDK] Failed to send message:', error);
    }
  }

  private handleMessage(event: MessageEvent): void {
    const data = event.data;

    if (typeof data !== 'object' || data === null) return;
    if (data.source !== OVERLAY_PROTOCOL.MESSAGE_SOURCE) return;

    console.log('[ArcOverlaySDK] Received message:', data.type);

    if (!this.parentOrigin) {
      this.parentOrigin = event.origin;
    }

    switch (data.type) {
      case 'OVERLAY_INITIALIZED':
        this.handleInitialized(data.payload);
        break;
      case 'OVERLAY_VISIBILITY_CHANGED':
        this.config.onOverlayVisibilityChange?.(data.payload.isVisible);
        break;
      case 'CHAT_MESSAGE_RECEIVED':
        this.config.onChatMessageReceived?.(
          data.payload.senderId,
          data.payload.senderName,
          data.payload.message
        );
        break;
      case 'PLATFORM_COMMAND':
        this.config.onPlatformCommand?.(data.payload.command);
        break;
      case 'ACHIEVEMENT_NOTIFICATION':
        this.config.onAchievementNotification?.(
          data.payload.achievementId,
          data.payload.achievementName,
          data.payload.description
        );
        break;
    }
  }

  private handleInitialized(payload: {
    success: boolean;
    userId: string;
    username: string;
  }): void {
    if (payload.success) {
      this.isConnected = true;
      console.log(`[ArcOverlaySDK] Initialized for user: ${payload.username}`);
      this.config.onInitialized?.(payload.userId, payload.username);
    }
  }
}

export function detectEmbedded(): boolean {
  try {
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('embedded') === 'true') {
      return true;
    }
    return window.self !== window.top;
  } catch {
    return true;
  }
}

export interface UseArcOverlayConfig {
  gameId: string;
  gameName: string;
  version?: string;
  onPlatformCommand?: (command: 'pause' | 'resume' | 'exit' | 'screenshot') => void;
}

export interface UseArcOverlayResult {
  isConnected: boolean;
  isEmbedded: boolean;
  isOverlayVisible: boolean;
  userInfo: { userId: string; username: string } | null;
  openOverlay: (reason?: string) => void;
  closeOverlay: (reason?: string) => void;
  unlockAchievement: (
    achievementId: string,
    achievementName: string,
    description?: string,
    points?: number
  ) => void;
  updateGameState: (
    state: 'playing' | 'paused' | 'waiting' | 'ended',
    options?: {
      currentPlayer?: string;
      turnNumber?: number;
      metadata?: Record<string, unknown>;
    }
  ) => void;
  sendChatMessage: (message: string, recipientId?: string) => void;
  endGame: (options?: {
    winnerId?: string;
    loserId?: string;
    isDraw?: boolean;
    finalScores?: Record<string, number>;
  }) => void;
  exitGame: (reason?: string) => void;
}

export function useArcOverlay(config: UseArcOverlayConfig): UseArcOverlayResult {
  const sdkRef = useRef<ArcOverlaySDK | null>(null);
  const [isConnected, setIsConnected] = useState(false);
  const [isOverlayVisible, setIsOverlayVisible] = useState(false);
  const [userInfo, setUserInfo] = useState<{ userId: string; username: string } | null>(null);
  const [isEmbedded, setIsEmbedded] = useState<boolean>(() => detectEmbedded());

  useEffect(() => {
    const sdk = new ArcOverlaySDK({
      ...config,
      onOverlayVisibilityChange: setIsOverlayVisible,
      onInitialized: (userId, username) => {
        setIsConnected(true);
        setUserInfo({ userId, username });
      },
    });

    sdkRef.current = sdk;
    const embeddedNow = sdk.isInPlatform();
    if (embeddedNow !== isEmbedded) {
      Promise.resolve().then(() => setIsEmbedded(embeddedNow));
    }
    sdk.connect();

    return () => {
      sdk.disconnect();
      sdkRef.current = null;
    };
  }, [config.gameId, config.gameName, config.version]);

  const openOverlay = useCallback((reason?: string) => {
    sdkRef.current?.openOverlay(reason);
  }, []);

  const closeOverlay = useCallback((reason?: string) => {
    sdkRef.current?.closeOverlay(reason);
  }, []);

  const unlockAchievement = useCallback(
    (achievementId: string, achievementName: string, description?: string, points?: number) => {
      sdkRef.current?.unlockAchievement(achievementId, achievementName, description, points);
    },
    []
  );

  const updateGameState = useCallback(
    (
      state: 'playing' | 'paused' | 'waiting' | 'ended',
      options?: {
        currentPlayer?: string;
        turnNumber?: number;
        metadata?: Record<string, unknown>;
      }
    ) => {
      sdkRef.current?.updateGameState(state, options);
    },
    []
  );

  const sendChatMessage = useCallback((message: string, recipientId?: string) => {
    sdkRef.current?.sendChatMessage(message, recipientId);
  }, []);

  const endGame = useCallback(
    (options?: {
      winnerId?: string;
      loserId?: string;
      isDraw?: boolean;
      finalScores?: Record<string, number>;
    }) => {
      sdkRef.current?.endGame(options);
    },
    []
  );

  const exitGame = useCallback((reason?: string) => {
    sdkRef.current?.exitGame(reason);
  }, []);

  return {
    isConnected,
    isEmbedded,
    isOverlayVisible,
    userInfo,
    openOverlay,
    closeOverlay,
    unlockAchievement,
    updateGameState,
    sendChatMessage,
    endGame,
    exitGame,
  };
}

let globalSdkInstance: ArcOverlaySDK | null = null;

export function initArcOverlay(config: ArcOverlaySDKConfig): ArcOverlaySDK {
  if (globalSdkInstance) {
    globalSdkInstance.disconnect();
  }
  globalSdkInstance = new ArcOverlaySDK(config);
  globalSdkInstance.connect();
  return globalSdkInstance;
}

export function getArcOverlay(): ArcOverlaySDK | null {
  return globalSdkInstance;
}
