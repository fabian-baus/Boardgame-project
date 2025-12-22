import React, { useState } from "react";
import getIdFromUrl from "../../util/getIdFromUrl";
import useFetchState from "../../util/useFetchState";
import tokenService from "../../services/token.service";
import GamePresentation from "./GamePresentation";
import {COLORS, EMPTY_GAME} from "../../static/StaticResources";

export default function ViewGame() {
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();
    const id = getIdFromUrl(2);
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [refetch, setRefetch] = useState(Date.now().toString());
    const [allSectors] = useFetchState(
        [],
        "/api/v1/sector-templates/sectors/" + id,
        jwt,
        setMessage,
        setVisible,
        refetch
    );
    const [error] = useState(null);
    const [game] = useFetchState(
        EMPTY_GAME,
        "/api/v1/matches/viewMatch/" + id,
        jwt,
        setMessage,
        setVisible,
        refetch
    );

    const emptyOperation = () => {};

    const gameContext = {
        COLORS,
        id,
        game,
        user,
        onHexClick: emptyOperation,
        selectedHexes: [],
        isSelectable: () => false,
        isPlacing: false,
        movingFleet: { ships: 0, hexId: null, hexStates: [] },
        clearSelection: emptyOperation,
        selectedHexesForExpand: [],
        startPlayer: game.players.find(p => p.performIndex === game.startPlayerIndex),
    };

    const [isChatOpen, setIsChatOpen] = useState(false);

    return (
        <GamePresentation
            game={game}
            user={user}
            allSectors={allSectors}
            error={error}
            movingFleet={{ ships: 0 }}
            isChatOpen={isChatOpen}
            toggleChat={() => setIsChatOpen(!isChatOpen)}
            readOnlyChat={true}
            contextValue={gameContext}
            fleetActions={{
                addShipsToFleet: emptyOperation,
                removeShipsFromFleet: emptyOperation
            }}
            actionPanel={
                <div className="text-white text-center p-4" style={{ backgroundColor: COLORS.cardBackground, borderRadius: "1rem" }}>
                    <h3>Spectator Mode</h3>
                    <p className="text-white-50">You are viewing this game as a spectator.</p>
                </div>
            }
        />
    );
}
