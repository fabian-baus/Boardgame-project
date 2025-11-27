import React from "react";
import { Card, ListGroup, Button } from "react-bootstrap";
import tokenService from "../services/token.service";

const COLORS = {
    cardBackground: '#2d3748',
    emerald: '#10b981',
    lightGrayText: '#d1d5db',
    borderGray: '#374151',
    danger: '#ef4444',
    dangerHover: '#dc2626',
};

const jwt = tokenService.getLocalAccessToken();
const user = tokenService.getUser();

export default function FriendsList({ friends }) {


    const handleRemoveFriend = async (friendId) => {
        try {
            await fetch(`/api/v1/friends/remove?userId=${user.id}&friendId=${friendId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${jwt}`,
                },
            });
            window.location.reload();
        // } catch (error) {
        //     console.error("Error removing friend:", error);
        // }
        }catch (error) {
            const backendMessage = error.response?.data || "Unexpected error.";
            console.error("Error removing friend:", backendMessage);
        }
    };

    return (
        <Card
            className="border-0 shadow-sm"
            style={{
                backgroundColor: COLORS.cardBackground,
                borderRadius: '1rem',
                color: COLORS.lightGrayText,
            }}
        >
            <Card.Body>
                {friends.length === 0 ? (
                    <p
                        className="m-0"
                        style={{ color: COLORS.lightGrayText }}
                    >
                        Feeling lonely? Find some friends...
                    </p>
                ) : (
                    <ListGroup variant="flush" style={{ backgroundColor: COLORS.cardBackground }}>
                        {friends.map((friend) => (
                            <ListGroup.Item
                                key={friend.id}
                                className="d-flex justify-content-between align-items-center border-0"
                                style={{
                                    backgroundColor: COLORS.cardBackground,
                                    color: COLORS.lightGrayText,
                                    borderBottom: `1px solid ${COLORS.borderGray}`,
                                }}
                            >
                                <span>{friend.username}</span>

                                <Button
                                    variant="outline-danger"
                                    className="fw-bold"
                                    onClick={() => handleRemoveFriend(friend.id)}
                                    style={{
                                        display: "flex",
                                        alignItems: "center",
                                        justifyContent: "center",
                                        padding: "0.25rem 0.5rem",
                                        borderColor: COLORS.danger,
                                        color: COLORS.danger,
                                        backgroundColor: "transparent",
                                    }}
                                    onMouseOver={(e) => {
                                        e.currentTarget.style.backgroundColor = COLORS.dangerHover;
                                        e.currentTarget.style.color = "#fff";
                                    }}
                                    onMouseOut={(e) => {
                                        e.currentTarget.style.backgroundColor = "transparent";
                                        e.currentTarget.style.color = COLORS.danger;
                                    }}
                                >Remove
                                </Button>
                            </ListGroup.Item>
                        ))}
                    </ListGroup>
                )}
            </Card.Body>
        </Card>
    );
}