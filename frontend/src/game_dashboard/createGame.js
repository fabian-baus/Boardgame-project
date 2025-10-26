import {
    useState
} from "react";
import tokenService from "../services/token.service";
import { Link } from "react-router-dom";
import { Form, Input, Label } from "reactstrap";
import getErrorModal from "./../util/getErrorModal";
import getIdFromUrl from "./../util/getIdFromUrl";
import useFetchState from "./../util/useFetchState";
import { useNavigate } from "react-router-dom";



export default function CreateGame() {
    const jwt = tokenService.getLocalAccessToken();
    const user = tokenService.getUser();

    const id = "new";
    const emptyGame = {
        id: null,
        name: "",
        password: "",
        creator: user.username,
    };

    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [game, setGame] = useState(
        emptyGame
    );

    const modal = getErrorModal(setVisible, visible, message);
    const navigate = useNavigate();
    function handleSubmit (e){
        e.preventDefault();
        const url = "/api/v1/matches";
        const reqBody = {
            "name" : game.name,
            "password" : game.password.trim() === "" ? null : game.password.trim(),
        }

        fetch(url, {
            method: "POST",
            headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
            body: JSON.stringify(reqBody)
        }).then(res => {
            if (res.status === 201) {
                return res.json();
            }
        })
            .then(match => {
                if (match) navigate("/game-lobby/" + match.id)}
            ).catch(err => console.error("Error creating match:", err));
    }
    function handleChange(event) {
        const target = event.target;
        const value = target.value;
        const name = target.name;
        setGame({ ...game, [name]: value });
    }
    return (
        <div className="auth-page-container">
            <h2 className="text-center">
                Create  a new game
            </h2>
            <div className="auth-form-container">
                {modal}
                <Form onSubmit={handleSubmit}>
                    <div className="custom-form-input">
                        <Label for="name" className="custom-form-input-label"> Name </Label>
                        <Input type="text" required onChange={handleChange} name="name" id="name" value={game.name || ""} className="custom-input" />
                    </div>
                    <div className="custom-form-input">
                        <Label for="Password" className="custom-form-input-label"> Password </Label>
                        <Input type="text" onChange={handleChange} name="password" id="password" value={game.password || ""}  className="custom-input" />
                    </div>
                    <div className="custom-button-row">
                        <button className="auth-button" type={"submit"}>Create Game</button>
                        <Link to={`/game_dashboard`} className="auth-button" style={{ textDecoration: "none" }} > Cancel </Link>
                    </div>
                </Form>
            </div>
        </div>
    );
}
