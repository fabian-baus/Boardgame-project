import React, { useState, useEffect } from "react";
import {Container, Row, Col, Button} from "reactstrap";
import CommandPlanner from "./CommandPlanner";
import BoardView from "./BoardView";
import getIdFromUrl from "../util/getIdFromUrl";
import InitialPlacing from "./InitialPlacing";
import useFetchState from "../util/useFetchState";
import tokenService from "../services/token.service";
import PerformStep from "./PerformStep";
import ExploitSelectView from "./ExploitSelectView";
import { GameProvider } from "../context/GameContext";
import { usePostState } from "../hooks/usePostState";
import { useHexActions } from "../hooks/useHexActions";
import FleetControlPanel from "./MovingFleetPanel";
import GameChatSidebar from "./ChatSidebar";

const COLORS = {
    appBackground: "#1a1d29",
    cardBackground: "#2d3748",
    emerald: "#10b981",
    emeraldHover: "#34d399",
    indigo: "#6366f1",
    indigoHover: "#818cf8",
    lightGrayText: "#d1d5db",
    iconBackground: "#4a5568",
    footerText: "#6b7280",
};

const EMPTY_GAME = {
    id: 0,
    name: "",
    start: null,
    finish: null,
    password: null,
    creator: {
        id: 0,
        username: "",
        emailAdress: "",
        age: 0,
        joinDate: "",
        nationality: "",
        authority: { id: 0, authority: "" }
    },
    players: [],
    phase: "LOBBY",
    round: 0,
    placementRound: 0,
    startPlayerIndex: 0,
    currentPerformIndex: 0,
    sectors: [],
    scoredSectorIds: [],
};

export default function GameView() {
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();
    const id = getIdFromUrl(2);
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [refetch, setRefetch] = useState(Date.now().toString());
    const [allSectors, setAllSectors] = useFetchState(
        [],
        "/api/v1/sector-templates/sectors/" + id,
        jwt,
        setMessage,
        setVisible,
        refetch
    );
    const [error, setError] = useState(null);
    const [game, setGame] = useFetchState(
        EMPTY_GAME,
        "/api/v1/matches/getMatch/" + id,
        jwt,
        setMessage,
        setVisible,
        refetch
    );
    const postData = usePostState(jwt, setMessage, setVisible);
    const playingUser = game?.players?.find(p => p.performIndex === game.currentPerformIndex);
    const isPlacing = playingUser?.user?.id === user?.id;

    const {
        addShipsToFleet,
        removeShipsFromFleet,
        movingFleet,
        selectedHexesForExpand,
        selectedHexes,
        onHexClick,
        isSelectable,
        clearSelection
    } = useHexActions(game, user, isPlacing);

    async function handleSubmitPlans(order, user, matchId, jwt) {
        const playerId = user.id;
        await postData(`/api/v1/matches/${matchId}/plan`, {
            playerId,
            commands: order,
        }, () => setRefetch(Date.now().toString()));
    }

    async function handleInitialPlacing() {
        await postData(`/api/v1/matches/${id}/placing`, {
            hexes: [selectedHexes[0]]
        }, () => {
            clearSelection();
            setRefetch(Date.now().toString());
        });
    }

    async function onExpandSubmit() {
        const expandCount = 4 - game.players.filter(p => p.plan[game.cardIndex] === "EXPAND").length;
        const body = {
            hexes: selectedHexes.slice(0, expandCount)
        };
        await postData(`/api/v1/matches/${id}/perform/expand`, body, () => {
            clearSelection();
            setRefetch(Date.now().toString());
        });
    }

    async function onExploreSubmit() {
        const body = {
            finalHexId: movingFleet.hexId,
            finalFleetShips: movingFleet.ships,
            pathStates: movingFleet.hexStates,
            path: selectedHexes.map(h => h.id)
        };
        await postData(`/api/v1/matches/${id}/perform/explore`, body, () => {
            setRefetch(Date.now().toString());
            clearSelection();
        });
    }

    async function onExterminateSubmit() {
        if (!game || selectedHexes.length < 2) {
            return;
        }
        const targetHex = selectedHexes[0];
        const sourceHexes = selectedHexes.slice(1);
        const attackingShipsPerSourceHex = {};
        sourceHexes.forEach(hex => {
            if (hex.ships > 0) {
                attackingShipsPerSourceHex[hex.id] = hex.ships;
            }
        });
        if (Object.keys(attackingShipsPerSourceHex).length === 0) {
            return;
        }
        const body = {
            invasions: [
                {
                    targetHexId: targetHex.id,
                    attackingShipsPerSourceHex
                }
            ]
        };
        await postData(`/api/v1/matches/${id}/perform/exterminate`, body, () => {
            clearSelection();
            setRefetch(Date.now().toString());
        });
    }

    async function onSkipExterminate() {
        await postData(`/api/v1/matches/${id}/perform/skip/exterminate`, {}, () => {
            clearSelection();
            setRefetch(Date.now().toString());
        });
    }

    async function onSustainReady() {
        if (playingUser?.performIndex === game.startPlayerIndex) {
            await postData(`/api/v1/matches/${id}/exploit/sustain`, {}, () => {
                setRefetch(Date.now().toString());
            });
        }
    }

    async function onExploitSelectSubmit(selectedSectorIds) {
        const body = {
            chosenSectorIds: selectedSectorIds
        };
        await postData(`/api/v1/matches/${id}/exploit/select`, body, () => {
            clearSelection();
            setRefetch(Date.now().toString());
        });
    }

    async function onExploitScoreReady() {
        await postData(`/api/v1/matches/${id}/exploit/score`, {}, () => {
            setRefetch(Date.now().toString());
        });
    }

    async function onSkipExplore() {
        await postData(`/api/v1/matches/${id}/perform/skip/explore`, {}, () => {
            setRefetch(Date.now().toString());
        });
    }

    useEffect(() => {
        if (game.phase === "EXPLOIT_SUSTAIN" && playingUser?.user?.id === user?.id) {
            onSustainReady();
        }
    }, [game.phase, playingUser]);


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

    const gameContext = {
        COLORS,
        id,
        onHexClick,
        game,
        selectedHexes,
        isSelectable,
        isPlacing,
        movingFleet,
        clearSelection,
        selectedHexesForExpand,
        startPlayer: game.players.find(p => p.performIndex === game.startPlayerIndex),
        user: user,
    };
    const [isChatOpen, setIsChatOpen] = useState(false);
    return (
        <GameProvider value={gameContext}>
            <GameChatSidebar
                gameId={id}
                isOpen={isChatOpen}
                toggle={() => setIsChatOpen(!isChatOpen)}
            />

            <Button
                onClick={() => setIsChatOpen(!isChatOpen)}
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
                    fontSize: "1.5rem",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center"
                }}
                title="Open Game Chat"
            >
                💬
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
                    <p className="text-white-50 mb-0">Choose the order of your 3 commands below</p>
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
                            addShips={addShipsToFleet}
                            removeShips={removeShipsFromFleet}
                            COLORS={COLORS}
                        />

                        <ActionBoard
                            game={game}
                            onPlansSubmit={handleSubmitPlans}
                            onInitialSubmit={handleInitialPlacing}
                            onExpandSubmit={onExpandSubmit}
                            onExploreSubmit={onExploreSubmit}
                            onExterminateSubmit={onExterminateSubmit}
                            onExploitSelectSubmit={onExploitSelectSubmit}
                            onExploitScoreReady={onExploitScoreReady}
                            skipExterminate={onSkipExterminate}
                            skipExplore={onSkipExplore}
                            isPlacing={isPlacing}
                            playingUser={playingUser}
                        />
                    </Col>
                </Row>
            </Container>
        </GameProvider>
    );
}

function ActionBoard({
                         game,
                         onPlansSubmit,
                         onInitialSubmit,
                         onExpandSubmit,
                         onExploreSubmit,
                         onExterminateSubmit,
                         onExploitSelectSubmit,
                         onExploitScoreReady,
                         skipExterminate,
                                skipExplore,
                         isPlacing,
                         playingUser
                     }) {
    if (game.phase === "PLAN") {
        return (
            <CommandPlanner
                onSubmit={onPlansSubmit}
                colorClass="emerald"
                game={game}
            />
        );
    } else if (game.phase === "INITIAL_PLACING") {
        return (
            <InitialPlacing
                onSubmit={onInitialSubmit}
                game={game}
                isPlacing={isPlacing}
            />
        );
    } else if (game.phase.startsWith("PERFORM")) {
        return (
            <PerformStep
                submitExpand={onExpandSubmit}
                submitExplore={onExploreSubmit}
                submitExterminate={onExterminateSubmit}
                skipExterminate={skipExterminate}
                skipExplore={skipExplore}
                game={game}
                playingUser={playingUser}
            />
        );
    } else if (game.phase === "EXPLOIT_SELECT" || game.phase === "EXPLOIT_SCORE") {
        return (
            <ExploitSelectView
                onSubmit={onExploitSelectSubmit}
                onScoreReady={onExploitScoreReady}
            />
        );
    }
    return null;
}
