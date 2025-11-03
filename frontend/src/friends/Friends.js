import React, { useState } from "react";

import tokenService from "../services/token.service";
import FriendsList from "./FriendsList";
import FriendRequests from "./FriendRequests";
import SearchFriends from "./SearchFriends";

import { ListGroup } from "react-bootstrap";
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

    const [friendRequests, setFriendRequests] = useFetchState(
        [],
        `/api/v1/friends/request?userId=${user.id}&receiverId=${receiverId}`,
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
        <div className="max-w-xl mx-auto mt-8 p-4 border rounded-lg shadow-lg">
            <h2 className="text-2xl font-bold mb-4">Friends</h2>
            <div className="mb-6">
                {/* search section */}
                <SearchFriends searchResults={searchResults} setSearchResults={setSearchResults} jwt={jwt} setMessage={setMessage} setVisible={setVisible} setReceiverId={setReceiverId}/>
                {/* request section */}
                <FriendRequests friendRequests={pendingRequests} jwt={jwt} setMessage={setMessage} setVisible={setVisible} />
                </div>
                {/* friends list section */}
                <FriendsList friends={friends} setFriends={setFriends} jwt={jwt} setMessage={setMessage} setVisible={setVisible} />
                {visible && message && (
                <div className="mt-4 p-3 bg-yellow-100 border border-yellow-400 text-yellow-700 rounded">
                    {message}
                </div>
            )}
            
        </div>
    );
}
