import { useState } from "react";
import api from "../services/api";

export default function SearchFriends() {
    const [searchTerm, setSearchTerm] = useState("");
    const [results, setResults] = useState([]);
    const [Loading, setLoading] = useState(false);

    const handleSearch = async (e) => {
        e.preventDefault();
        if (!searchTerm.trim()) return;
        setLoading(true);
        try {
            const response = await api.get(`/api/users/search?username=${searchTerm}`);
            setResults(response.data);
        } catch (error) {
            console.error("Error searching friends:", error);
        } finally {
            setLoading(false);
        }
    };

    const handleAddFriend = async (userId) => {
        try {
            await api.post(`/api/friends/request`, { friendId: userId });
            alert("Friend request sent!");
        } catch (error) {
            console.error("Error sending friend request:", error);
        }
    };

    return (
        <div className="mb-6">
            <form onSubmit={handleSearch} className="flex gap-2 mb-2">
                <input
                    type="text"
                    className="flexgrow p-2 border rounded px-3 py-1"
                    placeholder="Search friends by username"
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
                <button type="submit" className="bg-blue-500 text-white px-4 py-2 rounded">
                    {Loading ? "Searching..." : "Search"}
                </button>
            </form>
            {results.length > 0 && (
                <ul className="border rounded p-2">
                    {results.map((user) => (
                        <li key={user.id} className="flex justify-between items-center mb-2">
                            <span>{user.username}</span>
                            <button
                                onClick={() => handleAddFriend(user.id)}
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