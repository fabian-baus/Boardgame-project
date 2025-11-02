import React, { useState } from "react";

import tokenService from "../services/token.service";
// import FriendList from "./FriendsList";
// import AddFriendForm from "./FriendRequests";
// import SearchFriends from "./SearchFriends";

import { ListGroup } from "react-bootstrap";
import useFetchState from "../util/useFetchState";

const jwt = tokenService.getLocalAccessToken();



export default function Friends() {
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);

    const [friends, setFriends] = useFetchState(
        [],
        `/api/v1/friends/list`,
        jwt,
        null,
        null
    );
    const [searchResults, setSearchResults] = useFetchState(
        [],
        `/api/v1/users/search`,
        jwt,
        null,
        null,
        []
    );
    const [friendRequests, setFriendRequests] = useFetchState(
        [],
        `/api/v1/friends/requests`,
        jwt,
        null,
        null
    );

}