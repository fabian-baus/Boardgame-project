import React, { useState } from "react";
import { Card, Button, Form, InputGroup, Spinner, ListGroup } from "react-bootstrap";
import api from "../services/api";
import tokenService from "../services/token.service";
import { COLORS } from "../static/StaticResources";

export default function SearchFriends({ setReceiverId, setMessage, setVisible, jwt }) {
    const [searchTerm, setSearchTerm] = useState("");
    const [results, setResults] = useState([]);
    const [loading, setLoading] = useState(false);

    const senderId = tokenService.getUser().id;

    const handleSearch = async (e) => {
        e.preventDefault();
        if (!searchTerm.trim()) return;
        setLoading(true);
        try {
            const response = await api.get(`/users/search?username=${searchTerm}`, {
                headers: { Authorization: `Bearer ${jwt}` },
            });
            setResults(response.data.slice(0, 5)); // limit to first 5 results
        } catch (error) {
            console.error("Error searching friends: ", error.response.data);
            setMessage("Error searching friends: " + error.response.data);
            setVisible(true);
        } finally {
            setLoading(false);
        }
    };

    const handleSelectUser = (userId) => {
        setReceiverId(userId);
    };

    const handleAddFriend = async (receiverId) => {
        try {
            await api.post(
                `/friends/request`,
                { senderId, receiverId },
                { headers: { Authorization: `Bearer ${jwt}` } }
            );
            setMessage("Friend request sent!");
            setVisible(true);
            window.location.reload();
        } catch (error) {
            console.error("Error sending friend request: ", error.response.data);
            setMessage("Error sending friend request: " + error.response.data);
            setVisible(true);
        }
    };

    return (
        <Card
            className="border-0 shadow-sm mb-4"
            style={{
                backgroundColor: COLORS.cardBackground,
                borderRadius: '1rem',
                color: COLORS.lightGrayText,
            }}
        >
            <Card.Body>
                <Card.Title
                    as="h5"
                    className="fw-bold mb-3"
                    style={{ color: COLORS.emerald }}
                >
                    Search for Friends
                </Card.Title>

                <Form onSubmit={handleSearch} className="mb-3">
                    <InputGroup>
                        <Form.Control
                            type="text"
                            placeholder="Search friends by username"
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            style={{
                                backgroundColor: COLORS.inputBackground,
                                color: COLORS.lightGrayText,
                                border: `1px solid ${COLORS.borderGray}`,
                            }}
                        />
                        <Button
                            type="submit"
                            className="fw-bold"
                            style={{
                                backgroundColor: COLORS.emerald,
                                borderColor: COLORS.emerald,
                                color: COLORS.appBackground
                            }}
                            disabled={loading}
                        >
                            {loading ? (
                                <>
                                    <Spinner animation="border" size="sm" className="me-2" />
                                    Searching...
                                </>
                            ) : (
                                "Search"
                            )}
                        </Button>
                    </InputGroup>
                </Form>

                {results.length > 0 && (
                    <ListGroup variant="flush" style={{ backgroundColor: COLORS.cardBackground }}>
                        {results.map((user) => (
                            <ListGroup.Item
                                key={user.id}
                                onClick={() => handleSelectUser(user.id)}
                                className="d-flex justify-content-between align-items-center border-0"
                                style={{
                                    backgroundColor: COLORS.cardBackground,
                                    color: COLORS.lightGrayText,
                                    borderBottom: `1px solid ${COLORS.borderGray}`,
                                    cursor: "pointer",
                                }}
                            >
                                <span>{user.username}</span>
                                <Button
                                    onClick={(e) => {
                                        e.stopPropagation();
                                        handleAddFriend(user.id);
                                    }}
                                    className="fw-bold"
                                    style={{
                                        backgroundColor: COLORS.emerald,
                                        borderColor: COLORS.emerald,
                                        color: COLORS.appBackground
                                    }}
                                    size="sm"
                                >
                                    Add Friend
                                </Button>
                            </ListGroup.Item>
                        ))}
                    </ListGroup>
                )}
            </Card.Body>
        </Card>
    );
}
