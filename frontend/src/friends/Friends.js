import { useEffect, useState } from "react";

import tokenService from "../services/token.service";
import FriendList from "./FriendsList";
import AddFriendForm from "./FriendRequests";
import SearchFriends from "./SearchFriends";

import { ListGroup } from "react-bootstrap";
import useFetchState from "../util/useFetchState";

const apiBaseUrl = "/api/v1/friends";

export default function Friends() {
    const user = tokenService.getUser();
    const jwt = tokenService.getLocalAccessToken();
    const [friends, setFriends] = useFetchState([], apiBaseUrl + "/list", jwt, null, () => {});
    const [requests, setRequests] = useFetchState([], apiBaseUrl + "/requests", jwt, null, () => {});
    
    const fetchFriends = () => {
        // Re-fetch friends and requests
        setFriends((prev) => [...prev]);
        setRequests((prev) => [...prev]);
    };
    useEffect(() => {
        fetchFriends();
    }, []);

    return (
        <div>
            <h2>My Friends</h2>
            <FriendList friends={friends} />
            <h3>Friend Requests</h3>
            <ListGroup>
                {requests.length === 0 ? (
                    <p>No pending friend requests.</p>
                ) : (
                    requests.map((request) => (
                        <ListGroup.Item key={request.id}>
                            {request.username}
                            {/* Add buttons to accept/reject request */}
                        </ListGroup.Item>
                    ))
                )}
            </ListGroup>
            <AddFriendForm onFriendAdded={fetchFriends} />
            <SearchFriends />
        </div>
    );
}