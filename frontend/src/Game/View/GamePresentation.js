// src/game_dashboard/GamePresentation.js
import React from "react";
import { Container, Row, Col, Button } from "reactstrap";
import { ChatBubbleLeftRightIcon } from '@heroicons/react/24/outline';
import { GameProvider } from "../../context/GameContext";
import BoardView from "../Board/BoardView";
import FleetControlPanel from "../ActionSideBoard/MovingFleetPanel";
import GameChatSidebar from "../Chat/ChatSidebar";
import ScoreboardPanel from "../ActionSideBoard/ScoreboardPanel";


export default function GamePresentation({
                                             // Data
                                             game,
                                             user,
                                             allSectors,
                                             error,
                                             movingFleet,

                                             // UI State
                                             isChatOpen,
                                             toggleChat,
                                             readOnlyChat = false,

                                             // Context Props
                                             contextValue,
                                             fleetActions,
                                             actionPanel,
                                             hintPanel
                                         }) {
    const { COLORS } = contextValue;

    const display_phase = (level) => {
        switch (level) {
            case "INITIAL_PLACING": return "SETUP PHASE";
            case "PLAN": return "PLAN PHASE";
            case "PERFORM_EXPLORE": return "EXPLORE";
            case "PERFORM_EXPAND": return "EXPAND";
            case "PERFORM_EXTERMINATE": return "EXTERMINATE";
            case "EXPLOIT_SUSTAIN": return "SUSTAIN";
            case "EXPLOIT_SELECT": return "SCORE SELECTION";
            case "EXPLOIT_SCORE": return "SCORING";
            case "FINISHED": return "GAME ENDED";
            default: return "";
        }
    };

    return (
        <GameProvider value={contextValue}>
            <GameChatSidebar
                gameId={game.id}
                isOpen={isChatOpen}
                toggle={toggleChat}
                readOnlyChat={readOnlyChat}
            />

            <Button
                onClick={toggleChat}
                style={{
                    position: "fixed",
                    bottom: "2rem",
                    right: "2rem",
                    width: "60px",
                    height: "60px",
                    borderRadius: "50%",
                    backgroundColor: COLORS.emerald,
                    color: "white",
                    border: "none",
                    boxShadow: "0 4px 6px rgba(0,0,0,0.3)",
                    zIndex: 1040,
                    cursor: "pointer",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center"
                }}
                title="Open Game Chat"
            >
                <ChatBubbleLeftRightIcon style={{ width: '28px', height: '28px', strokeWidth: 2 }} />
            </Button>

            <Container
                fluid
                className="d-flex flex-column justify-content-center py-5"
                style={{
                    minHeight: "100vh",
                    backgroundColor: COLORS.appBackground,
                    fontFamily: "system-ui, -apple-system, sans-serif",
                }}
            >
                <header className="text-center mb-4">
                    <h1
                        className="fw-bolder text-white"
                        style={{ fontSize: "2.5rem", fontWeight: "900" }}
                    >
                        Pocket Imperium – <span style={{ color: COLORS.emerald }}>{display_phase(game.phase)}</span>
                    </h1>
                    <p className="text-white-50 mb-0">
                        Game Name - {game.name}
                    </p>
                </header>

                <Row
                    className="justify-content-center align-items-start w-100"
                    style={{ maxWidth: "1400px" }}
                >
                    <Col md="6" className="d-flex justify-content-center mb-4 mb-md-0">
                        <BoardView
                            sectors={allSectors}
                            error={error}
                        />
                    </Col>
                    <Col md="6">
                        <FleetControlPanel
                            movingFleet={movingFleet}
                            addShips={fleetActions.addShipsToFleet}
                            removeShips={fleetActions.removeShipsFromFleet}
                            COLORS={COLORS}
                        />
                        {actionPanel}
                        <ScoreboardPanel
                            game={game}
                            COLORS={COLORS}
                        />
                        {hintPanel}
                    </Col>
                </Row>
            </Container>
        </GameProvider>
    );
}
