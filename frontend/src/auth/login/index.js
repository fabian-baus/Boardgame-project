import React, { useState } from "react";
import { Alert } from "reactstrap";
import tokenService from "../../services/token.service";
import "../../static/css/auth/authButton.css";
import {Container} from "react-bootstrap";
import {StyledForm} from "../../components/StyledForm";


const COLORS = {
    appBackground: '#1a1d29',
    cardBackground: '#2d3748',
    emerald: '#0ce69dff',
    ivy: '#11b486ff',
    lightGrayText: '#d1d5db',
    iconBackground: '#4a5568',
};
export default function Login() {
    const emptyLogin = {
        username: "",
        password: "",
    };
    const formInputs = [
        { name: "username", placeholder: "Enter your Username", label: "Username" },
        { name: "password", placeholder: "Enter your Password", label: "Password" },
    ];
  const [message, setMessage] = useState(null)
    const [login, setLogin] = useState(emptyLogin);
  

  async function handleSubmit(e) {
      e.preventDefault();
      const reqBody = login;
    setMessage(null);
    await fetch("/api/v1/auth/signin", {
      headers: { "Content-Type": "application/json" },
      method: "POST",
      body: JSON.stringify(reqBody),
    })
      .then(function (response) {
        if (response.status === 200) return response.json();
        else return Promise.reject("Invalid login attempt");
      })
      .then(function (data) {
        tokenService.setUser(data);
        tokenService.updateLocalAccessToken(data.token);
        window.location.href = "./";
      })
      .catch((error) => {         
        setMessage(error);
      });            
  }

    function handleChange(event) {
        const target = event.target;
        const value = target.value;
        const name = target.name;
        setLogin({ ...login, [name]: value });
    }
    return (
          <Container fluid style={{ backgroundColor: COLORS.appBackground, minHeight: '100vh', padding: '3rem 1rem' }}>
              <style>{`
                .light-gray-placeholder::placeholder {
                    color: ${COLORS.lightGrayText};
                    opacity: 1;
                }
            `}</style>
              {message ? (
                  <Alert style={{
                      backgroundColor: "rgba(16, 185, 129, 0.25)",
                      border: `1px solid ${COLORS.emerald}`,
                      color: COLORS.lightGrayText,
                      textAlign: "center"
                  }}>{message}</Alert>
              ) : (
                  <></>
              )}
              <div style={{ maxWidth: '600px', margin: '0 auto' }}>
                  <h1 className="text-center mb-4" style={{ color: COLORS.emerald }}>Login</h1>
                  <div style={{
                      backgroundColor: COLORS.iconBackground,
                      padding: '2rem',
                      borderRadius: '1rem',
                      border: `2px solid ${COLORS.emerald}`
                  }}>
                      <StyledForm handleSubmit={handleSubmit} values={login} handleChange={handleChange} inputs={formInputs} successName={"Login"} cancelLink={"/dashboard"}/>
                  </div>
              </div>
          </Container>
    );
}

