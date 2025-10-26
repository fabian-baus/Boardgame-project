import React, { useState } from 'react';
import { useNavigate } from "react-router-dom";
import { Container, Row, Col, Card, CardBody, CardTitle, CardText, Button } from 'reactstrap';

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

export default function GameDashboard() {
    const navigate = useNavigate();

    function handleCreateGame() {
        console.log("Navigating to Create Game Form...");
        navigate('/matches/new');
    }

    function handleJoinGame() {
        console.log("Navigating to Join Game/Lobby List...");
        navigate('/matches?status=waiting');
    }

    function handleViewMatches() {
        console.log("Navigating to Matches...");
        navigate('/matches?status=playing');
    }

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
            <header className="text-center mb-5">
                <h1 className="fw-bolder text-white mb-2" style={{ fontSize: '3rem', fontWeight: '900' }}>
                    Chose your <span style={{ color: COLORS.emerald }}>Action</span>
                </h1>
            </header>

            <Row className="justify-content-center w-100" style={{ maxWidth: '1200px', gap: '2rem' }}>
                <Col xs="12" sm="6" lg="5" className="d-flex p-0">
                    <ActionCard
                        title="Create New Game"
                        description="Start a new private or public game and invite your friends to play."
                        buttonText="Create Game"
                        icon="➕"
                        colorClass="emerald"
                        onClick={handleCreateGame}
                    />
                </Col>
                <Col xs="12" sm="6" lg="5" className="d-flex p-0">
                    <ActionCard
                        title="Join Existing Game"
                        description="Join an Existing Game."
                        buttonText="Join Game"
                        icon="🧑‍🤝‍🧑"
                        colorClass="indigo"
                        onClick={handleJoinGame}
                    />
                </Col>
            </Row>

            <footer className="mt-5" style={{ color: COLORS.footerText }}>
                <Button
                    onClick={handleViewMatches}
                    className="p-0 border-0 bg-transparent text-white-50 d-flex align-items-center"
                    style={{
                        textDecoration: 'none',
                        cursor: 'pointer',
                        transition: 'color 0.3s',
                        color: COLORS.footerText
                    }}
                >
                    <span className="me-2" role="img" aria-label="play">▶️</span>
                    View My Ongoing Matches
                </Button>
            </footer>
        </Container>
    );
}

function ActionCard({ title, description, buttonText, icon, colorClass, onClick }) {
    const [isCardHovered, setIsCardHovered] = useState(false);
    const [isButtonHovered, setIsButtonHovered] = useState(false);

    const borderColor = customStyles.getBorderColor(colorClass);
    const bgColor = customStyles.getBgColor(colorClass);
    const hoverBgColor = customStyles.getHoverBgColor(colorClass);

    return (
        <Card
            className="flex-grow-1 border-2"
            style={{
                borderRadius: '1.5rem',
                maxWidth: '450px',
                width: '100%',
                backgroundColor: COLORS.cardBackground,
                border: `2px solid ${borderColor}`,
                boxShadow: customStyles.cardShadow,
                transition: 'transform 0.3s',
                transform: isCardHovered ? customStyles.hoverTransformScale : customStyles.baseTransformScale,
                cursor: 'pointer',
                height: '100%'
            }}
            onMouseEnter={() => setIsCardHovered(true)}
            onMouseLeave={() => setIsCardHovered(false)}
        >
            <CardBody className="d-flex flex-column align-items-center p-4">

                <div className="rounded-circle d-flex align-items-center justify-content-center mb-4"
                     style={{
                         width: '128px',
                         height: '128px',
                         backgroundColor: COLORS.iconBackground
                     }}
                >
                    <span style={{ fontSize: '4rem' }} role="img" aria-label={title}>
                        {icon}
                    </span>
                </div>

                <CardTitle tag="h2" className="fw-bold text-white mb-3 text-center" style={{ fontSize: '1.875rem' }}>
                    {title}
                </CardTitle>

                <CardText className="text-center mb-4 flex-grow-1" style={{ color: COLORS.lightGrayText, lineHeight: '1.6' }}>
                    {description}
                </CardText>

                <Button
                    onClick={onClick}
                    onMouseEnter={() => setIsButtonHovered(true)}
                    onMouseLeave={() => setIsButtonHovered(false)}
                    className="w-100 fw-bold text-white border-0"
                    style={{
                        padding: '1rem 1.5rem',
                        borderRadius: '0.75rem',
                        fontSize: '1.125rem',
                        transition: 'all 0.3s',
                        transform: isButtonHovered ? customStyles.hoverTransformScale : customStyles.baseTransformScale,
                        boxShadow: customStyles.buttonShadow,
                        backgroundColor: isButtonHovered ? hoverBgColor : bgColor,
                        cursor: 'pointer'
                    }}
                >
                    {buttonText}
                </Button>
            </CardBody>
        </Card>
    );
}
