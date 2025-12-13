import {createContext} from 'react';
import type {PaletteMode} from '@mui/material';

export type ThemeMode = 'light' | 'dark' | 'system';

export type ThemeContextType = {
    themeMode: ThemeMode;
    setThemeMode: (mode: ThemeMode) => void;
    actualMode: PaletteMode;
};

export const ThemeContext = createContext<ThemeContextType | undefined>(undefined);
