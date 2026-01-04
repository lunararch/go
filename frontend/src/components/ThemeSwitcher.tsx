import {IconButton, ListItemIcon, ListItemText, Menu, MenuItem} from '@mui/material';
import {Brightness4, Brightness7, SettingsBrightness} from '@mui/icons-material';
import * as React from 'react';
import {useState} from 'react';
import {useThemeMode} from '../hooks/useThemeMode';

export function ThemeSwitcher() {
    const {themeMode, setThemeMode, actualMode} = useThemeMode();
    const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
    const open = Boolean(anchorEl);

    const handleClick = (event: React.MouseEvent<HTMLElement>) => {
        setAnchorEl(event.currentTarget);
    };

    const handleClose = () => {
        setAnchorEl(null);
    };

    const handleModeChange = (mode: 'light' | 'dark' | 'system') => {
        setThemeMode(mode);
        handleClose();
    };

    return (
        <>
            <IconButton
                onClick={handleClick}
                color="inherit"
                aria-label="toggle theme"
                size="small"
            >
                {actualMode === 'dark' ? <Brightness7/> : <Brightness4/>}
            </IconButton>
            <Menu
                anchorEl={anchorEl}
                open={open}
                onClose={handleClose}
                anchorOrigin={{
                    vertical: 'bottom',
                    horizontal: 'right',
                }}
                transformOrigin={{
                    vertical: 'top',
                    horizontal: 'right',
                }}
            >
                <MenuItem
                    onClick={() => handleModeChange('light')}
                    selected={themeMode === 'light'}
                >
                    <ListItemIcon>
                        <Brightness7 fontSize="small"/>
                    </ListItemIcon>
                    <ListItemText>Light</ListItemText>
                </MenuItem>
                <MenuItem
                    onClick={() => handleModeChange('dark')}
                    selected={themeMode === 'dark'}
                >
                    <ListItemIcon>
                        <Brightness4 fontSize="small"/>
                    </ListItemIcon>
                    <ListItemText>Dark</ListItemText>
                </MenuItem>
                <MenuItem
                    onClick={() => handleModeChange('system')}
                    selected={themeMode === 'system'}
                >
                    <ListItemIcon>
                        <SettingsBrightness fontSize="small"/>
                    </ListItemIcon>
                    <ListItemText>System</ListItemText>
                </MenuItem>
            </Menu>
        </>
    );
}
