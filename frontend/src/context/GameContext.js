import { createContext, useContext } from 'react';

const GameContext = createContext();

export function GameProvider({ children, value }) {
    return <GameContext.Provider value={value}>{children}</GameContext.Provider>;
}

export function useGameContext() {
    const context = useContext(GameContext);
    if (!context) throw new Error('useGameContext must be used within GameProvider');
    return context;
}
