import React, { useState, useEffect } from "react";
import getIdFromUrl from "../../util/getIdFromUrl";
import useFetchState from "../../util/useFetchState";
import tokenService from "../../services/token.service";
import { usePostState } from "../../hooks/usePostState";
import { useHexActions } from "../../hooks/useHexActions";
import GamePresentation from "./GamePresentation";
import GameActionSideboard from "../ActionSideBoard/GameActionSideboard";
import {EMPTY_GAME, COLORS} from "../../static/StaticResources";
import HintPanel from "../ActionSideBoard/HintPanel";


export default function GamePlayingContainer() {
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

    // Polling to refresh every 3 sec
    useEffect(() => {
        if (game?.phase === "FINISHED") return;

        const interval = setInterval(() => {
            setRefetch(Date.now().toString());
    }, 3000);

    return () => clearInterval(interval);
}, [game?.phase]);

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
    }, [game.phase, playingUser?.user?.id]);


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

    const renderActionBoard = () => {
        return (
            <GameActionSideboard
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
        )
    }

    const renderHintPanel = () => {
        return (
            <HintPanel
                game={game}
                disabled={false}
                colorClass={"text-white"}
            />
        )
    }

    const [isChatOpen, setIsChatOpen] = useState(false);
    return (
        <GamePresentation
            game={game}
            user={user}
            allSectors={allSectors}
            error={error}
            movingFleet={movingFleet}
            isChatOpen={isChatOpen}
            toggleChat={() => setIsChatOpen(!isChatOpen)}
            contextValue={gameContext}
            fleetActions={{ addShipsToFleet, removeShipsFromFleet }}
            actionPanel={renderActionBoard()}
            hintPanel={renderHintPanel()}
        />
    );
}

