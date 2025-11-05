import React, { useState } from "react";
import {Card, CardBody, CardTitle, Button, Row, Col, ListGroup, ListGroupItem, CardFooter} from "reactstrap";
import {useSearchParams} from "react-router-dom";
import getIdFromUrl from "../util/getIdFromUrl";
import tokenService from "../services/token.service";
import button from "bootstrap/js/src/button";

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

const ALL_CARDS = ["EXPAND", "EXPLORE", "EXTERMINATE"];

export default function CommandPlanner({ game, onSubmit, disabled = false, colorClass = "emerald" }) {
    const [order, setOrder] = useState([]);
    const matchId = getIdFromUrl(2);
    const color = colorClass === "emerald" ? COLORS.emerald : COLORS.indigo;
    const hover = colorClass === "emerald" ? COLORS.emeraldHover : COLORS.indigoHover;
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();
    const remaining = ALL_CARDS.filter(c => !order.includes(c));
    const currentPlayer = game.players.find(pr => pr.user.id === user.id);
    const hasSubmittedPlan = currentPlayer?.plan?.length > 0;

    const add = c => !disabled && order.length < 3 && setOrder([...order, c]);
    const remove = i => !disabled && setOrder(order.filter((_, idx) => idx !== i));
    const move = (i, d) => {
        if (disabled || hasSubmittedPlan) return;
        const j = i + d;
        if (j < 0 || j >= order.length) return;
        const copy = [...order];
        [copy[i], copy[j]] = [copy[j], copy[i]];
        setOrder(copy);
    };
    const reset = () => !disabled && setOrder([]);
    const submit = () => {
        if (!disabled && order.length === 3) {
            onSubmit?.(order, user, matchId, jwt);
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
                    Choose Command Order
                </CardTitle>

                <Row className="g-4">
                    <Col md="6">
                        <h5 className="text-white-50 mb-3">Available</h5>
                        <div className="d-flex flex-wrap gap-2">
                            {remaining.map(c => (
                                <Button
                                    key={c}
                                    disabled={hasSubmittedPlan || disabled || order.length >= 3}
                                    onClick={() => add(c)}
                                    className="fw-bold border-0"
                                    style={{
                                        backgroundColor: color,
                                        boxShadow: "0 10px 15px -3px rgba(0,0,0,0.3)",
                                        transition: "background 0.2s",
                                    }}
                                    onMouseEnter={e => (e.currentTarget.style.backgroundColor = hover)}
                                    onMouseLeave={e => (e.currentTarget.style.backgroundColor = color)}
                                >
                                    {c}
                                </Button>
                            ))}
                            {remaining.length === 0 && (
                                <span style={{ color: COLORS.lightGrayText }}>All selected</span>
                            )}
                        </div>
                    </Col>

                    <Col md="6">
                        <h5 className="text-white-50 mb-3">Selected Order</h5>
                        <ListGroup style={{ background: "transparent" }}>
                            {order.map((c, i) => (
                                <ListGroupItem
                                    key={c}
                                    className="d-flex align-items-center justify-content-between"
                                    style={{
                                        background: "transparent",
                                        border: `1px dashed ${COLORS.footerText}`,
                                        color: "white",
                                        borderRadius: "0.75rem",
                                        marginBottom: "0.5rem",
                                    }}
                                >
                                    <span>{i + 1}. {c}</span>
                                    <div className="d-flex gap-2">
                                        <Button size="sm" disabled={hasSubmittedPlan || i === 0} onClick={() => move(i, -1)} style={{ backgroundColor: COLORS.iconBackground }}>↑</Button>
                                        <Button size="sm" disabled={hasSubmittedPlan || i === order.length - 1} onClick={() => move(i, 1)} style={{ backgroundColor: COLORS.iconBackground }}>↓</Button>
                                        <Button size="sm" disabled={hasSubmittedPlan} onClick={() => remove(i)} style={{ backgroundColor: "#8b0000" }}>×</Button>
                                    </div>
                                </ListGroupItem>
                            ))}
                            {order.length === 0 && (
                                <ListGroupItem
                                    style={{
                                        background: "transparent",
                                        border: `1px dashed ${COLORS.footerText}`,
                                        color: COLORS.lightGrayText,
                                        borderRadius: "0.75rem",
                                    }}
                                >
                                    Select exactly 3 commands
                                </ListGroupItem>
                            )}
                        </ListGroup>
                    </Col>
                </Row>

                <div className="d-flex gap-3 mt-4">
                    {submitCardsButton(submit, reset, order, color, hover, hasSubmittedPlan)}
                </div>
            </CardBody>
            {cardFooterRounds("Game Round: ", game.round + 1, "/ 9")}
        </Card>
    );
}
function submitCardsButton(submit, reset, order, color, hover, hasSubmittedPlan) {
    let button;
    if (!hasSubmittedPlan) {
            button = (
                <>
                    <Button onClick={reset} disabled={order.length === 0}
                className="fw-bold border-0"
                style={{backgroundColor: COLORS.iconBackground}}>
            Reset
        </Button>
        <Button
            onClick={submit}
            disabled={order.length !== 3}
            className="fw-bold border-0 flex-grow-1"
            style={{
                backgroundColor: order.length === 3 ? color : COLORS.iconBackground,
                boxShadow: "0 10px 15px -3px rgba(0,0,0,0.3)",
            }}
            onMouseEnter={e => {
                if (order.length === 3) e.currentTarget.style.backgroundColor = hover;
            }}
            onMouseLeave={e => {
                if (order.length === 3) e.currentTarget.style.backgroundColor = color;
            }}
        >
            Submit Plan
        </Button></>)
    } else {
        button = (<p className="text-center" style={{ color: COLORS.lightGrayText, fontSize: '1.1rem' }}>
            Wait for the other players to make their selection
        </p>)
    }
    return button;
}
export function cardFooterRounds (text0, text, text2) {
    return (<CardFooter
        className="text-center"
        style={{
            backgroundColor: "transparent",
            borderTop: `1px solid ${COLORS.iconBackground}`,
            color: COLORS.lightGrayText,
        }}
    >
                <span style={{ fontSize: "1.1rem" }}>
                    {text0}
                    <span className="fw-bold" style={{ color: "white" }}>
                        {text}
                    </span>{" "}
                    {text2}
                </span>
    </CardFooter>)
}
