import "../../static/css/auth/authButton.css";
import "../../static/css/auth/authPage.css";
import tokenService from "../../services/token.service";
import { useState } from "react";
import { Container } from "react-bootstrap";
import {StyledForm} from "../../components/StyledForm";

const COLORS = {
    appBackground: "#1a1d29",
    cardBackground: "#2d3748",
    emerald: "#10b981",
    lightGrayText: "#d1d5db",
    iconBackground: "#4a5568",
};

export default function Register() {
    const [registerData, setRegisterData] = useState({});
    const [message, setMessage] = useState(null);
    const formInputs = [
        { name: "username", placeholder: "Enter your Username", label: "Username" },
        { name: "firstName", placeholder: "Enter your First Name", label: "First Name" },
        { name: "lastName", placeholder: "Enter your Last Name", label: "Last Name" },
        { name: "password", placeholder: "Enter your Password", label: "Password" },
        { name: "password_confirmation", placeholder: "Enter your password", label: "Confirm Password" },
        { name: "email", placeholder: "Enter your Email", label: "Email" },
        { name: "age", placeholder: "Enter your Age", label: "Age" },
        { name: "nationality", placeholder: "Enter your Nationality", label: "Nationality" },
    ];
    async function handleSubmit(e) {
        e.preventDefault();
        if (registerData.password !== registerData.password_confirmation) {
            setMessage("Passwords do not match");
            return;
        }
        const request = { ...registerData, authority: "Player"};

        try {
            const res = await fetch("/api/v1/auth/signup", {
                headers: { "Content-Type": "application/json" },
                method: "POST",
                body: JSON.stringify(request),
            });

            if (res.status === 200) {
                const loginRequest = {
                    username: request.username,
                    password: request.password,
                };

                const loginRes = await fetch("/api/v1/auth/signin", {
                    headers: { "Content-Type": "application/json" },
                    method: "POST",
                    body: JSON.stringify(loginRequest),
                });

                if (loginRes.status === 200) {
                    const data = await loginRes.json();
                    tokenService.setUser(data);
                    tokenService.updateLocalAccessToken(data.token);
                    window.location.href = "/dashboard";
                } else {
                    const data = await loginRes.json();
                    setMessage(data.message || "Login failed after registration");
                }
            } else {
                const data = await res.json();
                setMessage(data.message || "Registration failed");
            }
        } catch (err) {
            setMessage("An unexpected error occurred.");
            console.error(err);
        }
    }

    function handleChange(e) {
        const { name, value } = e.target;
        setRegisterData((prev) => ({ ...prev, [name]: value }));
    }

    return (
        <Container
            fluid
            style={{
                backgroundColor: COLORS.appBackground,
                minHeight: "100vh",
                padding: "3rem 1rem",
            }}
        >
            <style>{`
        .light-gray-placeholder::placeholder {
          color: ${COLORS.lightGrayText};
          opacity: 1;
        }
      `}</style>

            <div style={{ maxWidth: "600px", margin: "0 auto" }}>
                <h1 className="text-center mb-4" style={{ color: COLORS.emerald }}>
                    Register as Player
                </h1>

                {message && (
                    <div
                        style={{
                            backgroundColor: "rgba(16, 185, 129, 0.25)",
                            border: `1px solid ${COLORS.emerald}`,
                            color: COLORS.lightGrayText,
                            padding: "0.75rem",
                            borderRadius: "0.5rem",
                            textAlign: "center",
                            marginBottom: "1rem",
                        }}
                    >
                        {message}
                    </div>
                )}

                <div
                    style={{
                        backgroundColor: COLORS.iconBackground,
                        padding: "2rem",
                        borderRadius: "1rem",
                        border: `2px solid ${COLORS.emerald}`,
                    }}
                >
                    <StyledForm
                        handleSubmit={handleSubmit}
                        handleChange={handleChange}
                        inputs={formInputs}
                        values={registerData}
                        successName="Register"
                        cancelLink="/"
                    />
                </div>
            </div>
        </Container>
    );
}
