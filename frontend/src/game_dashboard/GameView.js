import React, { useState, useEffect } from "react";
import { Container, Row, Col } from "reactstrap";
import CommandPlanner from "./CommandPlanner";
import BoardView from "./BoardView";
import getIdFromUrl from "../util/getIdFromUrl";
import InitialPlacing from "./InitialPlacing";
import useFetchState from "../util/useFetchState";
import tokenService from "../services/token.service";
import PerformStep from "./PerformStep";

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

    players: [
    ],

    phase: "LOBBY",
    round: 0,
    placementRound: 0,
    startPlayerIndex: 0,
    currentPerformIndex: 0,
    sectors: []
};

export default function GameView() {
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();
    const id = getIdFromUrl(2);
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [refetch, setRefetch] = useState(Date.now().toString());
    // State for holding ALL sector data (an array)
    const [allSectors, setAllSectors] = useFetchState(
        [],
        "/api/v1/sector-templates/sectors/" + id,
        jwt,
        setMessage,
        setVisible,
        refetch
    )
    const [selectedHexes, setSelectedHexes] = useState([]);
    const [error, setError] = useState(null);
    const [game, setGame] = useFetchState(
        EMPTY_GAME,
        "/api/v1/matches/getMatch/" + id,
        jwt,
        setMessage,
        setVisible,
        refetch
    )
    const playingUser =
        Array.isArray(game?.players) && game.players[game.currentPerformIndex]
            ? game.players[game.currentPerformIndex]
            : null;
    const isPlacing = playingUser?.user?.id === user?.id;

    async function handleSubmitPlans(order, user, matchId, jwt) {
        const playerId = user.id;

        try {
            const res = await fetch(`/api/v1/matches/${matchId}/plan`, {
                method: "POST",
                headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
                body: JSON.stringify({
                    playerId,
                    commands: order,
                }),
            });

            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            const updatedGame = await res.json();
            setRefetch(Date.now().toString());
            console.log("Plan successfully submitted:", updatedGame);
        } catch (err) {
            console.error("Failed to submit plan:", err);
        }
    }

    async function handleInitialPlacing() {
        try{
            const body = {
                hex1: selectedHexes[0]
            };
            const res = await fetch(`/api/v1/matches/${id}/placing`, {
                method: "POST",
                headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
                body: JSON.stringify(body),
            })
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            setSelectedHexes([])
            setRefetch(Date.now().toString());
        } catch (err) {
            console.error("Failed to place ships:", err);
        }
    }
    //Defines what happens on hex click, to specify whether the selction is valid or not (only for display purposes)
    function onHexClick(hex) {
        const curUser = tokenService.getUser();
        setSelectedHexes(prev => {
            if (!prev) prev = [];
            /*if (prev.some(h => h.id === hex.id)) { // if hex is in there, remove it
                return prev.filter(h => h.id !== hex.id);
            }*/
            if (!isPlacing) return; //do not select if current player is not placing
            if (game.phase === "INITIAL_PLACING") { //initial phase
                if ((hex.level !== 1) || (hex.owner && hex.owner.user.id !== curUser.id)) return prev; //do not select if hex is owned by someone else or hex is not level 1
                if (prev.length >= 1) { // only 1 choices erlaubt
                    return [...prev.slice(1), hex];
                }
                return [...prev, hex];
            }
            if (game.phase === "PLAN") return;
            if (game.phase === "PERFORM_EXPAND"){
                if (hex.owner && hex.owner.user.id === curUser.id) { // ensure hex is owned by player
                    const exploreCount = game.players.filter(p => p.plan[game.cardIndex] === "EXPAND").length;
                    if (prev.length >= (4 - exploreCount)) // ensure either the appropriate number of hexes can be picked depending on chosen cards
                    {
                        return [...prev.slice(1), hex];
                    }
                    return [...prev, hex];
                }
                return prev;
            }
        });
    }
    //specifies for gui which hexes are selectable
    function isSelectable (player, hex) {
        switch (game.phase){
            case "INITIAL_PLACING": return !hex.owner || (!!player && hex.owner.id === player.id && player.user?.id === user.id);
            case "PLAN" : return false
            case "PERFORM_EXPAND": return (hex.owner && !!player && hex.owner.id === player.id && player.user?.id === user.id);
        }
    }
    const display_phase = (level) => {
        switch (level) {
            case "INITIAL_PLACING": return "SETUP PHASE";
            case "PLAN" : return "PLAN PHASE";
            case "PERFORM_EXPLORE": return "EXPLORE";
            case "PERFORM_EXPAND" : return "EXPAND";
            case "PERFORM_EXTERMINATE" : return "EXTERMINATE";
            default: return "";
        }
    }
    return (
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
                    {/* Pass the *entire array* of sectors.
                      BoardView's internal logic will handle loading/error states.
                    */}
                    <BoardView
                        sectors={allSectors}
                        error={error}
                        COLORS={COLORS}
                        matchId={id}
                        onHexClick={onHexClick}
                        game={game}
                        selectedHexes={selectedHexes}
                        isSelectable={isSelectable}
                    />
                </Col>
                <Col md="6">
                    {actionBoard(game, setGame, handleSubmitPlans, handleInitialPlacing, isPlacing, playingUser)}
                </Col>
            </Row>

        </Container>
    );
}

function actionBoard(game, setGame, onPlansSubmit, onInitialSubmit, isPlacing, playingUser) {
    if (game.phase === "PLAN") {
        return (<CommandPlanner
            onSubmit={onPlansSubmit}
            colorClass="emerald"
            game={game}
        />)
    } else if (game.phase === "INITIAL_PLACING") {
        return (
            <InitialPlacing
                onSubmit={onInitialSubmit}
                game={game}
                isPlacing={isPlacing}
                />
        )
    } else if (game.phase.startsWith("PERFORM")) {
        return (
            <PerformStep
                onSubmit={onInitialSubmit}
                game={game}
                playingUser={playingUser}
            />
        )
    }
}
