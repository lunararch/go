import type {ReactNode} from 'react';
import {useState} from 'react';
import {createTheme, ThemeProvider as MuiThemeProvider} from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import type {PaletteMode} from '@mui/material';
import {useSystemTheme} from '../hooks/useSystemTheme';
import {ThemeContext, type ThemeMode} from './ThemeContext.context';

type Props = {
    children: ReactNode;
};

export function ThemeProvider({children}: Props) {
    const [themeMode, setThemeModeState] = useState<ThemeMode>(() => {
        const saved = localStorage.getItem('themeMode');
        return (saved as ThemeMode) || 'system';
    });

    const systemTheme = useSystemTheme();

    const actualMode: PaletteMode = themeMode === 'system' ? systemTheme : themeMode;

    const setThemeMode = (mode: ThemeMode) => {
        setThemeModeState(mode);
        localStorage.setItem('themeMode', mode);
    };

    const theme = createTheme({
        palette: {
            mode: actualMode,
            primary: actualMode === 'dark'
                ? {
                    main: '#C084FC',
                    light: '#E9D5FF',
                    dark: '#7C3AED',
                    contrastText: '#0b0320',
                }
                : {
                    main: '#7C3AED',
                    light: '#ede9fe',
                    dark: '#4c1d95',
                    contrastText: '#ffffff',
                },
            secondary: actualMode === 'dark'
                ? {
                    main: '#FF87C0',
                    light: '#FFD6E8',
                    dark: '#D63384',
                    contrastText: '#0b0320',
                }
                : {
                    main: '#FF4081',
                    light: '#FFD6E7',
                    dark: '#C2185B',
                    contrastText: '#ffffff',
                },
            success: {
                main: '#28a745',
                light: '#48c774',
                dark: '#208838',
                contrastText: '#ffffff',
            },
            error: {
                main: '#dc3545',
                light: '#e35d6a',
                dark: '#c82333',
                contrastText: '#ffffff',
            },
            warning: {
                main: '#FFB020',
                light: '#FFD39A',
                dark: '#C18600',
                contrastText: '#0b0320',
            },
            info: {
                main: '#B794F4',
                light: '#E9D5FF',
                dark: '#7C3AED',
                contrastText: '#0b0320',
            },
            background: actualMode === 'dark'
                ? {
                    default: '#0b0212',
                    paper: '#12031a',
                }
                : {
                    default: '#FFF8FF',
                    paper: '#FFFFFF',
                },
            text: actualMode === 'dark'
                ? {
                    primary: '#ffffff',
                    secondary: '#a0a0a0',
                    disabled: '#6b7280',
                }
                : {
                    primary: '#1a1a1a',
                    secondary: '#666666',
                    disabled: '#9e9e9e',
                },
            divider: actualMode === 'dark' ? '#2b1236' : '#F5E8F8',
        },
        typography: {
            fontFamily: "'Inter', 'Segoe UI', system-ui, -apple-system, sans-serif",
            h1: {fontSize: '2.5rem', lineHeight: 1.2, fontWeight: 700},
            h2: {fontSize: '2rem', lineHeight: 1.3, fontWeight: 600},
            h3: {fontSize: '1.5rem', lineHeight: 1.4, fontWeight: 600},
            h4: {fontSize: '1.25rem', lineHeight: 1.4, fontWeight: 600},
            h5: {fontSize: '1rem', lineHeight: 1.4, fontWeight: 600},
            button: {textTransform: 'none', fontWeight: 600},
        },
        shape: {borderRadius: 10},
        components: {
            MuiButton: {
                styleOverrides: {
                    root: {textTransform: 'none', fontWeight: 600},
                    containedPrimary: {
                        backgroundColor: actualMode === 'dark' ? '#C084FC' : '#7C3AED',
                        color: actualMode === 'dark' ? '#0b0320' : '#fff',
                        '&:hover': {backgroundColor: actualMode === 'dark' ? '#E9D5FF' : '#5e21c8'}
                    }
                }
            },
            MuiChip: {
                styleOverrides: {
                    root: {
                        borderRadius: 9999,
                        fontWeight: 600,
                    }
                }
            },
            MuiCard: {
                styleOverrides: {
                    root: {borderRadius: 12}
                }
            }
        }
    });

    return (
        <ThemeContext.Provider value={{themeMode, setThemeMode, actualMode}}>
            <MuiThemeProvider theme={theme}>
                <CssBaseline/>
                {children}
            </MuiThemeProvider>
        </ThemeContext.Provider>
    );
}
