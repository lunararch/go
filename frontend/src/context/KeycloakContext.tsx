import {createContext, type ReactNode, useContext, useEffect, useState} from 'react';
import Keycloak from 'keycloak-js';

interface KeycloakContextType {
  keycloak: Keycloak | null;
  authenticated: boolean;
  token: string | null;
  loading: boolean;
  isAdmin: boolean;
  login: () => void;
  logout: () => void;
}

const KeycloakContext = createContext<KeycloakContextType | undefined>(undefined);

const keycloakConfig = {
  url: '/auth',
  realm: 'boardgame-realm',
  clientId: 'boardgame-frontend',
};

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

export function KeycloakProvider({ children }: { children: ReactNode }) {
    const [keycloak, setKeycloak] = useState<Keycloak | null>(null);
    const [authenticated, setAuthenticated] = useState(false);
    const [token, setToken] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const [isAdmin, setIsAdmin] = useState(false);

    useEffect(() => {
        const initKeycloak = async () => {
            try {
                // For embedded mode, listen for postMessage from parent
                const urlParams = new URLSearchParams(window.location.search);
                const isEmbedded = urlParams.get('embedded') === 'true';

                if (isEmbedded && window.parent !== window) {
                    // Wait for token from parent via postMessage
                    window.addEventListener('message', (event) => {
                        if (event.data.type === 'AUTH_TOKEN' && event.data.token) {
                            console.log('Received token via postMessage (embedded mode)');
                            setToken(event.data.token);
                            setAuthenticated(true);

                            const roles = decodeTokenRoles(event.data.token);
                            setIsAdmin(roles.includes('admin') || roles.includes('ADMIN'));
                        }
                    });

                    // Signal parent that game is ready to receive token
                    window.parent.postMessage({type: 'GAME_READY'}, '*');
                    setLoading(false);
                    return;
                }

                // Standalone mode - try Keycloak SSO
                const kc = new Keycloak(keycloakConfig);

                const auth = await kc.init({
                    onLoad: 'check-sso',
                    silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
                    checkLoginIframe: false,
                    pkceMethod: 'S256',
                });

                setKeycloak(kc);
                setAuthenticated(auth);
                setToken(kc.token || null);
                setLoading(false);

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
        keycloak?.logout();
    };

    return (
        <KeycloakContext.Provider value={{ keycloak, authenticated, token, loading, isAdmin, login, logout }}>
            {children}
        </KeycloakContext.Provider>
    );
}

// eslint-disable-next-line react-refresh/only-export-components
export const useKeycloak = () => {
  const context = useContext(KeycloakContext);
  if (context === undefined) {
    throw new Error('useKeycloak must be used within a KeycloakProvider');
  }
  return context;
};
