// src/chat/ChatWindow.js
import React, { useEffect, useState, useRef } from "react";
import chatService from "../services/chat.service";
import MessageBubble from "./MessageBubble";
import tokenService from "../services/token.service";
import jwt_decode from "jwt-decode";
import { createStompClient } from "../services/chat.ws";

export default function ChatWindow({ chat, matchId, readOnly = false }) {
    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState("");
    const bottomRef = useRef(null);

    const jwt = tokenService.getLocalAccessToken();
    const currentUser = jwt ? jwt_decode(jwt).sub : null;

    useEffect(() => {
        async function load() {
            if (!chat) return;
            
            setMessages([]);

            try {
                if (chat.type === "global") {
                    const msgs = await chatService.getGlobal();
                    setMessages(msgs);
                } else if (chat.type === "private") {
                    const msgs = await chatService.getPrivate(chat.otherUsername);
                    setMessages(msgs);
                } else if (chat.type === "match") {
                    const msgs = await chatService.getMatchMessages(matchId);
                    setMessages(msgs);
                }
            } catch (e) {
                console.error(e);
            }
        }
        load();
    }, [chat, matchId]);

    useEffect(() => {
        bottomRef.current?.scrollIntoView({ behavior: "smooth" });
    }, [messages]);

    useEffect(() => {
        if (!chat) return;

        const client = createStompClient();
        let sub;

        client.onConnect = () => {
            if (chat.type === "global") {
                sub = client.subscribe("/topic/chat/global", (frame) => {
                    const msg = JSON.parse(frame.body);
                    setMessages((prev) => [...prev, msg]);
                });
            }

            if (chat.type === "private") {
                sub = client.subscribe("/user/queue/dm", (frame) => {
                    const msg = JSON.parse(frame.body);

                    // msg muss Felder enthalten: sender, recipient (usernames)
                    const other = chat.otherUsername;

                    const isForThisChat =
                        (msg.sender === currentUser && msg.recipient === other) ||
                        (msg.sender === other && msg.recipient === currentUser);

                    if (isForThisChat) {
                        setMessages((prev) => [...prev, msg]);
                    }
                });
            }
            if (chat.type === "match" && matchId != null) {
                sub = client.subscribe(`/topic/chat/match.${matchId}`, (frame) => {
                    const msg = JSON.parse(frame.body);
                    setMessages((prev) => [...prev, msg]);
                });
            }
        };

        client.activate();

        return () => {
            try { sub?.unsubscribe(); } catch { }
            try { client.deactivate(); } catch { }
        };
    }, [chat, currentUser]);

    async function handleSend() {
        const text = input.trim();
        if (!text || !chat) return;

        try {
            if (chat.type === "global") {
                await chatService.sendGlobal(text);
            } else if (chat.type === "private") {
                await chatService.sendPrivate(chat.otherUsername, text);
                setInput("");
            }
            else if (chat.type === "match") {
                await chatService.sendMatchMessages(matchId, text);
                const msgs = await chatService.getMatchMessages(matchId);
                setMessages(msgs);
            }
            setInput("");
        } catch (e) {
            console.error(e);
        }
    }

    if (!chat) {
        return (
            <div
                style={{
                    height: "100%",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    color: "#9ca3af",
                    backgroundColor: "#020617",
                }}
            >
                Select a chat on the left.
            </div>
        );
    }

    return (
        <div
            style={{
                display: "flex",
                flexDirection: "column",
                height: "100%",
                backgroundColor: "#020617",
                color: "white",
            }}
        >
            <div
                style={{
                    padding: "0.75rem 1rem",
                    borderBottom: "1px solid #111827",
                    background: "#020617",
                    fontWeight: 600,
                }}
            >
                {chat.type === "global"
                    ? "Global Chat"
                    : chat.type === "match"
                        ? `Match #${matchId}`
                        : chat.otherUsername}
            </div>

            {/* Messages */}
            <div style={{ flex: 1, overflowY: "auto", padding: "1rem" }}>
                {messages.map((m) => (
                    <MessageBubble
                        key={m.id}
                        msg={m}
                        isMine={m.sender === currentUser}
                    />
                ))}
                <div ref={bottomRef} />
            </div>

            {!readOnly && <div
                style={{
                    padding: "0.75rem",
                    borderTop: "1px solid #111827",
                    display: "flex",
                    gap: "0.75rem",
                    backgroundColor: "#020617",
                }}
            >
                <input
                    value={input}
                    onChange={(e) => setInput(e.target.value)}
                    placeholder="Type a message…"
                    style={{
                        flex: 1,
                        padding: "0.6rem 0.9rem",
                        borderRadius: "8px",
                        border: "1px solid #334155",
                        backgroundColor: "#020617",
                        color: "white",
                    }}
                    onKeyDown={(e) => {
                        if (e.key === "Enter") {
                            e.preventDefault();
                            handleSend();
                        }
                    }}
                />
                <button
                    onClick={handleSend}
                    style={{
                        padding: "0.6rem 1.2rem",
                        borderRadius: "8px",
                        backgroundColor: "#3b82f6",
                        color: "white",
                        border: "none",
                        fontWeight: 500,
                    }}
                >
                    Send
                </button>
            </div>}
            {readOnly && (
                <div style={{ padding: "1rem", textAlign: "center", color: "#6b7280", borderTop: "1px solid #111827" }}>
                    <small>Chat is read-only for spectators.</small>
                </div>
            )}
        </div>
    );
}
