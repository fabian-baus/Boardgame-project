import React from "react";
import { Card, CardBody, CardTitle } from "reactstrap";
import { TrophyIcon } from "@heroicons/react/24/solid";

export default function ScoreboardPanel({ game, COLORS }) {
    if (!game || !game.players) return null;

    const rankedPlayers = game.players.map(p => {
        const username = p.user ? p.user.username : "Unknown";
        let score = 0;
        if (p.score !== undefined) score = p.score;
        else if (game.score && game.score[username] !== undefined) score = game.score[username];

        return {
            id: p.id,
            username: username,
            colour: p.colour || "#ccc",
            score: score,
            isMe: false
        };
    });

    rankedPlayers.sort((a, b) => b.score - a.score);

    return (
        <Card
            className="mb-3"
            style={{
                marginTop: "1.5rem",
                backgroundColor: COLORS.cardBackground,
                border: `1px solid ${COLORS.indigo}`,
                borderRadius: "1rem",
                boxShadow: "0 10px 15px -3px rgba(0, 0, 0, 0.3)",
                color: COLORS.lightGrayText,
                overflow: "hidden"
            }}
        >
            <CardBody className="p-0">
                {/* Header */}
                <div
                    className="d-flex align-items-center p-3"
                    style={{
                        background: `linear-gradient(to right, ${COLORS.indigo}22, transparent)`,
                        borderBottom: `1px solid ${COLORS.indigo}44`
                    }}
                >
                    <div
                        className="d-flex align-items-center justify-content-center rounded-circle me-3"
                        style={{ width: "32px", height: "32px", backgroundColor: `${COLORS.emerald}22` }}
                    >
                        <TrophyIcon style={{ width: "18px", height: "18px", color: COLORS.emerald }} />
                    </div>
                    <CardTitle tag="h5" className="mb-0 fw-bold text-white" style={{ letterSpacing: "0.5px" }}>
                        Leaderboard
                    </CardTitle>
                </div>

                {/* List */}
                <div className="d-flex flex-column p-3 gap-2">
                    {rankedPlayers.map((player, index) => {
                        const isFirst = index === 0;
                        const isPodium = index < 3;

                        return (
                            <div
                                key={player.id}
                                className="d-flex align-items-center justify-content-between p-2 rounded transition-all"
                                style={{
                                    backgroundColor: isFirst ? `${COLORS.emerald}11` : "rgba(255, 255, 255, 0.03)",
                                    border: isFirst ? `1px solid ${COLORS.emerald}66` : "1px solid transparent",
                                    marginBottom: "4px"
                                }}
                            >
                                <div className="d-flex align-items-center" style={{ overflow: "hidden" }}>
                                    {/* Rank Number - Fixed Width Container for alignment */}
                                    <div
                                        className="d-flex justify-content-center align-items-center me-3"
                                        style={{
                                            minWidth: "24px",
                                            color: isFirst ? COLORS.emerald : COLORS.lightGrayText,
                                            fontWeight: isPodium ? "800" : "500",
                                            fontSize: isPodium ? "1.1rem" : "0.9rem"
                                        }}
                                    >
                                        {index + 1}
                                        <span style={{ marginLeft: "1px", opacity: 0.5 }}>.</span>
                                    </div>

                                    {/* Player Color Dot */}
                                    <div
                                        className="rounded-circle me-3 flex-shrink-0"
                                        style={{
                                            width: "10px",
                                            height: "10px",
                                            backgroundColor: player.colour,
                                            boxShadow: `0 0 8px ${player.colour}88`
                                        }}
                                    />

                                    {/* Player Name */}
                                    <span
                                        className="fw-bold text-white text-truncate"
                                        style={{
                                            fontSize: "0.95rem",
                                            maxWidth: "140px" // Prevents long names from breaking layout
                                        }}
                                        title={player.username}
                                    >
                                        {player.username}
                                    </span>
                                </div>

                                {/* Score Pill */}
                                <div
                                    className="d-flex align-items-center justify-content-center px-3 py-1 rounded-pill"
                                    style={{
                                        color: isFirst ? "#fff" : COLORS.lightGrayText,
                                        backgroundColor: isFirst ? COLORS.emerald : `${COLORS.indigo}44`,
                                        fontWeight: "700",
                                        minWidth: "45px",
                                        fontSize: "0.9rem",
                                        boxShadow: isFirst ? `0 0 10px ${COLORS.emerald}44` : "none"
                                    }}
                                >
                                    {player.score}
                                </div>
                            </div>
                        );
                    })}
                </div>
            </CardBody>
        </Card>
    );
}
