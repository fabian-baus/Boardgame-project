import React, {useState} from 'react';
import { Container, Row, Col, Card, Image, Button, Form, ListGroup } from 'react-bootstrap';
import tokenService from "../services/token.service";
import useFetchState from "../util/useFetchState";
import {COLORS} from "../static/StaticResources";
const DEFAULT_USER_DATA = {
    username: 'Loading...',
    id : 'Loading...',
    authority: { authority: 'Loading...' , id:'Loading...' },
};
const DEFAULT_STATISTICS_DATA = {
    totalGames: 0,
    totalWins: 0,
    winRate: 0,
}
const user = tokenService.getUser();
const jwt = tokenService.getLocalAccessToken();

export default function Profile() {
    const handleEditProfilePicture = () => console.log("Edit Profile Picture clicked");
    const handleSaveChanges = (dataToSave) => {
        fetch(backend_url, {
            headers: {"Content-Type": "application/json", "Authorization": `Bearer ${jwt}`},
            method: "POST",
            body: JSON.stringify(dataToSave),
        }).then(r => {
            if (r.status === 200) {
                return r.json();
            } else {
                return r.json();
            }
        })
     }
     const handleDChanges = () => {
        setId(Date.now().toString())
     }
     const [id, setId] = useState(Date.now().toString());
    const backend_url = "/api/v1/users/" + user.id;
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(true);
    const [userData, setUserData] = useFetchState(
        DEFAULT_USER_DATA,
        backend_url,
        jwt,
        setMessage,
        setVisible,
        id
    )
    const [statistics, setStatistics] = useFetchState(
        DEFAULT_STATISTICS_DATA,
        `api/v1/statistics/${user.id}`,
        jwt,
        setMessage,
        setVisible,
    )
    return (
        <Container fluid
                   style={{
                       minHeight: '100vh',
                       backgroundColor: COLORS.appBackground,
                       padding: '3rem 1rem',
                       fontFamily: 'system-ui, -apple-system, sans-serif'
                   }}
                   className="d-flex justify-content-center align-items-center"
        >
            <Card
                className="shadow-lg"
                style={{
                    maxWidth: '1200px',
                    width: '90%',
                    minHeight: '80vh',
                    borderRadius: '1.5rem',
                    backgroundColor: COLORS.cardBackground,
                    border: `2px solid ${COLORS.emerald}`
                }}
            >
                <Card.Body className="p-0">
                    <Row className="g-0 h-100">

                        {/* Left Column (Component) */}
                        <ProfileSidebar
                            username= {userData.username}
                            role= {userData.authority.authority}
                            handleEditProfilePicture={handleEditProfilePicture}
                        />

                        {/* Right Column Container */}
                        <Col md={8} className="p-4">
                            <Row className="g-4 h-100">

                                <Col xs={12} className="h-50 d-flex flex-column">
                                    <ProfileForm
                                        userData={userData}
                                        setUserData = {setUserData}
                                        handleSaveChanges = {handleSaveChanges}
                                        handleDChanges={handleDChanges}
                                    />
                                </Col>

                                <Col xs={12} className="h-50 d-flex flex-column">
                                    <PlayerStatistics statistics={statistics}/>
                                </Col>
                            </Row>
                        </Col>
                    </Row>
                </Card.Body>
            </Card>
        </Container>
    );
}

function PlayerStatistics({statistics}) {
    return (
        <Card className="flex-grow-1 p-4 border-0 shadow-sm" style={{ backgroundColor: COLORS.cardBackground }}>
            <Card.Title as="h4" className="mb-3" style={{ color: COLORS.emerald }}>
                Player Statistics
            </Card.Title>
            <hr style={{ borderColor: COLORS.iconBackground, opacity: 0.5 }} />
            <ListGroup variant="flush" style={{ backgroundColor: COLORS.cardBackground }}>
                <ListGroup.Item className="d-flex justify-content-between align-items-center" style={{ backgroundColor: COLORS.cardBackground, color: 'white' }}>
                    Games Played
                    <span className="badge rounded-pill" style={{ backgroundColor: COLORS.emerald, color: COLORS.appBackground }}>{statistics.totalGames}</span>
                </ListGroup.Item>
                <ListGroup.Item className="d-flex justify-content-between align-items-center" style={{ backgroundColor: COLORS.cardBackground, color: 'white' }}>
                    Games Won
                    <span className="badge rounded-pill" style={{ backgroundColor: COLORS.emerald, color: COLORS.appBackground }}>{statistics.totalWins}</span>
                </ListGroup.Item>
                <ListGroup.Item className="d-flex justify-content-between align-items-center" style={{ backgroundColor: COLORS.cardBackground, color: 'white' }}>
                    Win Rate
                    <span className="badge rounded-pill" style={{ backgroundColor: COLORS.emerald, color: COLORS.appBackground }}>{statistics.winRate} %</span>
                </ListGroup.Item>
            </ListGroup>
        </Card>
    );
}

function ProfileForm({ userData, handleSaveChanges, setUserData, handleDChanges}) {
    const [isEditing, setIsEditing] = useState(false);
    let button_text = isEditing ? "Save Changes" : "Edit";
    const handleInputChange = (e) => {
        const { id, value } = e.target;

        setUserData(prev => ({
            ...prev,
            [id]: value
        }));
    };

    const handleChanges = () => {
        if (!isEditing) {
            setIsEditing(true);
        } else {
            handleSaveChanges(userData);
            setIsEditing(false);
        }
    }
    const handleDiscardChanges = () => {
        handleDChanges();
        setIsEditing(false);
    }
    return (
        <Card className="flex-grow-1 p-4 border-0 shadow-sm" style={{ backgroundColor: COLORS.cardBackground }}>
            <Card.Title as="h4" className="mb-3" style={{ color: COLORS.emerald }}>
                Profile Information
            </Card.Title>
            <hr style={{ borderColor: COLORS.iconBackground, opacity: 0.5 }} />
            <Form>
                <Row className="mb-3">
                    <Form.Group as={Col} md={6} controlId="username">
                        <Form.Label className="text-white">Username</Form.Label>
                        <Form.Control disabled={true} onChange={handleInputChange} type="text" value={userData.username} style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }} />
                    </Form.Group>
                    <Form.Group as={Col} md={6} controlId="emailAdress">
                        <Form.Label className="text-white">Email Address</Form.Label>
                        <Form.Control disabled={!isEditing} type="email" onChange={handleInputChange} value={userData.emailAdress} style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }} />
                    </Form.Group>
                </Row>
                <Row className="mb-4">
                    <Form.Group as={Col} md={6} controlId="age">
                        <Form.Label className="text-white">Age</Form.Label>
                        <Form.Control disabled={!isEditing} type="text" onChange={handleInputChange} value={userData.age} style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }} />
                    </Form.Group>
                    <Form.Group as={Col} md={6} controlId="nationality">
                        <Form.Label className="text-white">Nationality</Form.Label>
                        <Form.Control disabled={!isEditing} type="text" onChange={handleInputChange} value={userData.nationality} style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.emerald, color: COLORS.lightGrayText }}></Form.Control>
                    </Form.Group>
                </Row>
                <div className="d-flex justify-content-end gap-2 mt-auto">
                    <Button
                        variant="success"
                        onClick={handleChanges}
                        className="fw-bold"
                        style={{ 
                            backgroundColor: COLORS.emerald, 
                            borderColor: COLORS.emerald,
                            color: COLORS.appBackground
                        }}
                    >
                        {button_text}
                    </Button>
                    { isEditing &&  <Button
                        variant="success"
                        onClick={handleDiscardChanges}
                        className="fw-bold"
                        style={{ backgroundColor: COLORS.iconBackground, borderColor: COLORS.lightGrayText }}
                    >
                        Discard Changes
                    </Button>

                    }
                </div>
            </Form>
        </Card>
    );
}

function ProfileSidebar({ username, role, handleEditProfilePicture }) {
    return (
        <Col md={4}
             className="d-flex flex-column align-items-center justify-content-center p-4"
             style={{
                 borderRight: `2px solid ${COLORS.emerald}`,
                 backgroundColor: COLORS.cardBackground,
                 borderTopLeftRadius: '1.3rem',
                 borderBottomLeftRadius: '1.3rem',
             }}
        >
            <div
                className="rounded-circle d-flex align-items-center justify-content-center mb-4"
                style={{
                    width: '180px',
                    height: '180px',
                    backgroundColor: COLORS.iconBackground,
                    border: `3px solid ${COLORS.emerald}`
                }}
            >
                <Image
                    src=""
                    roundedCircle
                    style={{ width: '120px', height: '120px' }}
                />
            </div>

            <h4 className="fw-bold text-white mb-2">{username}</h4>
            <p className="text-muted" style={{ color: COLORS.lightGrayText }}>{role}</p>

            <Button
                variant="outline-success"
                onClick={handleEditProfilePicture}
                className="w-75 mt-3 fw-bold"
                style={{ borderColor: COLORS.emerald, color: COLORS.emerald }}
            >
                Edit Profile Picture
            </Button>
        </Col>
    );
}
