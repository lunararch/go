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

                const kc = new Keycloak({
                    url: authUrl,
                    realm: import.meta.env.VITE_AUTH_REALM || 'boardgame-realm',
                    clientId: import.meta.env.VITE_AUTH_CLIENT || 'boardgame-frontend',
                });

                const auth = await kc.init({
                    onLoad: 'check-sso',
                    silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
                    checkLoginIframe: false,
                    pkceMethod: 'S256',
                    redirectUri: redirectUri,
                });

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
