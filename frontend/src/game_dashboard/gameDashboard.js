import React from 'react';
import {useNavigate} from "react-router-dom";


export default function GameDashboard(){
    const navigate = useNavigate();

    function handleCreateGame() {
        console.log("Navigating to Create Game Form...");
        navigate('/game-lobby');
    }

    function handleJoinGame() {
        console.log("Navigating to Join Game/Lobby List...");
        navigate('/matches?status=waiting');
    }

    function handleViewMatches(e) {
        console.log("Navigating to Matches...");
        navigate('/matches?status=playing');
    }

    return (
        <div style={{
            minHeight: '100vh',
            backgroundColor: '#1a1d29',
            padding: '3rem 1rem',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            fontFamily: 'system-ui, -apple-system, sans-serif'
        }}>
            <header style={{ textAlign: 'center', marginBottom: '3rem' }}>
                <h1 style={{
                    fontSize: '3rem',
                    fontWeight: '900',
                    color: 'white',
                    marginBottom: '0.5rem'
                }}>
                    Chose your <span style={{ color: '#10b981' }}>Action</span>
                </h1>
            </header>

            <main style={{
                width: '100%',
                maxWidth: '1200px',
                display: 'flex',
                flexDirection: 'row',
                justifyContent: 'center',
                alignItems: 'stretch',
                gap: '2rem',
                flexWrap: 'wrap'
            }}>
                <ActionCard
                    title="Create New Game"
                    description="Start a new private or public game and invite your friends to play."
                    buttonText="Create Game"
                    icon="➕"
                    colorClass="emerald"
                    onClick={handleCreateGame}
                />
                <ActionCard
                    title="Join Existing Game"
                    description="Join an Existing Game."
                    buttonText="Join Game"
                    icon="🧑‍🤝‍🧑"
                    colorClass="indigo"
                    onClick={handleJoinGame}
                />
            </main>

            <footer style={{ marginTop: '3rem', color: '#6b7280' }}>
                <button
                    onClick={handleViewMatches}
                    style={{
                        background: 'none',
                        border: 'none',
                        color: 'inherit',
                        textDecoration: 'none',
                        display: 'flex',
                        alignItems: 'center',
                        cursor: 'pointer',
                        transition: 'color 0.3s'
                    }}
                >
                    <span style={{ marginRight: '0.5rem' }} role="img" aria-label="play">▶️</span>
                    View My Ongoing Matches
                </button>
            </footer>
        </div>
    );
}

function ActionCard({ title, description, buttonText, icon, colorClass, onClick }) {
    const borderColor = colorClass === 'emerald' ? '#10b981' : '#6366f1';
    const bgColor = colorClass === 'emerald' ? '#10b981' : '#6366f1';
    const hoverBgColor = colorClass === 'emerald' ? '#34d399' : '#818cf8';

    const [isHovered, setIsHovered] = React.useState(false);
    const [isButtonHovered, setIsButtonHovered] = React.useState(false);

    return (
        <div
            style={{
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                padding: '2rem',
                maxWidth: '450px',
                width: '100%',
                borderRadius: '1.5rem',
                boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.3)',
                transition: 'transform 0.3s',
                transform: isHovered ? 'scale(1.02)' : 'scale(1)',
                cursor: 'pointer',
                backgroundColor: '#2d3748',
                border: `2px solid ${borderColor}`
            }}
            onMouseEnter={() => setIsHovered(true)}
            onMouseLeave={() => setIsHovered(false)}
        >
            {/* Icon Container */}
            <div style={{
                width: '128px',
                height: '128px',
                borderRadius: '50%',
                backgroundColor: '#4a5568',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                marginBottom: '1.5rem'
            }}>
                <span style={{ fontSize: '4rem' }} role="img" aria-label={title}>
                    {icon}
                </span>
            </div>

            {/* Title & Description */}
            <h2 style={{
                fontSize: '1.875rem',
                fontWeight: '700',
                color: 'white',
                marginBottom: '1rem',
                textAlign: 'center'
            }}>
                {title}
            </h2>
            <p style={{
                color: '#d1d5db',
                textAlign: 'center',
                marginBottom: '2rem',
                flexGrow: 1,
                lineHeight: '1.6'
            }}>
                {description}
            </p>

            {/* Action Button */}
            <button
                onClick={onClick}
                onMouseEnter={() => setIsButtonHovered(true)}
                onMouseLeave={() => setIsButtonHovered(false)}
                style={{
                    width: '100%',
                    padding: '1rem 1.5rem',
                    borderRadius: '0.75rem',
                    fontSize: '1.125rem',
                    fontWeight: '700',
                    color: 'white',
                    transition: 'all 0.3s',
                    transform: isButtonHovered ? 'scale(1.02)' : 'scale(1)',
                    boxShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.3)',
                    backgroundColor: isButtonHovered ? hoverBgColor : bgColor,
                    border: 'none',
                    cursor: 'pointer'
                }}
            >
                {buttonText}
            </button>
        </div>
    );
}
