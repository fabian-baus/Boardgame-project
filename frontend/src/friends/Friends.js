import React, { useState } from "react";

import tokenService from "../services/token.service";
import FriendsList from "./FriendsList";
import FriendRequests from "./FriendRequests";
import SearchFriends from "./SearchFriends";

import { Card, Container, Row, Col } from "react-bootstrap";
import useFetchState from "../util/useFetchState";

const user = tokenService.getUser();
const jwt = tokenService.getLocalAccessToken();

const COLORS = {
    appBackground: '#1a1d29',
    cardBackground: '#2d3748',
    emerald: '#10b981',
    lightGrayText: '#d1d5db',
    iconBackground: '#4a5568',
};

export default function Friends() {
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);

    const [receiverId, setReceiverId] = useState(null);

    const [friends, setFriends] = useFetchState(
        [],
        `/api/v1/friends/list?userId=${user.id}`,
        jwt,
        setMessage,
        setVisible
    );

    const [pendingRequests, setPendingRequests] = useFetchState(
        [],
        `/api/v1/friends/pending?userId=${user.id}`,
        jwt,
        setMessage,
        setVisible
    );

    const [searchResults, setSearchResults] = useFetchState(
        [],
        `/api/v1/users/search?username=${user.username}`,
        jwt,
        setMessage,
        setVisible
    );

    return (
        <Container
            fluid
            className="d-flex justify-content-center align-items-center"
            style={{
                minHeight: '100vh',
                backgroundColor: COLORS.appBackground,
                padding: '3rem 1rem',
                fontFamily: 'system-ui, -apple-system, sans-serif',
            }}
        >

            <Card
                className="shadow-lg"
                style={{
                    maxWidth: '90vw',
                    minHeight: '80vh',
                    marginTop: '-3rem',
                    width: '90%',
                    borderRadius: '1.5rem',
                    backgroundColor: COLORS.cardBackground,
                    border: `2px solid ${COLORS.emerald}`,
                }}
            >
                <Card.Body className="p-4">
                    <Row className="g-4">
                        <Col xs={12}>
                            <Card.Title
                                as="h3"
                                className="fw-bold text-center mb-4"
                                style={{ color: COLORS.emerald }}
                            >
                                Friends
                            </Card.Title>
                        </Col>

                        <Col xs={12}>
                            <Card
                                className="p-3 border-0 shadow-sm"
                                style={{
                                    backgroundColor: COLORS.cardBackground,
                                    borderRadius: '1rem',
                                }}
                            >
                                <Card.Title
                                    as="h5"
                                    className="mb-3"
                                    style={{ color: COLORS.emerald }}
                                >
                                    Search Friends
                                </Card.Title>
                                <SearchFriends
                                    searchResults={searchResults}
                                    setSearchResults={setSearchResults}
                                    jwt={jwt}
                                    setMessage={setMessage}
                                    setVisible={setVisible}
                                    setReceiverId={setReceiverId}
                                />
                            </Card>
                        </Col>

                        <Col xs={12} md={6}>
                            <Card
                                className="p-3 border-0 shadow-sm h-100"
                                style={{
                                    backgroundColor: COLORS.cardBackground,
                                    borderRadius: '1rem',
                                }}
                            >
                                <Card.Title
                                    as="h5"
                                    className="mb-3"
                                    style={{ color: COLORS.emerald }}
                                >
                                    Friend Requests
                                </Card.Title>
                                <FriendRequests
                                    friendRequests={pendingRequests}
                                    jwt={jwt}
                                    setMessage={setMessage}
                                    setVisible={setVisible}
                                />
                            </Card>
                        </Col>

                        <Col xs={12} md={6}>
                            <Card
                                className="p-3 border-0 shadow-sm h-100"
                                style={{
                                    backgroundColor: COLORS.cardBackground,
                                    borderRadius: '1rem',
                                }}
                            >
                                <Card.Title
                                    as="h5"
                                    className="mb-3"
                                    style={{ color: COLORS.emerald }}
                                >
                                    Your Friends
                                </Card.Title>
                                <FriendsList
                                    friends={friends}
                                    setFriends={setFriends}
                                    jwt={jwt}
                                    setMessage={setMessage}
                                    setVisible={setVisible}
                                />
                            </Card>
                        </Col>

                        {visible && message && (
                            <Col xs={12}>
                                <Card
                                    className="p-3 border-0 shadow-sm"
                                    style={{
                                        backgroundColor: COLORS.iconBackground,
                                        borderRadius: '1rem',
                                    }}
                                >
                                    <Card.Text
                                        className="text-center"
                                        style={{ color: COLORS.lightGrayText }}
                                    >
                                        {message}
                                    </Card.Text>
                                </Card>
                            </Col>
                        )}
                    </Row>
                </Card.Body>
            </Card>
        </Container>
    );
}
