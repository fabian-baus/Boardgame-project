import React, { useState } from 'react';
import { Container, Row, Col, Card, Button, Table, ProgressBar, Badge, OverlayTrigger, Tooltip } from 'react-bootstrap';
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
    efficiencyRating: 0, // Points per round
    nemesis: "None",
    favoriteColor: "None",
    closeCallRatio: 0,
    weeklyActivity: [] // [{week: "W1", played: 5, won: 2}, ...]
};

const DEFAULT_GLOBAL_STATS = {
    totalGamesPlayed: 0,
    activePlayers: 0,
    avgGameDurationMins: 0,
    mostPlayedCard: "Expand",
    mostContestedSector: "Tri-Prime",
    colorWinRates: [
        { color: "RED", winRate: 35 },
        { color: "BLUE", winRate: 30 },
        { color: "GREEN", winRate: 20 },
        { color: "YELLOW", winRate: 15 }
    ],
    topPlayers: [] // [{rank: 1, username: "PlayerOne", wins: 50, points: 200}, ...]
};

const user = tokenService.getUser();
const jwt = tokenService.getLocalAccessToken();

export default function StatisticsPage() {
    const [viewMode, setViewMode] = useState('personal'); // 'personal' or 'global'
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(true);

    // Fetch Personal Stats
    const [personalStats] = useFetchState(
        DEFAULT_PERSONAL_STATS,
        `/api/v1/statistics/${user.id}`,
        jwt,
        setMessage,
        setVisible
    );

    // Fetch Global Stats
    const [globalStats] = useFetchState(
        DEFAULT_GLOBAL_STATS,
        `/api/v1/statistics/global`,
        jwt,
        setMessage,
        setVisible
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
            {/* Header & Toggle */}
            <div className="d-flex flex-column align-items-center mb-5">
                <h2 className="fw-bold mb-4" style={{ color: COLORS.textPrimary }}>BATTLE RECORDS</h2>
                <ViewToggle currentMode={viewMode} setMode={setViewMode} />
            </div>

            {/* Main Content Area */}
            <Row className="justify-content-center">
                <Col xl={10}>
                    {viewMode === 'personal' ? (
                        <PersonalView stats={personalStats} />
                    ) : (
                        <GlobalView stats={globalStats} />
                    )}
                </Col>
            </Row>
        </Container>
    );
}

// --- Sub-Components ---

function PersonalView({ stats }) {
    return (
        <div className="animate__animated animate__fadeIn">
            {/* Top Row: Key Metrics */}
            <Row className="g-4 mb-4">
                <Col md={3}>
                    <StatCard title="Total Games" value={stats.totalGames} icon="🎮" />
                </Col>
                <Col md={3}>
                    <StatCard title="Win Rate" value={`${stats.winRate}%`} icon="🏆" color={COLORS.emerald} />
                </Col>
                <Col md={3}>
                    <StatCard title="Efficiency" value={`${stats.efficiencyRating} pts/rnd`} icon="⚡" subtitle="Avg Points per Round" />
                </Col>
                <Col md={3}>
                    <StatCard title="Playtime" value={`${stats.totalPlayTimeHours}h`} icon="⏳" subtitle={`Avg: ${stats.avgGameDurationMins}m`} />
                </Col>
            </Row>

            {/* Middle Row: Advanced Stats & Graph */}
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

function GlobalView({ stats }) {
    return (
        <div className="animate__animated animate__fadeIn">
            {/* Global Averages */}
            <Row className="g-4 mb-4">
                <Col md={3}>
                    <StatCard title="Games Played" value={stats.totalGamesPlayed} icon="🌍" />
                </Col>
                <Col md={3}>
                    <StatCard title="Active Players" value={stats.activePlayers} icon="👥" />
                </Col>
                <Col md={3}>
                    <StatCard title="Avg Duration" value={`${stats.avgGameDurationMins}m`} icon="⏱️" />
                </Col>
                <Col md={3}>
                    <StatCard title="Top Sector" value={stats.mostContestedSector} icon="🔥" subtitle="Most Contested" />
                </Col>
            </Row>

            <Row className="g-4">
                {/* Ranking Table */}
                <Col lg={8}>
                    <Card className="shadow-sm border-0 h-100" style={{ backgroundColor: COLORS.cardBackground }}>
                        <Card.Body>
                            <h5 style={{ color: COLORS.emerald, marginBottom: '1.5rem' }}>Galactic Leaderboard</h5>
                            <RankingTable players={stats.topPlayers || []} />
                        </Card.Body>
                    </Card>
                </Col>

                {/* Meta Game Stats */}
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
                                            variant="info" // You can create a custom variant via CSS or inline style the bar
                                        />
                                    </div>
                                ))}
                            </div>

                            <h6 className="text-muted text-uppercase small mt-5">Favorite Command</h6>
                            <div className="d-flex align-items-center mt-2 p-3 rounded" style={{backgroundColor: COLORS.inputBackground}}>
                                <span style={{fontSize:'1.5rem', marginRight:'1rem'}}>🃏</span>
                                <div>
                                    <div style={{color: 'white', fontWeight:'bold'}}>{stats.mostPlayedCard}</div>
                                    <div style={{color: COLORS.textMuted, fontSize:'0.8rem'}}>Most selected card</div>
                                </div>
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

function StatCard({ title, value, icon, subtitle, color, highlight }) {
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

function RankingTable({ players }) {
    return (
        <Table hover responsive borderless style={{ color: COLORS.textPrimary }}>
            <thead style={{ borderBottom: `1px solid ${COLORS.emerald}` }}>
            <tr>
                <th style={{color: COLORS.emerald}}>#</th>
                <th style={{color: COLORS.emerald}}>Player</th>
                <th className="text-end" style={{color: COLORS.emerald}}>Wins</th>
                <th className="text-end" style={{color: COLORS.emerald}}>Total Score</th>
            </tr>
            </thead>
            <tbody>
            {players.length > 0 ? players.map((p, idx) => (
                <tr key={idx} style={{ verticalAlign: 'middle' }}>
                    <td>
                        {idx + 1 === 1 ? '🥇' : idx + 1 === 2 ? '🥈' : idx + 1 === 3 ? '🥉' : idx + 1}
                    </td>
                    <td>
                        <div className="d-flex align-items-center">
                            <div style={{width:'30px', height:'30px', borderRadius:'50%', backgroundColor: COLORS.inputBackground, marginRight:'10px'}}></div>
                            {p.username}
                        </div>
                    </td>
                    <td className="text-end">{p.wins}</td>
                    <td className="text-end fw-bold">{p.points}</td>
                </tr>
            )) : (
                <tr><td colSpan="4" className="text-center py-4 text-muted">No ranking data available</td></tr>
            )}
            </tbody>
        </Table>
    );
}

function ActivityGraph({ data }) {
    const maxValue = Math.max(...(data.length ? data.map(d => Math.max(d.played, d.won)) : [10]), 5);

    if(!data || data.length === 0) {
        return <div className="text-center text-muted w-100 h-100 d-flex align-items-center justify-content-center">No recent activity</div>
    }

    return (
        <div className="w-100 d-flex align-items-end justify-content-between h-100" style={{ minHeight: '150px', paddingBottom:'20px' }}>
            {data.map((weekData, index) => (
                <div key={index} className="d-flex flex-column align-items-center justify-content-end h-100" style={{flex: 1}}>
                    <div className="d-flex align-items-end justify-content-center gap-1" style={{height: '100%', width: '100%'}}>
                        {/* Played Bar (Gray) */}
                        <OverlayTrigger placement="top" overlay={<Tooltip>Played: {weekData.played}</Tooltip>}>
                            <div style={{
                                width: '12px',
                                height: `${(weekData.played / maxValue) * 100}%`,
                                backgroundColor: COLORS.inputBackground,
                                borderRadius: '4px 4px 0 0',
                                transition: 'height 0.5s ease'
                            }} />
                        </OverlayTrigger>

                        {/* Won Bar (Emerald) */}
                        <OverlayTrigger placement="top" overlay={<Tooltip>Won: {weekData.won}</Tooltip>}>
                            <div style={{
                                width: '12px',
                                height: `${(weekData.won / maxValue) * 100}%`,
                                backgroundColor: COLORS.emerald,
                                borderRadius: '4px 4px 0 0',
                                transition: 'height 0.5s ease'
                            }} />
                        </OverlayTrigger>
                    </div>
                    <span style={{color: COLORS.textMuted, fontSize: '0.7rem', marginTop: '8px'}}>{weekData.week}</span>
                </div>
            ))}
        </div>
    )
}
