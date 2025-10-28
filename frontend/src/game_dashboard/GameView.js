import { Container, Row, Col, Card } from "reactstrap";
import CommandPlanner from "./CommandPlanner";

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

    async function handleSubmit(order) {
        const matchId = 4;     // TODO
        const playerId = "P1"; // TODO

        try {
            const res = await fetch(`/api/v1/matches/${matchId}/plan`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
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
                    <Card
                        className="d-flex align-items-center justify-content-center text-white"
                        style={{
                            width: "100%",
                            height: "500px",
                            borderRadius: "1.25rem",
                            backgroundColor: COLORS.cardBackground,
                            border: `2px solid ${COLORS.indigo}`,
                            boxShadow: "0 20px 25px -5px rgba(0,0,0,0.3)",
                            fontSize: "1.25rem",
                            color: COLORS.lightGrayText,
                        }}
                    >
                        <div className="text-center">
                            <p style={{ fontWeight: "bold", color: COLORS.indigo }}>
                                Board Placeholder
                            </p>
                            <p style={{ fontSize: "0.95rem" }}>
                                (Game board will be rendered here)
                            </p>
                        </div>
                    </Card>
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
