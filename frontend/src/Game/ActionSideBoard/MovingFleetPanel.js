import {Button, Card, CardBody} from "reactstrap";

export default function FleetControlPanel({ movingFleet, addShips, removeShips, COLORS }) {
    if (!movingFleet.hexId) return null;
    return (
        <Card className="mb-3" style={{ backgroundColor: COLORS.cardBackground, border: `1px solid ${COLORS.emerald}` }}>
            <CardBody className="d-flex justify-content-between align-items-center p-3">
                <div className="d-flex flex-column">
                    <h5 style={{ color: COLORS.emerald, fontWeight: "bold", margin: 0 }}>Active Fleet</h5>
                    <small style={{ color: COLORS.lightGrayText }}>Moves Left: {movingFleet.movesLeft}</small>
                </div>

                <div className="d-flex align-items-center gap-3">
                    <div className="text-center">
                        <div style={{ fontSize: "0.8rem", color: COLORS.lightGrayText }}>Ship Count</div>
                        <div style={{ fontSize: "1.5rem", fontWeight: "bold", color: "white" }}>{movingFleet.ships}</div>
                    </div>

                    <div className="d-flex gap-2">
                        <Button
                            style={{ backgroundColor: "firebrick", border: "none" }}
                            onClick={removeShips}
                            size="sm"
                        >
                            - Remove Ship
                        </Button>
                        <Button
                            style={{ backgroundColor: "darkgreen", border: "none" }}
                            onClick={addShips}
                            size="sm"
                        >
                            + Add Ship
                        </Button>
                    </div>
                </div>
            </CardBody>
        </Card>
    );
}
