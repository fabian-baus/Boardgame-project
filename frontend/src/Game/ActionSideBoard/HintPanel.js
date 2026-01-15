import React from "react";
import { Button, Card, CardBody, CardTitle } from "reactstrap";
import tokenService from "../../services/token.service";
import { cardFooterRounds } from "./CommandPlanner";
import { useGameContext } from "../../context/GameContext";
import { COLORS } from "../../static/StaticResources";


export default function HintPanel({ game, disabled = false, colorClass = "emerald" }) {
    return (
        <Card
            style={{
                borderRadius: "1.5rem",
                backgroundColor: COLORS.cardBackground,
                border: `2px solid ${COLORS[colorClass]}`,
                boxShadow: "0 20px 25px -5px rgba(0,0,0,0.3)",
                color: "white",
                marginTop: '20px',
            }}
        >
            <CardBody className="p-4">
                {formatGamePhase(game?.phase)}
            </CardBody>
        </Card>
    );
}

function formatGamePhase(phase) {
    switch (phase) {
        case "INITIAL_PLACING":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Initial Placing
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        Each player selects a level I hex to place a starting ship on. Then, in opposite turn order, players place their second ship on another level I hex.
                    </div>
                    </>);

        case "PLANNING":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Planning
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        Select which order in which to place your cards. Careful, for each player that puts a card in the same position, the card's effect will be weaker!
                    </div>
                    </>);

        case "PERFORM_EXPAND":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Expand Phase
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        Select one or more hexes to add ships to. Add one ship per click. Remember, each hex can only support an amount of ships equal to its level plus one!
                    </div>
                    </>);

        case "PERFORM_EXPLORE":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Explore Phase
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        Choose a hex containing atleast one of your ships to explore. Add ships to the fleet, then select a hex to explore into. That hex may be up to two hexes away. You may drop off or pick up ships in any hex along the way.
                    </div>
                    </>);

        case "PERFORM_EXTERMINATE":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Exterminate Phase
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        Choose a hex of atleast level I to exterminate. Then, choose any amount of surrounding hexes containing your ships to assist in the extermination.
                    </div>
                    </>);

        case "EXPLOIT_SUSTAIN":
            return (<>
                    </>);

        case "EXPLOIT_SELECT":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Exploit Phase
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        Select a sector to score points from. You may select two sectors if you control the tri-prime.
                    </div>
                    </>);

        case "EXPLOIT_SCORE":
            return (<>
                    <CardTitle tag="h3" className="fw-bold text-white mb-4 text-center">
                        Exploit Phase
                    </CardTitle>
                    <div className="d-flex flex-column gap-4 align-items-center text-center">
                        The player with the most points after 9 rounds wins.
                    </div>
                    </>);

        default:
            return "";
    }
}