import { useState } from "react";
import api from "../services/api";
import tokenService from "../services/token.service";

export default function SearchFriends({ setReceiverId, setMessage, setVisible, jwt }) {
    const [searchTerm, setSearchTerm] = useState("");
    const [results, setResults] = useState([]);
    const [loading, setLoading] = useState(false);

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
            console.error("Error searching friends:", error);
            setMessage("Error searching friends.");
            setVisible(true);
        } finally {
            setLoading(false);
        }
    };

    const senderId = tokenService.getUser().id;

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
        } catch (error) {
            setMessage("Error sending friend request.");
            setVisible(true);
        }
    };

    return (
        <div className="mb-6">
            <form onSubmit={handleSearch} className="flex gap-2 mb-2">
                <input
                    type="text"
                    className="flex-grow p-2 border rounded px-3 py-1"
                    placeholder="Search friends by username"
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
                <button
                    type="submit"
                    className="bg-blue-500 text-white px-4 py-2 rounded"
                >
                    {loading ? "Searching..." : "Search"}
                </button>
            </form>

            {results.length > 0 && (
                <ul className="border rounded p-2">
                    {results.map((user) => (
                        <li
                            key={user.id}
                            className="flex justify-between items-center mb-2 p-2 hover:bg-gray-100 rounded cursor-pointer"
                            onClick={() => handleSelectUser(user.id)}
                        >
                            <span>{user.username}</span>
                            <button
                                onClick={(e) => {
                                    e.stopPropagation(); // prevent triggering setReceiverId when clicking the button
                                    handleAddFriend(user.id);
                                }}
                                className="bg-green-500 text-white px-3 py-1 rounded"
                            >
                                Add Friend
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}
