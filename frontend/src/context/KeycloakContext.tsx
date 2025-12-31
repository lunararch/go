import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import Keycloak, { type KeycloakInitOptions } from 'keycloak-js';

interface KeycloakContextType {
  keycloak: Keycloak | null;
  authenticated: boolean;
  token: string | null;
  loading: boolean;
  isAdmin: boolean;
  isStandaloneMode: boolean;
  login: () => void;
  logout: () => void;
}

const KeycloakContext = createContext<KeycloakContextType | undefined>(undefined);

const decodeTokenRoles = (token: string | null): string[] => {
  if (!token) return [];
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    const realmRoles = payload.realm_access?.roles || [];
    const resourceRoles = payload.resource_access?.['boardgame-frontend']?.roles || [];
    return [...realmRoles, ...resourceRoles];
  } catch {
    return [];
  }
};

// Detect if running in an iframe (embedded in arc platform)
const isEmbedded = (): boolean => {
  try {
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('embedded') === 'true') {
      return true;
    }
    return window.self !== window.top;
  } catch {
    return true;
  }
};

const isStandalone = (): boolean => {
  const urlParams = new URLSearchParams(window.location.search);
  if (urlParams.get('standalone') === 'true') {
    return true;
  }
  const path = window.location.pathname;
  const hasParticipants = urlParams.has('participants') || urlParams.has('myId');
  return (path === '/' || path === '/play') && !hasParticipants && !isEmbedded();
};

export function KeycloakProvider({ children }: { children: ReactNode }) {
    const [keycloak, setKeycloak] = useState<Keycloak | null>(null);
    const [authenticated, setAuthenticated] = useState(false);
    const [token, setToken] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const [isAdmin, setIsAdmin] = useState(false);
    const [standaloneMode, setStandaloneMode] = useState(false);

    useEffect(() => {
        const initKeycloak = async () => {
            if (isStandalone()) {
                console.log('[Keycloak] Running in standalone mode - skipping authentication');
                setStandaloneMode(true);
                setAuthenticated(false);
                setToken(null);
                setLoading(false);
                return;
            }

            try {
                const authUrl = import.meta.env.VITE_AUTH_URL || '/auth';
                const redirectUri = import.meta.env.VITE_REDIRECT_URI || window.location.origin;
                
                const urlParams = new URLSearchParams(window.location.search);
                const urlToken = urlParams.get('token');

                if (urlToken) {
                    console.log('Using token from URL parameter');
                    setToken(urlToken);
                    setAuthenticated(true);
                    setLoading(false);

                    sessionStorage.setItem('keycloak_token', urlToken);

                    const roles = decodeTokenRoles(urlToken);
                    setIsAdmin(roles.includes('admin') || roles.includes('ADMIN'));

                    urlParams.delete('token');
                    const remainingParams = urlParams.toString();
                    const newUrl = remainingParams
                        ? `${window.location.pathname}?${remainingParams}`
                        : window.location.pathname;
                    window.history.replaceState({}, document.title, newUrl);
                    return;
                }

                if (isEmbedded()) {
                    console.log('[Keycloak] Running embedded - requesting token from parent platform');

                    let tokenReceived = false;

                    const handleTokenMessage = (event: MessageEvent) => {
                        if (event.data?.type === 'AUTH_TOKEN' && event.data?.token) {
                            console.log('[Keycloak] Received token from parent platform');
                            tokenReceived = true;
                            const receivedToken = event.data.token;
                            setToken(receivedToken);
                            setAuthenticated(true);
                            setLoading(false);
                            sessionStorage.setItem('keycloak_token', receivedToken);

                            const roles = decodeTokenRoles(receivedToken);
                            setIsAdmin(roles.includes('admin') || roles.includes('ADMIN'));

                            window.removeEventListener('message', handleTokenMessage);
                        }
                    };

                    window.addEventListener('message', handleTokenMessage);

                    try {
                        window.parent.postMessage({ type: 'GAME_READY' }, '*');
                        console.log('[Keycloak] Sent GAME_READY to parent');
                    } catch (e) {
                        console.error('[Keycloak] Failed to send GAME_READY:', e);
                    }

                    setTimeout(() => {
                        if (!tokenReceived) {
                            console.warn('[Keycloak] Timeout waiting for token from parent, checking sessionStorage');
                            window.removeEventListener('message', handleTokenMessage);
                            const storedToken = sessionStorage.getItem('keycloak_token');
                            if (storedToken) {
                                setToken(storedToken);
                                setAuthenticated(true);
                                const roles = decodeTokenRoles(storedToken);
                                setIsAdmin(roles.includes('admin') || roles.includes('ADMIN'));
                            }
                            setLoading(false);
                        }
                    }, 3000);

                    return;
                }

                const kc = new Keycloak({
                    url: authUrl,
                    realm: import.meta.env.VITE_AUTH_REALM || 'boardgame-realm',
                    clientId: import.meta.env.VITE_AUTH_CLIENT || 'boardgame-frontend',
                });

                const initOptions: KeycloakInitOptions & { thirdPartyCookies?: boolean } = {
                    onLoad: 'check-sso',
                    silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
                    checkLoginIframe: false,
                    pkceMethod: 'S256',
                    thirdPartyCookies: false,
                    redirectUri: redirectUri
                };

                const auth = await kc.init(initOptions);

                setKeycloak(kc);
                setAuthenticated(auth);
                setToken(kc.token || null);
                setLoading(false);

                if (kc.token) {
                    sessionStorage.setItem('keycloak_token', kc.token);
                }

                if (auth && kc.token) {
                    const roles = decodeTokenRoles(kc.token);
                    setIsAdmin(roles.includes('admin') || roles.includes('ADMIN'));
                }

                if (auth) {
                    setInterval(() => {
                        kc.updateToken(70)
                            .then((refreshed) => {
                                if (refreshed) {
                                    setToken(kc.token || null);
                                    if (kc.token) {
                                        sessionStorage.setItem('keycloak_token', kc.token);
                                    }
                                }
                            })
                            .catch(() => {
                                console.error('Failed to refresh token');
                            });
                    }, 60000);
                }
            } catch (error) {
                console.error('Keycloak init failed:', error);
                setLoading(false);
            }
        };

        initKeycloak();
    }, []);

    const login = () => {
        keycloak?.login();
    };

    const logout = () => {
        sessionStorage.removeItem('keycloak_token');
        localStorage.removeItem('keycloak_token');
        keycloak?.logout();
    };

    return (
        <KeycloakContext.Provider value={{ keycloak, authenticated, token, loading, isAdmin, isStandaloneMode: standaloneMode, login, logout }}>
            {children}
        </KeycloakContext.Provider>
    );
}

export const useKeycloak = () => {
  const context = useContext(KeycloakContext);
  if (context === undefined) {
    throw new Error('useKeycloak must be used within a KeycloakProvider');
  }
  return context;
};
