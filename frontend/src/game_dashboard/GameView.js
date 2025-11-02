import React, { useState, useEffect } from "react";
import { Container, Row, Col } from "reactstrap";
import CommandPlanner from "./CommandPlanner";
import BoardView from "./BoardView";
import getIdFromUrl from "../util/getIdFromUrl";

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

export default function GameView() {
    
    // State for holding ALL sector data (an array)
    const [allSectors, setAllSectors] = useState(null);
    const [error, setError] = useState(null);
    const id = getIdFromUrl(2);
    // Fetch all sector data when component mounts
    useEffect(() => {
        async function fetchAllSectorData() {
            try {
                // Fetch ALL templates from the root endpoint
                const res = await fetch("/api/v1/sector-templates/sectors/" + id );

                if (!res.ok) {
                    throw new Error(`HTTP ${res.status}: ${res.statusText}`);
                }
                const data = await res.json(); // data is now an array
                console.log(data);
                setAllSectors(data);
            } catch (err) {
                console.error("Failed to fetch sector data:", err);
                setError(err.message);
            }
        }
        
        fetchAllSectorData();
    }, []); // Empty array means this runs once on mount

    async function handleSubmit(order, user, matchId, jwt) {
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
            console.log("Plan successfully submitted:", updatedGame);
        } catch (err) {
            console.error("Failed to submit plan:", err);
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
                    Pocket Imperium – <span style={{ color: COLORS.emerald }}>Plan Phase</span>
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
                    />
                </Col>
                <Col md="6">
                    <CommandPlanner
                        onSubmit={handleSubmit}
                        colorClass="emerald"
                    />
                </Col>
            </Row>
        </Container>
    );
}
