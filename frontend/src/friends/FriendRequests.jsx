import React from "react";

export default function FriendsRequests({ requests = [], onAccept}) {
    const handleAccept = async (requestId) => {
        try {
            alert("Friend request accepted!");
            onAccept();
        } catch (error) {
            console.error("Error accepting friend request:", error);
        }
    };

    return (
        <div className="mb-6">
            {requests.length === 0 ? (
                <p>No pending friend requests.</p>
            ) : (
                <ul className="border rounded p-2">
                    {requests.map((request) => (
                        <li key={request.id} className="flex justify-between items-center mb-2">
                            <span>{request.username}</span>
                            <button
                                onClick={() => handleAccept(request.id)}
                                className="bg-green-500 text-white px-3 py-1 rounded"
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