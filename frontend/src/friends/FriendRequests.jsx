import React, { useEffect, useState } from "react";
import api from "../services/api";
import useFetchState from "../util/useFetchState";
import tokenService from "../services/token.service";
import { Card, ListGroup, Button, Spinner } from "react-bootstrap";

//                 <FriendRequests friendRequests={friendRequests} setFriendRequests={setFriendRequests} jwt={jwt} setMessage={setMessage} setVisible={setVisible} />

const COLORS = {
    cardBackground: '#2d3748',
    emerald: '#10b981',
    lightGrayText: '#d1d5db',
    iconBackground: '#4a5568',
};

export default function FriendRequests({jwt, setMessage, setVisible }) {
    const [loading, setLoading] = useState(false);

    const userId = tokenService.getUser().id;
    const [pendingRequests, setPendingRequests] = useFetchState(
        [],
        `/api/v1/friends/pending?userId=${userId}`,
        jwt,
        setMessage,
        setVisible
    );

    const fetchPendingRequests = async () => {
        setLoading(true);
        try {
            const response = await api.get(`/friends/pending?userId=${userId}`, {
                headers: { Authorization: `Bearer ${jwt}` },
            });
        } catch (error) {
            console.error("Error fetching pending requests:", error);
            setMessage("Error fetching pending requests.");
            setVisible(true);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchPendingRequests();
    }, []);

    const handleAccept = async (requestId) => {
        try {
            await api.post(
                `/friends/accept?requestId=${requestId}`,
                { requestId },
                { headers: { Authorization: `Bearer ${jwt}` } }
            );
            setMessage("Friend request accepted!");
            setVisible(true);
            fetchPendingRequests();
        } catch (error) {
            console.error("Error accepting friend request:", error);
            setMessage("Error accepting friend request.");
            setVisible(true);
        }
    };

    const handleDecline = async (requestId) => {
        try {
            await api.post(
                `/friends/decline?requestId=${requestId}`,
                { requestId },
                { headers: { Authorization: `Bearer ${jwt}` } }
            );
            setMessage("Friend request declined.");
            setVisible(true);
            fetchPendingRequests();
        } catch (error) {
            console.error("Error declining friend request:", error);
            setMessage("Error declining friend request.");
            setVisible(true);
        }
    };

return (
        <Card
            className="border-0 shadow-sm p-3"
            style={{
                backgroundColor: COLORS.cardBackground,
                borderRadius: '1rem',
                color: COLORS.lightGrayText,
            }}
        >
            <Card.Title
                as="h5"
                className="fw-bold mb-3"
                style={{ color: COLORS.emerald }}
            >
                Pending Friend Requests
            </Card.Title>

            {loading ? (
                <div className="d-flex justify-content-center align-items-center py-4">
                    <Spinner animation="border" variant="success" />
                </div>
            ) : pendingRequests.length === 0 ? (
                <Card.Text className="text-center" style={{ color: COLORS.lightGrayText }}>
                    No pending friend requests.
                </Card.Text>
            ) : (
                <ListGroup variant="flush" style={{ backgroundColor: COLORS.cardBackground }}>
                    {pendingRequests.map((request) => (
                        <ListGroup.Item
                            key={request.id}
                            className="d-flex justify-content-between align-items-center border-0"
                            style={{
                                backgroundColor: COLORS.cardBackground,
                                color: COLORS.lightGrayText,
                                borderBottom: `1px solid ${COLORS.iconBackground}`,
                            }}
                        >
                            <span>{request.senderUsername}</span>
                            <div className="d-flex gap-2">
                                {/* ✅ Emerald accept button */}
                                <Button
                                    variant="success"
                                    size="sm"
                                    onClick={() => handleAccept(request.id)}
                                    className="fw-bold"
                                    style={{
                                        backgroundColor: COLORS.emerald,
                                        borderColor: COLORS.emerald,
                                    }}
                                >
                                    Accept
                                </Button>

                                <Button
                                    variant="secondary"
                                    size="sm"
                                    onClick={() => handleDecline(request.id)}
                                    className="fw-bold"
                                    style={{
                                        backgroundColor: COLORS.iconBackground,
                                        borderColor: COLORS.lightGrayText,
                                        color: COLORS.lightGrayText,
                                    }}
                                >
                                    Decline
                                </Button>
                            </div>
                        </ListGroup.Item>
                    ))}
                </ListGroup>
            )}
        </Card>
    );
}