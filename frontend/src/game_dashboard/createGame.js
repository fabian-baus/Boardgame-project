import { useState } from "react";
import tokenService from "../services/token.service";
import { Link } from "react-router-dom";
import { Container, Form, Button } from "react-bootstrap";
import getErrorModal from "./../util/getErrorModal";
import { useNavigate } from "react-router-dom";
import {StyledForm} from "../components/StyledForm";

const COLORS = {
    appBackground: '#1a1d29',
    cardBackground: '#2d3748',
    emerald: '#10b981',
    lightGrayText: '#d1d5db',
    iconBackground: '#4a5568',
};

export default function CreateGame() {
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();

    const emptyGame = {
        id: null,
        name: "",
        password: "",
        creator: user.username,
    };

    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [game, setGame] = useState(emptyGame);

    const modal = getErrorModal(setVisible, visible, message);
    const navigate = useNavigate();

    const formInputs = [
        { name: "name", placeholder: "Enter Game Name", label: "Name" },
        { name: "password", placeholder: "Leave empty for public game", label: "Password" },
    ];
    function handleCreate(e) {
        e.preventDefault();
        const url = "/api/v1/matches";
        const reqBody = {
            "name": game.name,
            "password": game.password.trim() === "" ? null : game.password.trim(),
        }

        fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json", "Authorization": `Bearer ${jwt}` },
            body: JSON.stringify(reqBody)
        }).then(res => {
            if (res.status === 201) {
                return res.json();
            }
        })
            .then(match => {
                if (match) navigate("/game-lobby/" + match.id)
            }).catch(err => console.error("Error creating match:", err));
    }

    function handleChange(event) {
        const target = event.target;
        const value = target.value;
        const name = target.name;
        setGame({ ...game, [name]: value });
    }

    return (
        <Container fluid style={{ backgroundColor: COLORS.appBackground, minHeight: '100vh', padding: '3rem 1rem' }}>
            <style>{`
                .light-gray-placeholder::placeholder {
                    color: ${COLORS.lightGrayText};
                    opacity: 1;
                }
            `}</style>
            <div style={{ maxWidth: '600px', margin: '0 auto' }}>
                <h1 className="text-center mb-4" style={{ color: COLORS.emerald }}>Create a New Game</h1>
                {modal}
                <div style={{
                    backgroundColor: COLORS.iconBackground,
                    padding: '2rem',
                    borderRadius: '1rem',
                    border: `2px solid ${COLORS.emerald}`
                }}>
                    <StyledForm handleSubmit={handleCreate} values={game} handleChange={handleChange} inputs={formInputs} successName={"Create Game"} cancelLink={"/game_dashboard"}/>
                </div>
            </div>
        </Container>
    );
}


