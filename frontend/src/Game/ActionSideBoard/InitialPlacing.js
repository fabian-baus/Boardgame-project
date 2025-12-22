import React, { useState } from "react";
import {Card, CardBody, CardTitle, Button} from "reactstrap";
import getIdFromUrl from "../../util/getIdFromUrl";
import tokenService from "../../services/token.service";
import {cardFooterRounds} from "./CommandPlanner";
import { COLORS } from "../../static/StaticResources";


export default function InitialPlacing({ game, onSubmit, disabled = false, colorClass = "emerald", isPlacing }) {
    //TODO get and send information of ship placements to backend
    const matchId = getIdFromUrl(2);
    const color = colorClass === "emerald" ? COLORS.emerald : COLORS.indigo;
    const hover = colorClass === "emerald" ? COLORS.emeraldHover : COLORS.indigoHover;
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();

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
