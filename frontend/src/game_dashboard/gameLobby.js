import React, { useState } from 'react';
import { useNavigate } from "react-router-dom";
import { Container, Row, Col, Card, CardBody, CardTitle, CardText, Button } from 'reactstrap';
import getIdFromUrl from "../util/getIdFromUrl";
import useFetchState from "../util/useFetchState";
import tokenService from "../services/token.service";

//Colour constants
const COLORS = {
    appBackground: '#1a1d29',
    cardBackground: '#2d3748',
    emerald: '#10b981',
    emeraldHover: '#34d399',
    indigo: '#6366f1',
    indigoHover: '#818cf8',
    lightGrayText: '#d1d5db',
    iconBackground: '#4a5568',
    footerText: '#6b7280',
    red: '#ef4444',
};

const customStyles = {
    cardShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.3)',
    buttonShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.3)',
    hoverTransformScale: 'scale(1.02)',
    baseTransformScale: 'scale(1)',
    getBorderColor: (colorClass) => colorClass === 'emerald' ? COLORS.emerald : COLORS.indigo,
    getBgColor: (colorClass) => colorClass === 'emerald' ? COLORS.emerald : COLORS.indigo,
    getHoverBgColor: (colorClass) => colorClass === 'emerald' ? COLORS.emeraldHover : COLORS.indigoHover,
};
const user = tokenService.getUser();
const jwt = tokenService.getLocalAccessToken();

export default function GameLobby() {
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [dId, setdId] = useState(Date.now().toString())
    const navigate = useNavigate();
    const id = getIdFromUrl(2);
    const [match, setMatch] = useFetchState(
        null,
        "/api/v1/matches/getMatch/" + id,
        jwt,
        setMessage,
        setVisible,
        dId
    )
    const [bots] = useFetchState(
        [],
        "/api/v1/users/listBots",
        jwt,
        setMessage,
        setVisible,
        dId
    );

    
    //return early while loading to avoid mapping problems
    if (!match) return (
        <div className="min-h-screen flex flex-col items-center justify-center p-4" style={{ backgroundColor: COLORS.appBackground }}>
            <div className="text-center max-w-lg">
                <div className="w-12 h-12 border-4 border-gray-300 border-t-[#10b981] rounded-full animate-spin mx-auto mb-4"></div>
                <h2 className={`text-2xl font-semibold ${COLORS.white} mb-2`}>
                    <span className="me-2" role="img" aria-label="loading">⏳</span>
                    Loading Game ...
                </h2>
                <p className={COLORS.lightGrayText}>
                    Loading Match Details ...
                </p>
            </div>
        </div>
    );
    const isHost = user.username === match.creator.username;

    function handleStartGame(){
        fetch("/api/v1/matches/start/" + id, {
            method: "POST",
            headers: { "Content-Type": "application/json" , "Authorization": `Bearer ${jwt}`},
            body: JSON.stringify({})
        }).then(res => {
            if (res.ok) {navigate("/game/" + match.id)}
            else console.error(res.json());
        })
    }

    function handleExitLobby(){
        navigate('/game_dashboard');
    }
    function handleExitGame(){
        const url = "/api/v1/matches/exit/" + id;
        const isConfirmed = window.confirm("Are you sure you want to exit the game?");
        if (isConfirmed) {
            fetch(url, {
                method: "POST",
                headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
                body: JSON.stringify({})
            }).then(res => {
                    if (res.status === 200) {
                        setMessage("Successfully left the Match")
                        setVisible(true)
                        return navigate("/matches");
                    } else {
                        return navigate("./")
                    }
                }
            )
        } else {
            setMessage("Leaving cancelled")
            setVisible(true)
        }
    }
    function handleDeleteGame(){
        const url = "/api/v1/matches/" + id;
        const isConfirmed = window.confirm("Are you sure you want to delete the game?");
        if (isConfirmed) {
            fetch(url, {
                method: "DELETE",
                headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
                body: JSON.stringify({})
            }).then(res => {
                if (res.status === 204) {
                    setMessage("Game successfully deleted")
                    setVisible(true)
                    return navigate("/matches");
                } else {
                    setMessage("Something went wrong")
                    setVisible(true)
                }
            })
        }
        return navigate("./")
    }
    function handleKickPlayer(player){
        const url = "/api/v1/matches/remove/" + id;
        fetch (url, {
            method: "Post",
            headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
            body: JSON.stringify(player)
        }).then(res => {
            if (res.status === 200) {
                setMessage(`Player ${player.username} was successfully removed`)
                setVisible(true)
                setdId(Date.now().toString())
            } else {
                setMessage("Something went wrong")
                setVisible(true)
            }
        })
    }
    function handleAddBot(botId) {
        fetch(`/api/v1/matches/add/${id}/${botId}`, {
            method: "POST",
            headers: {
                "Authorization": `Bearer ${jwt}`
            }
        }).then(res => {
            if (res.ok) {
                setMessage("Bot added to game");
                setVisible(true);
                setdId(Date.now().toString()); // refresh match + bots
            } else {
                setMessage("Failed to add bot");
                setVisible(true);
            }
        });
    }
    const playerText = match.players.length === 2 ? "Player" : "Players"
    const matchText = match.players.length === 3 ? "Game Full" : `Waiting for ${3-match.players.length} ${playerText}`
    return (
        <Container fluid
                   className="d-flex justify-content-center"
                   style={{
                       minHeight: '100vh',
                       backgroundColor: COLORS.appBackground,
                       padding: '3rem 1rem',
                       fontFamily: 'system-ui, -apple-system, sans-serif'
                   }}
        >
        <Row className="w-100" style={{ maxWidth: '1400px' }}>
    {/* ===== Bot Sidebar (Host only) ===== */}
    {isHost && (
        <Col md="3" className="mb-4">
            <Card
                style={{
                    backgroundColor: COLORS.cardBackground,
                    borderRadius: '1rem',
                    boxShadow: customStyles.cardShadow,
                    border: '2px solid red'
                }}
            >
                <CardBody>
                    <CardTitle tag="h5" className="text-white mb-3">
                        🤖 Available Bots
                    </CardTitle>

                    {bots.length === 0 && (
                        <p style={{ color: COLORS.lightGrayText }}>
                            No bots available
                        </p>
                    )}

                    {bots.map(bot => {
                        const alreadyInGame = match.players
                            .some(p => p.user.id === bot.id);

                        return (
                            <div
                                key={bot.id}
                                className="d-flex justify-content-between align-items-center mb-2"
                            >
                                <span style={{ color: COLORS.lightGrayText }}>
                                    {bot.username}
                                </span>

                                <Button
                                    size="sm"
                                    // disabled={match.players.length >= 3 || alreadyInGame}

                                    onClick={() => handleAddBot(bot.id)}
                                    style={{
                                        backgroundColor: COLORS.indigo,
                                        border: 'none'
                                    }}
                                >
                                    {alreadyInGame ? "Added" : "Add"}
                                </Button>
                            </div>
                        );
                    })}
                </CardBody>
            </Card>
        </Col>
    )}    
    {/* ===== EXISTING CONTENT COLUMN ===== */}
    <Col md={isHost ? "9" : "12"}>

            <header className="text-center mb-5 w-100" style={{ maxWidth: '1000px' }}>
                <h1 className="fw-bolder text-white mb-2" style={{ fontSize: '3rem', fontWeight: '900' }}>
                    Game: <span style={{ color: COLORS.emerald }}>{match.name}</span>
                </h1>
                <p style={{ color: COLORS.lightGrayText }}>
                    {matchText}
                </p>
            </header>
            {/* <p style={{ color: 'yellow' }}>
    Logged in as: {user?.username} <br />
    Host is: {match.creator?.username} <br />
    isHost: {String(isHost)}
</p> */}

                <p style={{ color: COLORS.lightGrayText, textAlign: 'center', marginBottom: '2rem' }}>
                    {/* check who is the crator of match getmatch/id */}
                    Host: <span style={{ color: COLORS.emerald }}>{match.creator.username}</span>
                </p>


            {/* Spieler-Karten-Sektion */}
            <Row className="justify-content-center w-100 mb-5" style={{ maxWidth: '1200px', gap: '2rem' }}>
                {match.players.map((player) => (
                    <Col xs="12" sm="6" lg="4" key={player.id} className="d-flex p-0">
                        <PlayerCard
                            player={player}
                            match = {match}
                            user = {user}
                            handleKickPlayer={handleKickPlayer}
                        />
                    </Col>
                ))}
            </Row>

            {/* Start-Game- und Exit-Button-Sektion */}
            <div className="w-100 d-flex flex-column align-items-center" style={{ maxWidth: '400px' }}>
                {startButton({user, match, handleStartGame})}
                <Row className="justify-content-center w-100 mb-5" style={{ maxWidth: '1200px', gap: '2rem' }}>
                    <Col>
                        <Button
                            onClick={handleExitLobby}
                            className="p-0 border-0 bg-transparent text-white-50"
                            style={{
                                textDecoration: 'none',
                                cursor: 'pointer',
                                transition: 'color 0.3s',
                                color: COLORS.footerText,
                                marginTop: '1rem'
                            }}
                        >
                            <span className="me-2" role="img" aria-label="exit-game">🚪</span>
                            Leave Lobby
                        </Button>
                    </Col>
                    <Col>
                        {!(user.username === match.creator.username) ? (<Button
                            onClick={handleExitGame}
                            className="p-0 border-0 bg-transparent text-white-50"
                            style={{
                                textDecoration: 'none',
                                cursor: 'pointer',
                                transition: 'color 0.3s',
                                color: COLORS.footerText,
                                marginTop: '1rem'
                            }}
                        >
                            <span className="me-2" role="img" aria-label="exit-lobby">❌</span>
                            Leave Game
                        </Button>) : (<Button
                                onClick={handleDeleteGame}
                                className="p-0 border-0 bg-transparent text-white-50"
                                style={{
                                    textDecoration: 'none',
                                    cursor: 'pointer',
                                    transition: 'color 0.3s',
                                    color: COLORS.footerText,
                                    marginTop: '1rem'
                                }}
                            >
                                <span className="me-2" role="img" aria-label="exit-lobby">❌</span>
                                Delete Game
                            </Button>)}
                    </Col>
                </Row>
            </div>
        </Col>
    </Row>
        </Container>
    );
}

function startButton ({user, match, handleStartGame}) {
    let showValue;
    if ((user.username === match.creator.username) && match.players.length === 3) {
        showValue = (
            <Button
                onClick={handleStartGame}
                className="w-100 fw-bold text-white border-0 mb-3"
                style={{
                    padding: '1rem 1.5rem',
                    borderRadius: '0.75rem',
                    fontSize: '1.125rem',
                    transition: 'all 0.3s',
                    boxShadow: customStyles.buttonShadow,
                    backgroundColor: COLORS.emerald,
                    cursor: 'pointer'
                }}
            >
                Start Game
            </Button>
        )
    } else if (user.username === match.creator.username) {
        showValue =
            (
                <Button
                    disabled={true}
                    className="w-100 fw-bold text-white border-0 mb-3"
                    style={{
                        padding: '1rem 1.5rem',
                        borderRadius: '0.75rem',
                        fontSize: '1.125rem',
                        transition: 'all 0.3s',
                        boxShadow: customStyles.buttonShadow,
                        backgroundColor: COLORS.emerald,
                        cursor: 'pointer'
                    }}
                >
                    Waiting for Players to join
                </Button>
            )
    } else {
        showValue = (<p className="text-center" style={{ color: COLORS.lightGrayText, fontSize: '1.1rem' }}>
            Wait for the Host to start the match...
        </p>)
    }
    return showValue;
}

function PlayerCard({ player, match , user, handleKickPlayer}) {
    const [isCardHovered, setIsCardHovered] = useState(false);
    const borderColor = (player.user.username === match.creator.username) ? COLORS.emerald : COLORS.indigo;
    function handleRemPlayer(){
        handleKickPlayer(player);
    }
    return (
        <Card
            className="flex-grow-1 border-2"
            style={{
                borderRadius: '1.5rem',
                width: '100%',
                backgroundColor: COLORS.cardBackground,
                border: `2px solid ${borderColor}`,
                boxShadow: customStyles.cardShadow,
                transition: 'transform 0.3s',
                transform: isCardHovered ? customStyles.hoverTransformScale : customStyles.baseTransformScale,
                height: '100%'
            }}
            onMouseEnter={() => setIsCardHovered(true)}
            onMouseLeave={() => setIsCardHovered(false)}
        >
            <CardBody className="d-flex flex-column align-items-center p-4">

                <div className="rounded-circle d-flex align-items-center justify-content-center mb-4"
                     style={{
                         width: '96px',
                         height: '96px',
                         backgroundColor: COLORS.iconBackground
                     }}
                >
                    <span style={{ fontSize: '3rem' }} role="img" aria-label="player">
                       profile pic
                    </span>
                </div>

                <CardTitle tag="h3" className="fw-bold text-white mb-2 text-center" style={{ fontSize: '1.5rem' }}>
                    {player.user.username}
                </CardTitle>

                <CardText className="text-center mb-3" style={{ color: COLORS.lightGrayText, lineHeight: '1.6' }}>
                    {(player.user.username === match.creator.username) ? <span style={{ color: COLORS.emerald }}>Host</span> : 'Mitspieler'}
                </CardText>

                <div
                    className="p-1 px-3 rounded-pill fw-bold text-sm"
                    style={{
                        backgroundColor: player.status === "Ready" ? COLORS.emerald : COLORS.indigo,
                        color: COLORS.appBackground,
                        fontSize: '0.875rem'
                    }}
                >
                    {player.status}
                </div>

                {(user.username === match.creator.username) && !(player.user.username === match.creator.username) && (
                    <Button
                        size="sm"
                        className="mt-3"
                        style={{
                            backgroundColor: COLORS.red,
                            borderColor: COLORS.red,
                            color: 'white',
                            fontSize: '0.8rem'
                        }}
                        onClick={handleRemPlayer}
                    >
                        Remove Player
                    </Button>
                )}
            </CardBody>
        </Card>
    );
}
