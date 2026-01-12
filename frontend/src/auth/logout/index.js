import React from "react";
import { Link } from "react-router-dom";
import tokenService from "../../services/token.service";
import { Container, Button } from "react-bootstrap";

const COLORS = {
    appBackground: "#1a1d29",
    emerald: "#10b981",
    lightGrayText: "#d1d5db",
    iconBackground: "#4a5568",
};

export default function Logout() {
    function sendLogoutRequest() {
        const jwt = window.localStorage.getItem("jwt");
        if (jwt || typeof jwt === "undefined") {
            tokenService.removeUser();
            window.location.href = "/";
        } else {
            alert("There is no user logged in");
        }
    }

    return (
        <Container
            fluid
            style={{
                backgroundColor: COLORS.appBackground,
                minHeight: "100vh",
                display: "flex",
                flexDirection: "column",
                justifyContent: "center",
                alignItems: "center",
                color: COLORS.lightGrayText,
            }}
        >
            <h2
                style={{
                    marginBottom: "2rem",
                    fontWeight: 500,
                    color: COLORS.lightGrayText,
                    textAlign: "center",
                }}
            >
                Are you sure you want to log out?
            </h2>
            <div style={{ display: "flex", gap: "1rem" }}>
                <Link to="/" style={{ textDecoration: "none" }}>
                    <Button
                        variant="secondary"
                        style={{
                            backgroundColor: COLORS.iconBackground,
                            borderColor: COLORS.emerald,
                            color: COLORS.lightGrayText,
                            borderWidth: 2,
                            padding: "0.5rem 2rem",
                            fontWeight: 500,
                        }}
                    >
                        No
                    </Button>
                </Link>
                <Button
                    onClick={sendLogoutRequest}
                    style={{
                        backgroundColor: COLORS.emerald,
                        borderColor: COLORS.emerald,
                        padding: "0.5rem 2rem",
                        fontWeight: 500,
                        color: COLORS.appBackground,
                    }}
                >
                    Yes
                </Button>
            </div>
        </Container>
    );
}
