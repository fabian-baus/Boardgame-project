import { useState } from "react";
import tokenService from "../services/token.service";
import useFetchState from "../util/useFetchState";
import getErrorModal from "../util/getErrorModal";
import { Button, Table, Container, Card } from "react-bootstrap";
import { useNavigate, useSearchParams } from "react-router-dom";
import { COLORS } from "../static/StaticResources";

const jwt = tokenService.getLocalAccessToken();
const user = tokenService.getUser();

export default function MatchList() {
    const navigate = useNavigate();
    function handleDeleteGame(match) {
        const url = "/api/v1/matches/" + match.id;
        const isConfirmed = window.confirm("Are you sure you want to delete the game?");
        if (isConfirmed) {
            fetch(url, {
                method: "DELETE",
                headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
                body: JSON.stringify({})
            }).then(res => {
                if (res.status === 204) {
                    setId(Date.now().toString());
                    setMessage("Game successfully deleted");
                    setVisible(true);
                } else {
                    setMessage("Something went wrong");
                    setVisible(true);
                }
            });
        }
        return navigate("./");
    }
    const handleJoinMatch = (match) => {
        let password = null;
        if (match.password != null) {
            password = window.prompt("This is a private match. Please enter the password, the creator has defined.");
            if (password === null) {
                setMessage("Join cancelled.");
                setVisible(true);
                return;
            }
        }
        const backend_url = "/api/v1/matches/join/" + match.id;
        const reqBody = { "password": password };
        fetch(backend_url, {
            method: "POST",
            headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
            body: JSON.stringify(reqBody)
        }).then(res => {
            if (res.status === 200) {
                return navigate("/game-lobby/" + match.id);
            } else {
                setMessage("Password not correct");
                setVisible(true);
                return "something went wrong";
            }
        });
    };
    const handleExitMatch = (match) => {
        const backend_url = "/api/v1/matches/exit/" + match.id;
        const isConfirmed = window.confirm("Are you sure you want to exit the game?");
        if (isConfirmed) {
            fetch(backend_url, {
                method: "POST",
                headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
                body: JSON.stringify({})
            }).then(res => {
                if (res.status === 200) {
                    setId(Date.now().toString());
                    return navigate("./");
                }
            });
        } else {
            setMessage("Leaving cancelled");
            setVisible(true);
        }
    };
    const handleViewMatch = (match) => {
        navigate("/game-lobby/" + match.id);
    };
    const handleViewOngoingMatch = (match) => {
        navigate("/game/" + match.id);
    };
    const handleViewerMatch = (match) => {
        let password = null;
        if (match.password != null) {
            password = window.prompt("This is a private match. Please enter the password, the creator has defined.");
            if (password === null) {
                setMessage("Join cancelled.");
                setVisible(true);
                return;
            }
        }
        const backend_url = "/api/v1/matches/viewMatch/" + match.id;
        const reqBody = { "password": password };
        fetch(backend_url, {
            method: "POST",
            headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
            body: JSON.stringify(reqBody)
        }).then(res => {
            if (res.status === 200) {
                return navigate("/viewMatch/" + match.id);
            } else {
                setMessage("Password not correct");
                setVisible(true);
                return "something went wrong";
            }
        });
    };
    const [searchParams] = useSearchParams();
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [id, setId] = useState(Date.now().toString());
    const url = searchParams.get("status") ? "/api/v1/matches?status=" + searchParams.get("status") : "/api/v1/matches";
    const [matches] = useFetchState([], url, jwt, setMessage, setVisible, id);

    const matchesList = matches.map((match) => {
        const status = !match.start ? 'Waiting' : (match.finish ? 'Finished' : 'In Progress');
        const players = match.players ? match.players.map(p => p.user.username).join(', ') : '';
        return (
            <tr key={match.id} style={{ color: COLORS.lightGrayText }}>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{match.name}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{match.password ? "private" : "public"}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{match.start || ''}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{match.finish || ''}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{status}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{match.creator ? match.creator.username : ''}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>{players}</td>
                <td className="text-center" style={{ borderColor: COLORS.emerald }}>
                    {actionButton(match, handleJoinMatch, handleExitMatch, handleViewMatch, handleDeleteGame, handleViewOngoingMatch, handleViewerMatch)}
                </td>
            </tr>
        );
    });

    const modal = getErrorModal(setVisible, visible, message);

    return (
        <Container fluid style={{ backgroundColor: COLORS.appBackground, minHeight: '100vh', padding: '3rem 1rem' }}>
            <h1 className="text-center mb-4" style={{ color: COLORS.emerald }}>Matches</h1>
            {modal}
            <div style={{ overflowX: 'auto' }}>
                <Table bordered hover responsive variant="dark" className="align-middle"   style={{
                    backgroundColor: COLORS.iconBackground,
                    borderColor: COLORS.emerald,
                    color: COLORS.lightGrayText,
                    borderRadius: '1rem',
                    borderCollapse: 'separate',
                    borderSpacing: 0,
                    overflow: 'hidden',
                    borderWidth: '2px',
                    borderStyle: 'solid'
                }}>
                    <thead style={{ color: COLORS.emerald }}>
                    <tr>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Name</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Type</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Start</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Finish</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Status</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Creator</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Players</th>
                        <th className="text-center" style={{ borderColor: COLORS.emerald }}>Actions</th>
                    </tr>
                    </thead>
                    <tbody>{matchesList}</tbody>
                </Table>
            </div>
        </Container>
    );
}

function actionButton(match, handleJoinMatch, handleExitMatch, handleViewMatch, handleDeleteGame, handleViewOngoingMatch, handleViewerMatch) {
    const userInMatch = match.players.some(p => p.user.username === user.username);
    const matchStarted = (match.start != null);
    let button = null;
    if (!matchStarted && !userInMatch) {
        button = (
            <Button size="sm" style={{ backgroundColor: COLORS.emerald, borderColor: COLORS.emerald, color: COLORS.appBackground }} onClick={() => { handleJoinMatch(match) }}>
                Join
            </Button>
        );
    } else if (matchStarted && !userInMatch || match.finish != null) {
        button = (
            <Button size="sm" variant="secondary" style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }} onClick={() => { handleViewerMatch(match) }}>
                View
            </Button>
        );
    } else if (!matchStarted && userInMatch) {
        if (match.creator.username === user.username) {
            button = (
                <>
                    <Button size="sm" variant="danger" style={{ marginRight: '0.5rem', backgroundColor: '#dc3545', borderColor: '#dc3545' }} onClick={() => { handleDeleteGame(match) }}>
                        Delete
                    </Button>
                    <Button size="sm" variant="secondary" style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }} onClick={() => { handleViewMatch(match) }}>
                        View
                    </Button>
                </>
            );
        } else {
            button = (
                <>
                    <Button size="sm" variant="danger" style={{ marginRight: '0.5rem', backgroundColor: '#dc3545', borderColor: '#dc3545' }} onClick={() => { handleExitMatch(match) }}>
                        Exit
                    </Button>
                    <Button size="sm" variant="secondary" style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }} onClick={() => { handleViewMatch(match) }}>
                        View
                    </Button>
                </>
            );
        }
    } else if (matchStarted && userInMatch && match.finish == null) {
        button = (
            <Button size="sm" style={{ backgroundColor: COLORS.emerald, borderColor: COLORS.emerald, color: COLORS.appBackground }} onClick={() => { handleViewOngoingMatch(match) }}>
                View
            </Button>
        );
    }
    return button;
}
