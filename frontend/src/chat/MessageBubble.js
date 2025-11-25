import React from "react";
import tokenService from "../services/token.service";
import jwt_decode from "jwt-decode";

export default function MessageBubble({ msg }) {
    const jwt = tokenService.getLocalAccessToken();
    const currentUser = jwt ? jwt_decode(jwt).sub : null;

    const isMine = msg.sender === currentUser;

    return (
        <div
            style={{
                width: "100%",
                display: "flex",
                justifyContent: isMine ? "flex-end" : "flex-start",
                marginBottom: "0.5rem",
            }}
        >
            <div
                style={{
                    maxWidth: "60%",
                    padding: "0.6rem 0.9rem",
                    borderRadius: "10px",
                    backgroundColor: isMine ? "#3b82f6" : "#1e293b",
                    color: "white",
                    textAlign: "left",
                    fontSize: "0.9rem",
                }}
            >
                {!isMine && (
                    <div style={{ fontSize: "0.75rem", opacity: 0.7 }}>
                        {msg.sender}
                    </div>
                )}
                {msg.content}
            </div>
        </div>
    );
}
