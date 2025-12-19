import React from "react";
import { Button, Card, CardBody, CardTitle } from "reactstrap";
import tokenService from "../services/token.service";
import { cardFooterRounds } from "./CommandPlanner";
import { useGameContext } from "../context/GameContext";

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

export default function PerformStep({ submitExpand, submitExplore, submitExterminate, skipExterminate, skipExplore, game, playingUser }) {
    const user = tokenService.getUser();
    const { isPlacing } = useGameContext();
    const players = game?.players ?? [];
    return (
        <Card
            style={{
                borderRadius: "1.5rem",
                backgroundColor: COLORS.cardBackground,
                border: `2px solid ${COLORS.emerald}`,
                boxShadow: "0 20px 25px -5px rgba(0,0,0,0.3)",
                color: "white",
            }}
        >
            <CardBody className="p-4">
                <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                    Player Card Order
                </CardTitle>
                <div className="d-flex flex-column gap-4">
                    {players.map((p, index) => (
                        <div
                            key={index}
                            style={{
                                display: "flex",
                                justifyContent: "space-between",
                                gridTemplateColumns: "1fr 1fr 140px",
                                alignItems: "center",
                                padding: "0.75rem 1rem",
                                borderRadius: "0.75rem",
                                backgroundColor: "#3a4252",
                                border:
                                    playingUser.user.id === p.user.id
                                        ? `2px solid ${COLORS.emerald}`
                                        : "1px solid rgba(255,255,255,0.05)",
                            }}
                        >
                            <div
                                className="fw-bold"
                                style={{ fontSize: "1.1rem", color: COLORS.lightGrayText }}
                            >
                                Cards {p.user?.username}:
                            </div>
                            <div style={{ fontSize: "0.95rem", color: "white" }}>
                                {formatPlan(game.cardIndex, p.plan)}
                            </div>
                            <div style={{ width: "140px", textAlign: "center", display: 'flex', gap: '8px', justifyContent: 'center' }}>
                                <FinishButton
                                    submitExpand={submitExpand}
                                    submitExplore={submitExplore}
                                    submitExterminate={submitExterminate}
                                    skipExterminate={skipExterminate}
                                    skipExplore={skipExplore}
                                    isPlacing={isPlacing}
                                    p={p}
                                    user={user}
                                    playingUser={playingUser}
                                />
                            </div>
                        </div>
                    ))}
                </div>
            </CardBody>
            {cardFooterRounds("Game Round: ", game.round, "/ 9")}
        </Card>
    );
}

function FinishButton({ submitExpand, submitExplore, submitExterminate, skipExterminate, skipExplore, isPlacing, p, user, playingUser }) {
    const { game } = useGameContext();

    const onSubmitPhase = () => {
        switch (game.phase) {
            case "PERFORM_EXPAND":
                submitExpand && submitExpand();
                break;
            case "PERFORM_EXPLORE":
                submitExplore && submitExplore();
                break;
            case "PERFORM_EXTERMINATE":
                submitExterminate && submitExterminate();
                break;
            default:
                break;
        }
    };

    const onSkipExterminate = () => {
        switch (game.phase) {
            case "PERFORM_EXTERMINATE":
                skipExterminate && skipExterminate();
                break;
            case "PERFORM_EXPLORE":
                skipExplore && skipExplore();
                break;
        }
    }

    if (p.user.id === user.id && isPlacing) {
        const label =
            game.phase === "PERFORM_EXPLORE"
                ? "Move Fleet"
                : game.phase === "PERFORM_EXTERMINATE"
                    ? "Confirm Attack"
                    : "Finish Turn";

        return (
            <>
                {(game.phase === "PERFORM_EXTERMINATE" || game.phase === "PERFORM_EXPLORE") && (
                    <Button
                        onClick={onSkipExterminate}
                        className="fw-bold border-0"
                        style={{
                            backgroundColor: COLORS.lightGrayText,
                            color: COLORS.cardBackground,
                            boxShadow: "0 10px 15px -3px rgba(0,0,0,0.3)",
                            padding: "0.25rem 0.5rem",
                            flexGrow: 1,
                        }}
                        onMouseEnter={e => {
                            e.currentTarget.style.backgroundColor = 'white';
                        }}
                        onMouseLeave={e => {
                            e.currentTarget.style.backgroundColor = COLORS.lightGrayText;
                        }}
                    >
                        Skip
                    </Button>
                )}
                <Button
                    onClick={onSubmitPhase}
                    className="fw-bold border-0"
                    style={{
                        backgroundColor: COLORS.emerald,
                        boxShadow: "0 10px 15px -3px rgba(0,0,0,0.3)",
                        padding: "0.25rem 0.75rem",
                        flexGrow: 1,
                    }}
                    onMouseEnter={e => {
                        e.currentTarget.style.backgroundColor = COLORS.emeraldHover;
                    }}
                    onMouseLeave={e => {
                        e.currentTarget.style.backgroundColor = COLORS.emerald;
                    }}
                >
                    {label}
                </Button>
            </>
        );
    } else if (p.user.id !== user.id && p.user.id === playingUser.user.id) {
        return "Playing...";
    } else {
        return "Waiting...";
    }
}

function formatPlan(cardIndex, plan) {
    if (!plan || plan.length === 0) {
        return "No cards";
    }
    return plan
        .map((c, i) => (i <= cardIndex ? `${c}` : "Hidden"))
        .join(" → ");
}

