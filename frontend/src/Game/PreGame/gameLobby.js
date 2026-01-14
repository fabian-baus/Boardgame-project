import React, { useState, useEffect } from 'react';
import { useNavigate } from "react-router-dom";
import { Container, Row, Col, Card, CardBody, CardTitle, CardText, Button, Modal, ModalHeader, ModalBody, ListGroup, ListGroupItem } from 'reactstrap';
import { ArrowLeftOnRectangleIcon } from '@heroicons/react/24/outline';
import getIdFromUrl from "../../util/getIdFromUrl";
import useFetchState from "../../util/useFetchState";
import tokenService from "../../services/token.service";
import {COLORS} from "../../static/StaticResources";
import gameInviteService from "../../services/gameInvite.service";


const customStyles = {
    cardShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.3)',
    buttonShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.3)',
    hoverTransformScale: 'scale(1.02)',
    baseTransformScale: 'scale(1)',
};
const user = tokenService.getUser();
const jwt = tokenService.getLocalAccessToken();

export default function GameLobby() {
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [dId, setdId] = useState(Date.now().toString())
    const [showInviteModal, setShowInviteModal] = useState(false);
    const [friends, setFriends] = useState([]);
    const [loadingFriends, setLoadingFriends] = useState(false);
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

    const handleOpenInviteModal = async () => {
        setLoadingFriends(true);
        setShowInviteModal(true);
        try {
            const response = await fetch(`/api/v1/friends/list?userId=${user.id}`, {
                headers: { "Authorization": `Bearer ${jwt}` }
            });
            const data = await response.json();
            setFriends(data);
        } catch (error) {
            console.error("Failed to load friends", error);
            setFriends([]);
        } finally {
            setLoadingFriends(false);
        }
    };

    const handleInviteFriend = async (friendUsername) => {
        try {
            await gameInviteService.sendInvite(friendUsername, parseInt(id), match.password || null);
            setMessage(`Invite sent to ${friendUsername}`);
            setVisible(true);
            setShowInviteModal(false);
        } catch (error) {
            setMessage("Failed to send invite: " + error.message);
            setVisible(true);
        }
    };
    const playerText = match.players.length === 2 ? "Player" : "Players"
    const matchText = match.players.length === 3 ? "Game Full" : `Waiting for ${3-match.players.length} ${playerText}`
    return (
        <Container fluid
                   className="d-flex flex-column align-items-center"
                   style={{
                       minHeight: '100vh',
                       backgroundColor: COLORS.appBackground,
                       padding: '3rem 1rem',
                       fontFamily: 'system-ui, -apple-system, sans-serif'
                   }}
        >
            <header className="text-center mb-5 w-100" style={{ maxWidth: '1000px' }}>
                <h1 className="fw-bolder text-white mb-2" style={{ fontSize: '3rem', fontWeight: '900' }}>
                    Game: <span style={{ color: COLORS.emerald }}>{match.name}</span>
                </h1>
                <p style={{ color: COLORS.lightGrayText }}>
                    {matchText}
                </p>
            </header>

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
                
                {user.username === match.creator.username && (
                    <Button
                        onClick={handleOpenInviteModal}
                        className="w-100 fw-bold border-0 mb-3"
                        style={{
                            padding: '0.75rem 1.5rem',
                            borderRadius: '0.75rem',
                            fontSize: '1rem',
                            transition: 'all 0.3s',
                            boxShadow: customStyles.buttonShadow,
                            backgroundColor: COLORS.indigo,
                            color: 'white',
                            cursor: 'pointer'
                        }}
                    >
                        Invite Friends
                    </Button>
                )}

                <Row className="justify-content-center w-100 mb-5" style={{ maxWidth: '1200px', gap: '2rem' }}>
                    <Col>
                        <Button
                            onClick={handleExitLobby}
                            className="p-0 border-0 bg-transparent d-flex align-items-center gap-2"
                            style={{
                                textDecoration: 'none',
                                cursor: 'pointer',
                                transition: 'color 0.3s',
                                color: COLORS.lightGrayText,
                                marginTop: '1rem',
                                fontFamily: 'var(--font-body)'
                            }}
                        >
                            <ArrowLeftOnRectangleIcon style={{ width: '20px', height: '20px' }} />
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

            <Modal isOpen={showInviteModal} toggle={() => setShowInviteModal(false)} style={{ backgroundColor: COLORS.cardBackground }}>
                <ModalHeader toggle={() => setShowInviteModal(false)} style={{ backgroundColor: COLORS.cardBackground, color: COLORS.emerald, borderBottom: `1px solid ${COLORS.borderGray}` }}>
                    Invite Friends to Match
                </ModalHeader>
                <ModalBody style={{ backgroundColor: COLORS.cardBackground }}>
                    {loadingFriends ? (
                        <p style={{ color: COLORS.lightGrayText }}>Loading friends...</p>
                    ) : friends.length === 0 ? (
                        <p style={{ color: COLORS.lightGrayText }}>No friends available to invite</p>
                    ) : (
                        <ListGroup>
                            {friends.map(friend => (
                                <ListGroupItem 
                                    key={friend.id}
                                    style={{
                                        backgroundColor: COLORS.cardBackground,
                                        color: COLORS.lightGrayText,
                                        borderColor: COLORS.borderGray,
                                        display: 'flex',
                                        justifyContent: 'space-between',
                                        alignItems: 'center'
                                    }}
                                >
                                    <span>{friend.username}</span>
                                    <Button
                                        size="sm"
                                        onClick={() => handleInviteFriend(friend.username)}
                                        style={{
                                            backgroundColor: COLORS.emerald,
                                            borderColor: COLORS.emerald,
                                            color: 'white'
                                        }}
                                    >
                                        Invite
                                    </Button>
                                </ListGroupItem>
                            ))}
                        </ListGroup>
                    )}
                </ModalBody>
            </Modal>
        </Container>
    );
}

function startButton ({user, match, handleStartGame}) {
    let showValue;
    if ((user.username === match.creator.username) && match.players.length === 3) {
        showValue = (
            <Button
                onClick={handleStartGame}
                className="w-100 fw-bold border-0 mb-3"
                style={{
                    padding: '1rem 1.5rem',
                    borderRadius: '0.75rem',
                    fontSize: '1.125rem',
                    transition: 'all 0.3s',
                    boxShadow: customStyles.buttonShadow,
                    backgroundColor: COLORS.emerald,
                    color: COLORS.appBackground,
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
                    className="w-100 fw-bold border-0 mb-3"
                    style={{
                        padding: '1rem 1.5rem',
                        borderRadius: '0.75rem',
                        fontSize: '1.125rem',
                        transition: 'all 0.3s',
                        boxShadow: customStyles.buttonShadow,
                        backgroundColor: COLORS.emerald,
                        color: COLORS.appBackground,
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
