import { useState } from "react";
import tokenService from "../services/token.service";
import useFetchState from "../util/useFetchState";
import getErrorModal from "../util/getErrorModal";
import { Button, ButtonGroup, Table } from "reactstrap";
import {Link, useNavigate, useSearchParams} from "react-router-dom";


const jwt = tokenService.getLocalAccessToken();
const user = tokenService.getUser();


export default function MatchList() {
    const navigate = useNavigate();
    function handleDeleteGame(match){
        const url = "/api/v1/matches/" + match.id;
        const isConfirmed = window.confirm("Are you sure you want to delete the game?");
        if (isConfirmed) {
            fetch(url, {
                method: "DELETE",
                headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
                body: JSON.stringify({})
            }).then(res => {
                if (res.status === 204) {
                    setId(Date.now().toString());
                    setMessage("Game successfully deleted")
                    setVisible(true)
                } else {
                    setMessage("Something went wrong")
                    setVisible(true)
                }
            })
        }
        return navigate("./")
    }
    const handleJoinMatch = (match) => {
        let password = null;
        if (match.password != null){
            password = window.prompt("This is a private match. Please enter the password, the creator has defined.")
            if (password === null) {
                setMessage("Join cancelled.");
                setVisible(true);
                return;
            }
        }
        const backend_url = "/api/v1/matches/join/" + match.id;
        const reqBody = {
            "password": password
        }
        fetch(backend_url, {
            method: "POST",
            headers: { "Content-Type": "application/json" , "Authorization": `Bearer ${jwt}`},
            body: JSON.stringify(reqBody)
        }).then(res => {
                if (res.status === 200) {
                    return navigate("/game-lobby/" + match.id);
                } else {
                    setMessage("Password not correct")
                    setVisible(true);
                    return "something went wrong";
                }
            }
        )
    }
    const handleExitMatch = (match) => {
        const backend_url = "/api/v1/matches/exit/" + match.id;
        const isConfirmed = window.confirm("Are you sure you want to exit the game?");
        if (isConfirmed) {
            fetch(backend_url, {
                method: "POST",
                headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
                body: JSON.stringify({})
            }).then(res => {
                    if (res.status === 200) {
                        setId(Date.now().toString());
                        return navigate("./");
                    }
                }
            )
        } else {
            setMessage("Leaving cancelled")
            setVisible(true)
        }
    }
    const handleViewMatch = (match) => {
      navigate("/game-lobby/" + match.id);
    }
    const handleViewOngoingMatch = (match) => {
        //TODO authorization
        navigate("/game/" + match.id);
    }
    const [searchParams] = useSearchParams();
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [id, setId] = useState(Date.now().toString());
    const url = searchParams.get("status") ? "/api/v1/matches?status=" + searchParams.get("status") : "/api/v1/matches"
    const [matches, setMatches] = useFetchState(
        [],
        url,
        jwt,
        setMessage,
        setVisible,
        id
    );

    const matchesList =
        matches.map((match) => {
            const status = !match.start ? 'Waiting' : (match.finish ? 'Finished' : 'In Progress');
            const players = match.players ? match.players.map(p => p.user.username).join(', ') : '';

            return (
                <tr key={match.id}>
                    <td className="text-center">{match.name}</td>
                    <td className="text-center">{match.password?"private":"public"}</td>
                    <td className="text-center">{match.start || ''}</td>
                    <td className="text-center">{match.finish || ''}</td>
                    <td className="text-center">{status}</td>
                    <td className="text-center">{match.creator ? match.creator.username : ''}</td>
                    <td className="text-center">{players}</td>
                    <td className="text-center">
                        {actionButton(match, handleJoinMatch, handleExitMatch, handleViewMatch, handleDeleteGame, handleViewOngoingMatch)}
                    </td>
                </tr>
            );
        });


    const modal = getErrorModal(setVisible, visible, message);

    return (
        <div>
            <div className="admin-page-container">
                <h1 className="text-center">Matches</h1>
                {modal}
                <div>
                    <Table aria-label="matches" className="mt-4">
                        <thead>
                        <tr>
                            <th width="10%" className="text-center">Name</th>
                            <th width="10%" className="text-center">Type</th>
                            <th width="15%" className="text-center">Start</th>
                            <th width="15%" className="text-center">Finish</th>
                            <th width="10%" className="text-center">Status</th>
                            <th width="10%" className="text-center">Creator</th>
                            <th width="15%" className="text-center">Players</th>
                            <th width="15%" className="text-center">Actions</th>
                        </tr>
                        </thead>
                        <tbody>{matchesList}</tbody>
                    </Table>
                </div>
            </div>
        </div>
    );
}
function actionButton (match, handleJoinMatch, handleExitMatch, handleViewMatch, handleDeleteGame, handleViewOngoingMatch) {
    const userInMatch = match.players.some(p => p.user.username === user.username);
    const matchStarted = (match.start != null);
    const isPrivate = match.password != null;
    let button = null;
    if (!matchStarted && !userInMatch) {
            button = (<Button
                size="sm"
                color="primary"
                aria-label={"join " + match.name}
                onClick={() => {handleJoinMatch(match)}}
                //tag={Link}
                //to={"/game-lobby/" + match.id}
            >
                Join
            </Button>)
    } else if (matchStarted && !userInMatch || match.finish != null) {
        button = (<Button
            size="sm"
            color="secondary"
            aria-label={"join " + match.name}
            to={"/archive/" + match.id}
        >
            View
        </Button>)
    } else if (!matchStarted && userInMatch) {
        if (match.creator.username === user.username) {
            button = (
                <ButtonGroup>
                    <Button
                        size="sm"
                        color="danger"
                        aria-label={"join " + match.name}
                        onClick={() => {handleDeleteGame(match)}}
                    >
                        Delete
                    </Button>
                    <Button
                        size="sm"
                        color="secondary"
                        aria-label={"join " + match.name}
                        to={"/archive/" + match.id}
                        onClick={() => {handleViewMatch(match)}}
                    >
                        View
                    </Button></ButtonGroup>)
        } else {
            button = (
                <ButtonGroup>
                    <Button
                        size="sm"
                        color="danger"
                        aria-label={"join " + match.name}
                        onClick={() => {handleExitMatch(match)}}
                    >
                        Exit
                    </Button>
                    <Button
                        size="sm"
                        color="secondary"
                        aria-label={"join " + match.name}
                        to={"/archive/" + match.id}
                        onClick={() => {handleViewMatch(match)}}
                    >
                        View
                    </Button>
                </ButtonGroup>)
        }
    } else if (matchStarted && userInMatch && match.finish == null) {
        button = (<Button
            size="sm"
            color="success"
            aria-label={"join " + match.name}
            onClick={() => {handleViewOngoingMatch(match)}}
        >
            View
        </Button>)
    }
    return button;
}
