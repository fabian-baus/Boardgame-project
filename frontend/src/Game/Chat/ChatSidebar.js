import React, {useMemo, useState} from "react";
import ChatWindow from "../../chat/ChatWindow";

export default function GameChatSidebar({ gameId, isOpen, toggle, readOnlyChat = false }) {
    const matchChat = useMemo(() => ({
        id: `match-${gameId}`,
        type: "match",
        label: "Public Game Chat",
        matchId: gameId
    }), [gameId]);

    return (
        <div
            style={{
                position: "fixed",
                top: 0,
                right: isOpen ? 0 : "-350px",
                width: "350px",
                height: "100vh",
                backgroundColor: "#1a1d29",
                borderLeft: "1px solid #2d3748",
                transition: "right 0.3s ease-in-out",
                zIndex: 1050,
                display: "flex",
                flexDirection: "column",
                boxShadow: "-5px 0 15px rgba(0,0,0,0.5)"
            }}
        >
            <div style={{
                padding: "0.5rem",
                display: "flex",
                justifyContent: "flex-end",
                background: "#020617"
            }}>
                <button
                    onClick={toggle}
                    style={{
                        background: "transparent",
                        border: "none",
                        color: "#9ca3af",
                        cursor: "pointer",
                        fontSize: "1.2rem"
                    }}
                >
                    ✕
                </button>
            </div>
            <div style={{ flex: 1, overflow: "hidden" }}>
                {gameId && gameId !== 0 && (
                    <ChatWindow chat={matchChat} matchId={gameId} readOnly={readOnlyChat} />
                )}
            </div>
        </div>
    );
}
