import React, { useState } from "react";
import {Card, CardBody, CardTitle, Button} from "reactstrap";
import getIdFromUrl from "../util/getIdFromUrl";
import tokenService from "../services/token.service";
import {cardFooterRounds} from "./CommandPlanner";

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


export default function InitialPlacing({ game, onSubmit, disabled = false, colorClass = "emerald" }) {
    //TODO get and send information of ship placements to backend
    const matchId = getIdFromUrl(2);
    const color = colorClass === "emerald" ? COLORS.emerald : COLORS.indigo;
    const hover = colorClass === "emerald" ? COLORS.emeraldHover : COLORS.indigoHover;
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();
    const playingUser = game.players[game.currentPerformIndex];
    const isPlacing = playingUser.user.id === user.id;
    console.log(JSON.stringify(playingUser));
    const submit = () => {
        if (!disabled) {
            onSubmit?.();
        }
    }

    return (
        <Card
            style={{
                borderRadius: "1.5rem",
                backgroundColor: COLORS.cardBackground,
                border: `2px solid ${color}`,
                boxShadow: "0 20px 25px -5px rgba(0,0,0,0.3)",
                color: "white",
            }}
        >
            <CardBody className="p-4">
                <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                    Distribute 2 ships
                </CardTitle>
                <div className="d-flex gap-3 mt-4">
                    {finishTurnButton(isPlacing, submit, color, hover)}
                </div>
            </CardBody>
            {cardFooterRounds("Initial Placing Rounds: ", (game.placementRound + 1), "/ 2")}
        </Card>
    );
}

function finishTurnButton(isPlacing, submit, color, hover) {
    let button;
    if (isPlacing) {
            button = (
        <Button
            onClick={submit}
            className="fw-bold border-0 flex-grow-1"
            style={{
                backgroundColor: true ? color : COLORS.iconBackground,
                boxShadow: "0 10px 15px -3px rgba(0,0,0,0.3)",
            }}
            onMouseEnter={e => {
                if (true) e.currentTarget.style.backgroundColor = hover;
            }}
            onMouseLeave={e => {
                if (true) e.currentTarget.style.backgroundColor = color;
            }}
        >
            Finish Turn
        </Button>)
    } else {
        button = (<p className="text-center" style={{ color: COLORS.lightGrayText, fontSize: '1.1rem' }}>
            Wait for the other players to finish their placements
        </p>)
    }
    return button;
}
