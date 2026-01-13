import React from 'react';
import GameSidebar from './GameSidebar';
import './GameLayout.css';

function GameLayout({ children, roles = [] }) {
    return (
        <div className="game-layout">
            <GameSidebar roles={roles} />
            <main className="game-content">
                {children}
            </main>
        </div>
    );
}

export default GameLayout;
