import React, { useEffect, useState } from "react";
import jwt_decode from "jwt-decode";
import ChatSidebar from "./ChatSidebar";
import ChatWindow from "./ChatWindow";
import tokenService from "../services/token.service";
import userService from "../services/user.service";
import { COLORS } from "../static/StaticResources";

export default function ChatPage() {
    const [chats, setChats] = useState([
        { id: "global", type: "global", label: "Global Chat" },
    ]);
    const [selectedId, setSelectedId] = useState("global");

    const [allUsers, setAllUsers] = useState([]);
    const [currentUser, setCurrentUser] = useState(null);
    const [selectedDmUser, setSelectedDmUser] = useState("");
    const [newMatchId, setNewMatchId] = useState("");

    useEffect(() => {
        const jwt = tokenService.getLocalAccessToken();
        if (jwt) {
            const decoded = jwt_decode(jwt);
            const username = decoded.sub || decoded.username;
            setCurrentUser(username);
        }

        userService
            .getAllUsers()
            .then(setAllUsers)
            .catch((err) => console.error(err));
    }, []);

    function addMatchChat() {
        const id = newMatchId.trim();
        if (!id) return;

        const chatId = `match-${id}`;
        if (!chats.find((c) => c.id === chatId)) {
            setChats((prev) => [
                ...prev,
                {
                    id: chatId,
                    type: "match",
                    label: `Match #${id}`,
                    matchId: parseInt(id, 10),
                },
            ]);
        }
        setSelectedId(chatId);
        setNewMatchId("");
    }

    const selectedChat = chats.find((c) => c.id === selectedId) || {
        id: "global",
        type: "global",
        label: "Global Chat",
    };

    return (
        <div
            style={{
                display: "flex",
                height: "calc(100vh - 56px)",
                backgroundColor: COLORS.appBackground,
                color: COLORS.textPrimary,
                fontFamily: "var(--font-body)"
            }}
        >
            <ChatSidebar
                selectedChat={selectedChat}
                setSelectedChat={(chat) => {
                    setSelectedId(chat.id);
                    setChats((prev) =>
                        prev.find((c) => c.id === chat.id) ? prev : [...prev, chat]
                    );
                }}
            />
            <div style={{ flex: 1, padding: "0.75rem" }}>
                <ChatWindow chat={selectedChat} matchId={selectedChat.matchId} />
            </div>
        </div>
    );
}
