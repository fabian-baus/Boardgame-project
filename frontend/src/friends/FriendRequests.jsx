import React, { useEffect, useState } from "react";
import api from "../services/api";
import useFetchState from "../util/useFetchState";
import tokenService from "../services/token.service";

//                 <FriendRequests friendRequests={friendRequests} setFriendRequests={setFriendRequests} jwt={jwt} setMessage={setMessage} setVisible={setVisible} />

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

    return (
        <div className="mb-6">
            <h3 className="text-xl font-semibold mb-2">Pending Friend Requests</h3>
            {loading ? (
                <p>Loading...</p>
            ) : pendingRequests.length === 0 ? (
                <p>No pending friend requests.</p>
            ) : (
                <ul>
                    {pendingRequests.map((request) => (
                        <li key={request.id} className="mb-2 flex justify-between items-center">
                            <span>{request.senderUsername}</span>
                            <button
                                onClick={() => handleAccept(request.id)}
                                className="bg-blue-500 text-white px-3 py-1 rounded"
                            >
                                Accept
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}