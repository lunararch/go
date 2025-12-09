import {useEffect, useState} from 'react';
import type {PaletteMode} from '@mui/material';

export function useSystemTheme(): PaletteMode {
    const [systemTheme, setSystemTheme] = useState<PaletteMode>(() => {
        if (typeof window !== 'undefined' && window.matchMedia) {
            const isDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
            return isDark ? 'dark' : 'light';
        }
        return 'light';
    });

    useEffect(() => {
        if (typeof window === 'undefined' || !window.matchMedia) {
            return;
        }

        const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');

        const handleChange = (e: MediaQueryListEvent) => {
            const newTheme = e.matches ? 'dark' : 'light';
            setSystemTheme(newTheme);
        };

        mediaQuery.addEventListener('change', handleChange);

        return () => {
            mediaQuery.removeEventListener('change', handleChange);
        };
    }, []);

    return systemTheme;
}
