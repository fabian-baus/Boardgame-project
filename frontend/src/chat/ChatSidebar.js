import React, { useEffect, useState } from "react";
import userService from "../services/user.service";

export default function ChatSidebar({ selectedChat, setSelectedChat }) {
    const [users, setUsers] = useState([]);

    useEffect(() => {
        userService.getAllUsers().then(setUsers);
    }, []);

    function openGlobal() {
        setSelectedChat({
            type: "global",
            id: "global",
            label: "Global Chat"
        });
    }

    function openPrivate(username) {
        setSelectedChat({
            type: "private",
            id: `dm-${username}`,
            label: username,
            otherUsername: username
        });
    }

    return (
        <div
            style={{
                width: "280px",
                borderRight: "1px solid #1f2430",
                backgroundColor: "#12141f",
                display: "flex",
                flexDirection: "column",
            }}
        >
            <div
                style={{
                    padding: "1rem",
                    borderBottom: "1px solid #1f2430",
                    fontWeight: 700,
                    fontSize: "0.9rem",
                    letterSpacing: "0.5px",
                    color: "#8ab4f8"
                }}
            >
                CHAT HUB
            </div>

            {/* GLOBAL */}
            <div style={{ padding: "0.75rem 1rem", opacity: 0.7 }}>GLOBAL</div>
            <SidebarItem
                active={selectedChat.id === "global"}
                title="Global Chat"
                subtitle="Chat with everyone"
                onClick={openGlobal}
            />

            {/* PRIVATE */}
            <div style={{ padding: "0.75rem 1rem", opacity: 0.7 }}>PRIVATE MESSAGES</div>

            <div style={{ overflowY: "auto" }}>
                {users.map(u => (
                    <SidebarItem
                        key={u.username}
                        active={selectedChat.otherUsername === u.username}
                        title={u.username}
                        subtitle="Start conversation"
                        onClick={() => openPrivate(u.username)}
                    />
                ))}
            </div>
        </div>
    );
}

function SidebarItem({ active, title, subtitle, onClick }) {
    return (
        <div
            onClick={onClick}
            style={{
                padding: "0.8rem 1rem",
                cursor: "pointer",
                backgroundColor: active ? "#1e2230" : "transparent",
                borderBottom: "1px solid #1f2430"
            }}
        >
            <div style={{ fontWeight: 600 }}>{title}</div>
            <div style={{ fontSize: "0.75rem", opacity: 0.7 }}>{subtitle}</div>
        </div>
    );
}
