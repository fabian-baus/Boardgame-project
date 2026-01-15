import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, Container, Button, ListGroup, Alert } from 'react-bootstrap';
import gameInviteService from '../services/gameInvite.service';
import { COLORS } from '../static/StaticResources';

export default function GameInvitesPage() {
    const [invites, setInvites] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [toast, setToast] = useState({ show: false, message: '', type: '' });
    const navigate = useNavigate();

    useEffect(() => {
        loadInvites();
    }, []);

    const loadInvites = async () => {
        try {
            setLoading(true);
            const data = await gameInviteService.getMyInvites();
            setInvites(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const showToast = (message, type = 'success') => {
        setToast({ show: true, message, type });
        setTimeout(() => setToast({ show: false, message: '', type: '' }), 3000);
    };

    const handleAccept = async (inviteId, matchId) => {
        try {
            await gameInviteService.acceptInvite(inviteId);
            showToast("Invite accepted! Joining match...", 'success');
            setTimeout(() => navigate(`/game-lobby/${matchId}`), 1000);
        } catch (err) {
            showToast("Failed to accept invite: " + err.message, 'danger');
        }
    };

    const handleDecline = async (inviteId) => {
        try {
            await gameInviteService.declineInvite(inviteId);
            showToast("Invite declined", 'info');
            loadInvites();
        } catch (err) {
            showToast("Failed to decline invite: " + err.message, 'danger');
        }
    };

    if (loading) return (
        <Container fluid style={{ backgroundColor: COLORS.appBackground, minHeight: '100vh', padding: '3rem' }}>
            <p style={{ color: COLORS.lightGrayText }}>Loading...</p>
        </Container>
    );

    if (error) return (
        <Container fluid style={{ backgroundColor: COLORS.appBackground, minHeight: '100vh', padding: '3rem' }}>
            <p style={{ color: COLORS.danger }}>Error: {error}</p>
        </Container>
    );

    const pendingInvites = invites.filter(inv => inv.status === 'PENDING');

    return (
        <Container 
            fluid 
            className="d-flex justify-content-center align-items-center"
            style={{
                minHeight: '100vh',
                backgroundColor: COLORS.appBackground,
                padding: '3rem 1rem',
                position: 'relative',
            }}
        >
            {toast.show && (
                <Alert
                    color={toast.type}
                    style={{
                        position: 'fixed',
                        top: '20px',
                        right: '20px',
                        zIndex: 9999,
                        minWidth: '300px',
                        boxShadow: '0 4px 12px rgba(0, 0, 0, 0.3)',
                        backgroundColor: toast.type === 'success' ? COLORS.emerald : 
                                        toast.type === 'danger' ? COLORS.danger : COLORS.indigo,
                        color: 'white',
                        border: 'none',
                    }}
                >
                    {toast.message}
                </Alert>
            )}
            <Card
                className="shadow-lg"
                style={{
                    maxWidth: '800px',
                    width: '100%',
                    borderRadius: '1.5rem',
                    backgroundColor: COLORS.cardBackground,
                    border: `2px solid ${COLORS.emerald}`,
                }}
            >
                <Card.Body className="p-4">
                    <Card.Title
                        as="h3"
                        className="fw-bold text-center mb-4"
                        style={{ color: COLORS.emerald }}
                    >
                        Game Invites
                    </Card.Title>

                    {pendingInvites.length === 0 ? (
                        <p className="text-center" style={{ color: COLORS.lightGrayText }}>
                            No pending invites
                        </p>
                    ) : (
                        <ListGroup variant="flush" style={{ backgroundColor: COLORS.cardBackground }}>
                            {pendingInvites.map((invite) => (
                                <ListGroup.Item
                                    key={invite.id}
                                    className="border-0"
                                    style={{
                                        backgroundColor: COLORS.cardBackground,
                                        color: COLORS.lightGrayText,
                                        borderBottom: `1px solid ${COLORS.borderGray}`,
                                        padding: '1rem',
                                    }}
                                >
                                    <div className="d-flex justify-content-between align-items-center">
                                        <div>
                                            <strong style={{ color: COLORS.emerald }}>
                                                {invite.senderUsername}
                                            </strong>
                                            {' '}invited you to match:{' '}
                                            <strong>{invite.matchName}</strong>
                                            <div style={{ fontSize: '0.875rem', color: COLORS.lightGrayText, marginTop: '0.25rem' }}>
                                                {new Date(invite.createdAt).toLocaleString()}
                                            </div>
                                        </div>
                                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                                            <Button
                                                variant="success"
                                                size="sm"
                                                onClick={() => handleAccept(invite.id, invite.matchId)}
                                                style={{
                                                    backgroundColor: COLORS.emerald,
                                                    borderColor: COLORS.emerald,
                                                }}
                                            >
                                                Accept
                                            </Button>
                                            <Button
                                                variant="danger"
                                                size="sm"
                                                onClick={() => handleDecline(invite.id)}
                                                style={{
                                                    backgroundColor: COLORS.danger,
                                                    borderColor: COLORS.danger,
                                                }}
                                            >
                                                Decline
                                            </Button>
                                        </div>
                                    </div>
                                </ListGroup.Item>
                            ))}
                        </ListGroup>
                    )}

                    {invites.filter(inv => inv.status !== 'PENDING').length > 0 && (
                        <>
                            <h5 className="mt-4 mb-3" style={{ color: COLORS.emerald }}>
                                Past Invites
                            </h5>
                            <ListGroup variant="flush" style={{ backgroundColor: COLORS.cardBackground }}>
                                {invites.filter(inv => inv.status !== 'PENDING').map((invite) => (
                                    <ListGroup.Item
                                        key={invite.id}
                                        className="border-0"
                                        style={{
                                            backgroundColor: COLORS.cardBackground,
                                            color: COLORS.lightGrayText,
                                            borderBottom: `1px solid ${COLORS.borderGray}`,
                                            padding: '0.75rem',
                                            opacity: 0.7,
                                        }}
                                    >
                                        <strong>{invite.senderUsername}</strong> → {invite.matchName}
                                        <span style={{ marginLeft: '1rem', fontStyle: 'italic' }}>
                                            ({invite.status})
                                        </span>
                                    </ListGroup.Item>
                                ))}
                            </ListGroup>
                        </>
                    )}
                </Card.Body>
            </Card>
        </Container>
    );
}
