import React, { useState } from 'react';
import { useNavigate } from "react-router-dom";
import { Container, Row, Col, Card, CardBody, CardTitle, CardText, Button } from 'reactstrap';
import { PlusCircleIcon, UserGroupIcon, PlayIcon } from '@heroicons/react/24/outline';
import {COLORS} from "../../static/StaticResources";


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
                <h1 className="fw-bolder mb-2" style={{ 
                    fontSize: '2.5rem', 
                    fontWeight: '700',
                    color: COLORS.textPrimary,
                    fontFamily: 'var(--font-heading)'
                }}>
                    Choose Your <span style={{ color: COLORS.emerald }}>Action</span>
                </h1>
            </header>

            <Row className="justify-content-center w-100" style={{ maxWidth: '1200px', gap: '2rem' }}>
                <Col xs="12" sm="6" lg="5" className="d-flex p-0">
                    <ActionCard
                        title="Create New Game"
                        description="Start a new private or public game and invite your friends to play."
                        buttonText="Create Game"
                        IconComponent={PlusCircleIcon}
                        colorClass="emerald"
                        onClick={handleCreateGame}
                    />
                </Col>
                <Col xs="12" sm="6" lg="5" className="d-flex p-0">
                    <ActionCard
                        title="Join Existing Game"
                        description="Join an existing game and compete with other players."
                        buttonText="Join Game"
                        IconComponent={UserGroupIcon}
                        colorClass="indigo"
                        onClick={handleJoinGame}
                    />
                </Col>
            </Row>

            <footer className="mt-5" style={{ color: COLORS.footerText }}>
                <Button
                    onClick={handleViewMatches}
                    className="p-0 border-0 bg-transparent d-flex align-items-center gap-2"
                    style={{
                        textDecoration: 'none',
                        cursor: 'pointer',
                        transition: 'color 0.3s',
                        color: COLORS.textSecondary || COLORS.lightGrayText,
                        fontFamily: 'var(--font-body)'
                    }}
                >
                    <PlayIcon style={{ width: '20px', height: '20px' }} />
                    View My Ongoing Matches
                </Button>
            </footer>
        </Container>
    );
}

function ActionCard({ title, description, buttonText, IconComponent, colorClass, onClick }) {
    const [isCardHovered, setIsCardHovered] = useState(false);
    const [isButtonHovered, setIsButtonHovered] = useState(false);

    const borderColor = customStyles.getBorderColor(colorClass);
    const bgColor = customStyles.getBgColor(colorClass);
    const hoverBgColor = customStyles.getHoverBgColor(colorClass);

    return (
        <Card
            className="flex-grow-1 border-2"
            style={{
                borderRadius: '1rem',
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
                         width: '96px',
                         height: '96px',
                         backgroundColor: COLORS.iconBackground,
                         border: `2px solid ${borderColor}`
                     }}
                >
                    {IconComponent && (
                        <IconComponent 
                            style={{ 
                                width: '48px', 
                                height: '48px',
                                color: borderColor,
                                strokeWidth: 2
                            }} 
                        />
                    )}
                </div>

                <CardTitle 
                    tag="h2" 
                    className="fw-bold mb-3 text-center" 
                    style={{ 
                        fontSize: '1.5rem',
                        color: COLORS.textPrimary,
                        fontFamily: 'var(--font-heading)',
                        textTransform: 'uppercase',
                        letterSpacing: '0.05em'
                    }}
                >
                    {title}
                </CardTitle>

                <CardText 
                    className="text-center mb-4 flex-grow-1" 
                    style={{ 
                        color: COLORS.lightGrayText, 
                        lineHeight: '1.6',
                        fontFamily: 'var(--font-body)'
                    }}
                >
                    {description}
                </CardText>

                <Button
                    onClick={onClick}
                    onMouseEnter={() => setIsButtonHovered(true)}
                    onMouseLeave={() => setIsButtonHovered(false)}
                    className="w-100 fw-bold border-0"
                    style={{
                        padding: '0.875rem 1.5rem',
                        borderRadius: '0.5rem',
                        fontSize: '1rem',
                        transition: 'all 0.3s',
                        transform: isButtonHovered ? customStyles.hoverTransformScale : customStyles.baseTransformScale,
                        boxShadow: customStyles.buttonShadow,
                        backgroundColor: isButtonHovered ? hoverBgColor : bgColor,
                        color: '#0a0e27',
                        cursor: 'pointer',
                        fontFamily: 'var(--font-body)',
                        fontWeight: '600',
                        letterSpacing: '0.025em'
                    }}
                >
                    {buttonText}
                </Button>
            </CardBody>
        </Card>
    );
}
