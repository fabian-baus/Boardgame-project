import React, { useState } from 'react';
import { Container, Row, Col, Button, Card, ProgressBar, OverlayTrigger, Tooltip, Badge } from 'react-bootstrap';
import { COLORS } from "../static/StaticResources";
import tokenService from "../services/token.service";
import useFetchState from "../util/useFetchState";

// --- Mock Data / Defaults ---
const DEFAULT_PERSONAL_STATS = {
    totalGames: 0,
    totalWins: 0,
    winRate: 0,
    totalPlayTimeHours: 0,
    avgGameDurationMins: 0,
    fastestWinMins: 0,
    highestScore: 0,
    efficiencyRating: 0,
    nemesis: "None",
    favoriteColor: "None",
    closeCallRatio: 0,
    weeklyActivity: []
};

const DEFAULT_GLOBAL_STATS = {
    totalGamesPlayed: 0,
    activePlayers: 0,
    avgGameDurationMins: 0,
    mostContestedSector: "Tri-Prime",
    colorWinRates: [
        { color: "RED", winRate: 35 },
        { color: "BLUE", winRate: 30 },
        { color: "GREEN", winRate: 20 },
        { color: "YELLOW", winRate: 15 }
    ],
    topPlayers: []
};

const user = tokenService.getUser();
const jwt = tokenService.getLocalAccessToken();

export default function StatisticsPage() {
    const [viewMode, setViewMode] = useState('personal');
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(true);

    const [globalPage, setGlobalPage] = useState(0);

    const [personalStats] = useFetchState(
        DEFAULT_PERSONAL_STATS,
        `/api/v1/statistics/${user.id}`,
        jwt,
        setMessage,
        setVisible
    );

    const [globalStats] = useFetchState(
        DEFAULT_GLOBAL_STATS,
        `/api/v1/statistics/global?page=${globalPage}`,
        jwt,
        setMessage,
        setVisible,
        globalPage.toString()
    );

    return (
        <Container fluid
                   style={{
                       minHeight: '100vh',
                       backgroundColor: COLORS.appBackground,
                       padding: '2rem',
                       fontFamily: 'system-ui, -apple-system, sans-serif'
                   }}
        >
            <div className="d-flex flex-column align-items-center mb-5">
                <h2 className="fw-bold mb-4" style={{ color: COLORS.textPrimary }}>BATTLE RECORDS</h2>
                <ViewToggle currentMode={viewMode} setMode={setViewMode} />
            </div>

            <Row className="justify-content-center">
                <Col xl={10}>
                    {viewMode === 'personal' ? (
                        <PersonalView stats={personalStats} />
                    ) : (
                        <GlobalView
                            stats={globalStats}
                            page={globalPage}
                            setPage={setGlobalPage}
                        />
                    )}
                </Col>
            </Row>
        </Container>
    );
}

function PersonalView({ stats }) {
    return (
        <div className="animate__animated animate__fadeIn">
            <Row className="g-4 mb-4">
                <Col md={3}>
                    <StatCard title="Total Games" value={stats.totalGames} icon="🎮" />
                </Col>
                <Col md={3}>
                    <StatCard title="Win Rate" value={`${stats.winRate}%`} icon="🏆" color={COLORS.emerald} />
                </Col>
                <Col md={3}>
                    {/* UPDATED LABEL: pts/game */}
                    <StatCard title="Efficiency" value={`${stats.efficiencyRating}`} icon="⚡" subtitle="Avg Points per Game" />
                </Col>
                <Col md={3}>
                    <StatCard title="Playtime" value={`${stats.totalPlayTimeHours}h`} icon="⏳" subtitle={`Avg: ${stats.avgGameDurationMins}m`} />
                </Col>
            </Row>

            <Row className="g-4">
                <Col lg={4}>
                    <Card className="h-100 shadow-sm border-0" style={{ backgroundColor: COLORS.cardBackground }}>
                        <Card.Body>
                            <h5 style={{ color: COLORS.emerald, marginBottom: '1.5rem' }}>Combat Profile</h5>
                            <ul className="list-unstyled">
                                <DetailRow label="Nemesis" value={stats.nemesis} highlight />
                                <DetailRow label="Best Color" value={stats.favoriteColor} />
                                <DetailRow label="Highest Score" value={stats.highestScore} />
                                <DetailRow label="Fastest Win" value={`${stats.fastestWinMins} min`} />
                                <DetailRow label="Close Calls" value={`${stats.closeCallRatio}%`} subtitle="Wins < 5 pts diff" />
                            </ul>
                        </Card.Body>
                    </Card>
                </Col>
                <Col lg={8}>
                    <Card className="h-100 shadow-sm border-0" style={{ backgroundColor: COLORS.cardBackground }}>
                        <Card.Body className="d-flex flex-column">
                            <h5 style={{ color: COLORS.emerald, marginBottom: '1.5rem' }}>Weekly Performance</h5>
                            <div className="flex-grow-1 d-flex align-items-end">
                                <ActivityGraph data={stats.weeklyActivity || []} />
                            </div>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </div>
    );
}

function GlobalView({ stats, page, setPage }) {
    return (
        <div className="animate__animated animate__fadeIn">
            {/* ... (Keep the top 3 cards Row exactly as is) ... */}
            <Row className="g-4 mb-4">
                <Col md={4}>
                    <StatCard title="Games Played" value={stats.totalGamesPlayed} icon="🌍" />
                </Col>
                <Col md={4}>
                    <StatCard title="Active Players" value={stats.activePlayers} icon="👥" />
                </Col>
                <Col md={4}>
                    <StatCard title="Avg Duration" value={`${stats.avgGameDurationMins}m`} icon="⏱️" />
                </Col>
            </Row>

            <Row className="g-4">
                <Col lg={8}>
                    <Card className="shadow-sm border-0 h-100" style={{ backgroundColor: COLORS.cardBackground }}>
                        <Card.Body>
                            <h5 style={{ color: COLORS.emerald, marginBottom: '1.5rem' }}>Galactic Leaderboard</h5>

                            <RankingTable
                                players={stats.topPlayers || []}
                                currentPage={page}
                            />

                            {/* PAGINATION CONTROLS */}
                            <div className="d-flex justify-content-between align-items-center mt-4 pt-3 border-top border-secondary">
                                <Button
                                    variant="outline-light"
                                    size="sm"
                                    onClick={() => setPage(Math.max(0, page - 1))}
                                    disabled={page === 0}
                                    style={{ borderColor: COLORS.emerald, color: page === 0 ? 'grey' : COLORS.emerald }}
                                >
                                    &laquo; Previous
                                </Button>
                                <span className="text-muted small">
                                    Page {page + 1} of {stats.totalPages || 1}
                                </span>
                                <Button
                                    variant="outline-light"
                                    size="sm"
                                    onClick={() => setPage(page + 1)}
                                    disabled={page >= (stats.totalPages - 1)}
                                    style={{ borderColor: COLORS.emerald, color: page >= (stats.totalPages - 1) ? 'grey' : COLORS.emerald }}
                                >
                                    Next &raquo;
                                </Button>
                            </div>
                        </Card.Body>
                    </Card>
                </Col>

                {/* ... (Keep 'The Meta' Col exactly as is) ... */}
                <Col lg={4}>
                    <Card className="shadow-sm border-0 h-100" style={{ backgroundColor: COLORS.cardBackground }}>
                        <Card.Body>
                            <h5 style={{ color: COLORS.emerald, marginBottom: '1.5rem' }}>The Meta</h5>
                            <h6 className="text-muted text-uppercase small mt-4">Color Superstition (Win Rate)</h6>
                            <div className="mt-3">
                                {stats.colorWinRates && stats.colorWinRates.map((c, idx) => (
                                    <div key={idx} className="mb-3">
                                        <div className="d-flex justify-content-between mb-1">
                                            <span style={{color: 'white', fontSize:'0.9rem'}}>{c.color}</span>
                                            <span style={{color: COLORS.emerald}}>{c.winRate}%</span>
                                        </div>
                                        <ProgressBar
                                            now={c.winRate}
                                            style={{backgroundColor: COLORS.inputBackground, height:'6px'}}
                                            variant="info"
                                        />
                                    </div>
                                ))}
                            </div>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </div>
    );
}

// --- Reusable UI Components ---

function ViewToggle({ currentMode, setMode }) {
    return (
        <div style={{
            backgroundColor: COLORS.cardBackground,
            padding: '5px',
            borderRadius: '50px',
            border: `1px solid ${COLORS.emerald}`,
            display: 'flex',
            position: 'relative',
            width: '300px'
        }}>
            <div
                onClick={() => setMode('personal')}
                style={{
                    flex: 1,
                    textAlign: 'center',
                    padding: '8px 0',
                    cursor: 'pointer',
                    borderRadius: '50px',
                    backgroundColor: currentMode === 'personal' ? COLORS.emerald : 'transparent',
                    color: currentMode === 'personal' ? COLORS.appBackground : COLORS.emerald,
                    fontWeight: 'bold',
                    transition: 'all 0.3s ease'
                }}
            >
                Personal
            </div>
            <div
                onClick={() => setMode('global')}
                style={{
                    flex: 1,
                    textAlign: 'center',
                    padding: '8px 0',
                    cursor: 'pointer',
                    borderRadius: '50px',
                    backgroundColor: currentMode === 'global' ? COLORS.emerald : 'transparent',
                    color: currentMode === 'global' ? COLORS.appBackground : COLORS.emerald,
                    fontWeight: 'bold',
                    transition: 'all 0.3s ease'
                }}
            >
                Global
            </div>
        </div>
    );
}

function StatCard({ title, value, icon, subtitle, color }) {
    return (
        <Card className="border-0 shadow-sm h-100" style={{ backgroundColor: COLORS.cardBackground }}>
            <Card.Body className="d-flex flex-column align-items-center justify-content-center text-center p-4">
                <div style={{ fontSize: '2rem', marginBottom: '0.5rem', opacity: 0.8 }}>{icon}</div>
                <h6 style={{ color: COLORS.lightGrayText, textTransform: 'uppercase', fontSize: '0.75rem', letterSpacing: '1px' }}>{title}</h6>
                <h2 style={{ color: color || 'white', fontWeight: 'bold', margin: '0.5rem 0' }}>{value}</h2>
                {subtitle && <small style={{ color: COLORS.textMuted }}>{subtitle}</small>}
            </Card.Body>
        </Card>
    );
}

function DetailRow({ label, value, subtitle, highlight }) {
    return (
        <li className="d-flex justify-content-between align-items-center mb-3 pb-2" style={{ borderBottom: `1px solid ${COLORS.inputBackground}` }}>
            <div>
                <span style={{ color: COLORS.textPrimary }}>{label}</span>
                {subtitle && <div style={{ fontSize: '0.75rem', color: COLORS.textMuted }}>{subtitle}</div>}
            </div>
            <span style={{
                color: highlight ? COLORS.emerald : 'white',
                fontWeight: highlight ? 'bold' : 'normal',
                fontSize: '1.1rem'
            }}>
                {value}
            </span>
        </li>
    );
}

function RankingTable({ players, currentPage }) {
    if (!players || players.length === 0) {
        return <div className="text-center py-5 text-muted">No ranking data available yet.</div>;
    }

    return (
        <div className="d-flex flex-column gap-3">
            {players.map((p, idx) => {
                // Calculate absolute rank based on page number
                // Page 0, Idx 0 = Rank 1
                // Page 1, Idx 0 = Rank 6 (if size 5)
                const rank = (currentPage * 5) + idx + 1;

                let bgStyle = COLORS.inputBackground;
                let rankIcon = <span style={{color: COLORS.textMuted, fontWeight:'bold'}}>#{rank}</span>;
                let borderStyle = 'none';

                // Top 3 Styling (Only applies on Page 0)
                if (rank === 1) {
                    bgStyle = 'linear-gradient(90deg, rgba(255,215,0,0.1) 0%, rgba(29,36,52,1) 100%)';
                    rankIcon = <span style={{fontSize:'1.5rem'}}>🥇</span>;
                    borderStyle = '1px solid rgba(255,215,0,0.3)';
                } else if (rank === 2) {
                    bgStyle = 'linear-gradient(90deg, rgba(192,192,192,0.1) 0%, rgba(29,36,52,1) 100%)';
                    rankIcon = <span style={{fontSize:'1.5rem'}}>🥈</span>;
                    borderStyle = '1px solid rgba(192,192,192,0.3)';
                } else if (rank === 3) {
                    bgStyle = 'linear-gradient(90deg, rgba(205,127,50,0.1) 0%, rgba(29,36,52,1) 100%)';
                    rankIcon = <span style={{fontSize:'1.5rem'}}>🥉</span>;
                    borderStyle = '1px solid rgba(205,127,50,0.3)';
                }

                return (
                    <div key={idx}
                         className="d-flex align-items-center px-4 py-3 rounded shadow-sm"
                         style={{
                             background: bgStyle,
                             border: borderStyle,
                             transition: 'transform 0.2s',
                             cursor: 'default'
                         }}
                    >
                        {/* Rank */}
                        <div style={{ width: '50px', textAlign: 'center' }}>
                            {rankIcon}
                        </div>

                        {/* Player Info */}
                        <div className="d-flex align-items-center flex-grow-1 ms-3">
                            <div className="rounded-circle d-flex align-items-center justify-content-center"
                                 style={{
                                     width: '40px',
                                     height: '40px',
                                     backgroundColor: COLORS.cardBackground,
                                     border: `1px solid ${COLORS.emerald}`,
                                     marginRight: '15px',
                                     color: COLORS.emerald,
                                     fontWeight: 'bold'
                                 }}>
                                {p.username ? p.username.substring(0,2).toUpperCase() : "??"}
                            </div>
                            <div>
                                <h6 className="m-0 text-white fw-bold">{p.username}</h6>
                                {rank <= 3 && <Badge bg="warning" text="dark" style={{fontSize:'0.6rem'}}>TOP RATED</Badge>}
                            </div>
                        </div>

                        {/* Stats */}
                        <div className="d-flex gap-4 text-end">
                            <div>
                                <div style={{ fontSize: '0.75rem', color: COLORS.textMuted }}>WINS</div>
                                <div className="text-white fw-bold">{p.wins}</div>
                            </div>
                            <div style={{minWidth: '60px'}}>
                                <div style={{ fontSize: '0.75rem', color: COLORS.textMuted }}>SCORE</div>
                                <div style={{ color: COLORS.emerald, fontWeight: '900', fontSize:'1.1rem' }}>{p.points}</div>
                            </div>
                        </div>
                    </div>
                );
            })}
        </div>
    );
}

function ActivityGraph({ data }) {
    // 1. Safety check for empty data
    if (!data || data.length === 0) {
        return (
            <div className="text-center text-muted w-100 h-100 d-flex align-items-center justify-content-center">
                No recent activity
            </div>
        );
    }

    // 2. Configuration for the SVG
    const height = 150;
    const width = 500; // Internal resolution for the SVG
    const paddingX = 20;
    const paddingY = 20;

    // 3. Calculate max value to scale the Y-axis (min 5 to avoid flat lines on low data)
    // Note: Handling both 'matches/wins' (API DTO) and 'played/won' (Local Prop) naming conventions
    const safeData = data.map(d => ({
        week: d.week || d.weeksAgo, // Handle label
        played: d.played !== undefined ? d.played : (d.matches || 0),
        won: d.won !== undefined ? d.won : (d.wins || 0)
    }));

    const maxValue = Math.max(...safeData.map(d => Math.max(d.played, d.won)), 5);

    // 4. Helper functions to map data values to SVG coordinates
    const getX = (index) => {
        // Distribute points evenly across the width
        const availableWidth = width - (paddingX * 2);
        const step = safeData.length > 1 ? availableWidth / (safeData.length - 1) : availableWidth / 2;
        return paddingX + (index * step);
    };

    const getY = (value) => {
        // Map value 0->max to height->0 (SVG Y is top-down)
        const availableHeight = height - (paddingY * 2);
        return (height - paddingY) - ((value / maxValue) * availableHeight);
    };

    // 5. Generate Path Strings (Polyline points)
    const playedPoints = safeData.map((d, i) => `${getX(i)},${getY(d.played)}`).join(' ');
    const wonPoints = safeData.map((d, i) => `${getX(i)},${getY(d.won)}`).join(' ');

    return (
        <div className="w-100 h-100 d-flex flex-column">
            {/* --- LEGEND --- */}
            <div className="d-flex justify-content-end gap-3 mb-2" style={{ fontSize: '0.8rem' }}>
                <div className="d-flex align-items-center">
                    <div style={{ width: '10px', height: '10px', borderRadius: '50%', backgroundColor: COLORS.textMuted, marginRight: '6px' }}></div>
                    <span style={{ color: COLORS.textMuted }}>Played</span>
                </div>
                <div className="d-flex align-items-center">
                    <div style={{ width: '10px', height: '10px', borderRadius: '50%', backgroundColor: COLORS.emerald, marginRight: '6px' }}></div>
                    <span style={{ color: COLORS.emerald, fontWeight: 'bold' }}>Won</span>
                </div>
            </div>

            {/* --- GRAPH --- */}
            <div className="flex-grow-1" style={{ position: 'relative' }}>
                <svg viewBox={`0 0 ${width} ${height}`} style={{ width: '100%', height: '100%', overflow: 'visible' }}>

                    {/* Background Grid Lines (Optional, adds readability) */}
                    {[0, 0.25, 0.5, 0.75, 1].map((t, i) => (
                        <line
                            key={i}
                            x1={paddingX}
                            y1={getY(maxValue * t)}
                            x2={width - paddingX}
                            y2={getY(maxValue * t)}
                            stroke={COLORS.inputBackground}
                            strokeWidth="1"
                            strokeDasharray="4"
                        />
                    ))}

                    {/* Line: Played (Grey/Muted) */}
                    <polyline
                        points={playedPoints}
                        fill="none"
                        stroke={COLORS.textMuted}
                        strokeWidth="2"
                        strokeOpacity="0.5"
                    />

                    {/* Line: Won (Emerald) */}
                    <polyline
                        points={wonPoints}
                        fill="none"
                        stroke={COLORS.emerald}
                        strokeWidth="3"
                    />

                    {/* Dots & Tooltips */}
                    {safeData.map((d, index) => {
                        const x = getX(index);
                        const yPlayed = getY(d.played);
                        const yWon = getY(d.won);

                        return (
                            <g key={index}>
                                {/* Played Dot */}
                                <OverlayTrigger
                                    placement="top"
                                    overlay={<Tooltip>Week {d.week}: Played {d.played}</Tooltip>}
                                >
                                    <circle
                                        cx={x}
                                        cy={yPlayed}
                                        r="4"
                                        fill={COLORS.cardBackground}
                                        stroke={COLORS.textMuted}
                                        strokeWidth="2"
                                        style={{ cursor: 'pointer', transition: 'r 0.2s' }}
                                    />
                                </OverlayTrigger>

                                {/* Won Dot */}
                                <OverlayTrigger
                                    placement="top"
                                    overlay={<Tooltip>Week {d.week}: Won {d.won}</Tooltip>}
                                >
                                    <circle
                                        cx={x}
                                        cy={yWon}
                                        r="4"
                                        fill={COLORS.emerald}
                                        stroke={COLORS.appBackground}
                                        strokeWidth="2"
                                        style={{ cursor: 'pointer' }}
                                    />
                                </OverlayTrigger>

                                {/* X-Axis Labels */}
                                <text
                                    x={x}
                                    y={height}
                                    fill={COLORS.textMuted}
                                    fontSize="12"
                                    textAnchor="middle"
                                    style={{ userSelect: 'none' }}
                                >
                                    {d.week ? (d.week.startsWith('W') ? d.week : `W${d.week}`) : index}
                                </text>
                            </g>
                        );
                    })}
                </svg>
            </div>
        </div>
    );
}
