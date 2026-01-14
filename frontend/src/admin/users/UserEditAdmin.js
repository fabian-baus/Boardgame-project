import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Form, Input, Label, Container, Card, Button } from "reactstrap";
import tokenService from "../../services/token.service";
import { COLORS } from "../../static/StaticResources";
import getErrorModal from "../../util/getErrorModal";
import getIdFromUrl from "../../util/getIdFromUrl";
import useFetchData from "../../util/useFetchData";
import useFetchState from "../../util/useFetchState";

const jwt = tokenService.getLocalAccessToken();

const customStyles = {
  cardShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.3)',
  buttonShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.3)',
};

export default function UserEditAdmin() {
  const emptyItem = {
    id: null,
    username: "",
    password: "",
    emailAddress: "",
    age: "",
    nationality: "",
    authority: null,
  };
  
  const id = getIdFromUrl(2);
  const navigate = useNavigate();
  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);
  const [user, setUser] = useFetchState(
    emptyItem,
    `/api/v1/users/${id}`,
    jwt,
    setMessage,
    setVisible,
    id
  );
  const auths = useFetchData(`/api/v1/users/authorities`, jwt);

  function handleChange(event) {
    const target = event.target;
    const value = target.value;
    const name = target.name;
    if (name === "authority") {
      const auth = auths.find((a) => a.id === Number(value));
      setUser({ ...user, authority: auth });
    } else setUser({ ...user, [name]: value });
  }

  function handleSubmit(event) {
    event.preventDefault();

    // Prepare the request body with only the authority string
    const requestBody = {
      username: user.username,
      password: user.password,
      emailAddress: user.emailAddress,
      age: user.age ? parseInt(user.age) : null,
      nationality: user.nationality,
      authority: user.authority?.authority || user.authority
    };

    // Don't send password if it's empty (for updates)
    if (user.id && !user.password) {
      delete requestBody.password;
    }

    fetch("/api/v1/users" + (user.id ? "/" + user.id : ""), {
      method: user.id ? "PUT" : "POST",
      headers: {
        Authorization: `Bearer ${jwt}`,
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(requestBody),
    })
      .then((response) => {
        if (response.status === 409) {
          setMessage("Username already exists!");
          setVisible(true);
          return null;
        }
        if (!response.ok) {
          throw new Error("Failed to save user");
        }
        return response.json();
      })
      .then((json) => {
        if (json && json.message) {
          setMessage(json.message);
          setVisible(true);
        } else if (json) {
          navigate("/users");
        }
      })
      .catch((error) => {
        setMessage(error.message);
        setVisible(true);
      });
  }

  const modal = getErrorModal(setVisible, visible, message);
  const authOptions = auths.map((auth) => (
    <option key={auth.id} value={auth.id}>
      {auth.authority}
    </option>
  ));

  return (
    <Container 
      fluid 
      className="d-flex justify-content-center align-items-center"
      style={{
        minHeight: '100vh',
        backgroundColor: COLORS.appBackground,
        padding: '3rem 1rem',
        fontFamily: 'system-ui, -apple-system, sans-serif',
      }}
    >
      <Card
        className="shadow-lg"
        style={{
          maxWidth: '600px',
          width: '100%',
          borderRadius: '1.5rem',
          backgroundColor: COLORS.cardBackground,
          border: `2px solid ${COLORS.emerald}`,
          boxShadow: customStyles.cardShadow,
        }}
      >
        <div className="p-4">
          <h2 className="fw-bold text-center mb-4" style={{ color: COLORS.emerald, fontSize: '2rem' }}>
            {user.id ? "Edit User" : "Add User"}
          </h2>
          
          {modal}
          
          <Form onSubmit={handleSubmit}>
            <div className="mb-3">
              <Label 
                for="username" 
                style={{ color: COLORS.emerald, fontWeight: 'bold', marginBottom: '0.5rem' }}
              >
                Username *
              </Label>
              <Input
                type="text"
                required
                name="username"
                id="username"
                value={user.username || ""}
                onChange={handleChange}
                style={{
                  backgroundColor: COLORS.inputBackground,
                  borderColor: COLORS.borderGray,
                  color: COLORS.textPrimary,
                  borderRadius: '0.5rem',
                  padding: '0.75rem',
                }}
              />
            </div>

            <div className="mb-3">
              <Label 
                for="password" 
                style={{ color: COLORS.emerald, fontWeight: 'bold', marginBottom: '0.5rem' }}
              >
                Password {user.id && <span style={{ color: COLORS.lightGrayText, fontSize: '0.85rem' }}>(leave empty to keep current)</span>}
              </Label>
              <Input
                type="password"
                required={!user.id}
                name="password"
                id="password"
                value={user.password || ""}
                onChange={handleChange}
                style={{
                  backgroundColor: COLORS.inputBackground,
                  borderColor: COLORS.borderGray,
                  color: COLORS.textPrimary,
                  borderRadius: '0.5rem',
                  padding: '0.75rem',
                }}
              />
            </div>

            <div className="mb-3">
              <Label 
                for="emailAddress" 
                style={{ color: COLORS.emerald, fontWeight: 'bold', marginBottom: '0.5rem' }}
              >
                Email Address
              </Label>
              <Input
                type="email"
                name="emailAddress"
                id="emailAddress"
                value={user.emailAddress || ""}
                onChange={handleChange}
                style={{
                  backgroundColor: COLORS.inputBackground,
                  borderColor: COLORS.borderGray,
                  color: COLORS.textPrimary,
                  borderRadius: '0.5rem',
                  padding: '0.75rem',
                }}
              />
            </div>

            <div className="row mb-3">
              <div className="col-md-6">
                <Label 
                  for="age" 
                  style={{ color: COLORS.emerald, fontWeight: 'bold', marginBottom: '0.5rem' }}
                >
                  Age
                </Label>
                <Input
                  type="number"
                  name="age"
                  id="age"
                  min="0"
                  max="150"
                  value={user.age || ""}
                  onChange={handleChange}
                  style={{
                    backgroundColor: COLORS.inputBackground,
                    borderColor: COLORS.borderGray,
                    color: COLORS.textPrimary,
                    borderRadius: '0.5rem',
                    padding: '0.75rem',
                  }}
                />
              </div>

              <div className="col-md-6">
                <Label 
                  for="nationality" 
                  style={{ color: COLORS.emerald, fontWeight: 'bold', marginBottom: '0.5rem' }}
                >
                  Nationality
                </Label>
                <Input
                  type="text"
                  name="nationality"
                  id="nationality"
                  value={user.nationality || ""}
                  onChange={handleChange}
                  style={{
                    backgroundColor: COLORS.inputBackground,
                    borderColor: COLORS.borderGray,
                    color: COLORS.textPrimary,
                    borderRadius: '0.5rem',
                    padding: '0.75rem',
                  }}
                />
              </div>
            </div>

            <div className="mb-4">
              <Label 
                for="authority" 
                style={{ color: COLORS.emerald, fontWeight: 'bold', marginBottom: '0.5rem' }}
              >
                Role *
              </Label>
              <Input
                type="select"
                required
                name="authority"
                id="authority"
                value={user.authority?.id || ""}
                onChange={handleChange}
                style={{
                  backgroundColor: COLORS.inputBackground,
                  borderColor: COLORS.borderGray,
                  color: COLORS.textPrimary,
                  borderRadius: '0.5rem',
                  padding: '0.75rem',
                }}
              >
                <option value="" style={{ backgroundColor: COLORS.inputBackground }}>
                  Select a role...
                </option>
                {authOptions}
              </Input>
            </div>

            <div className="d-flex gap-3 justify-content-center">
              <Button
                type="submit"
                style={{
                  backgroundColor: COLORS.emerald,
                  borderColor: COLORS.emerald,
                  padding: '0.75rem 2rem',
                  borderRadius: '0.75rem',
                  fontWeight: 'bold',
                  fontSize: '1rem',
                  boxShadow: customStyles.buttonShadow,
                  border: 'none',
                }}
              >
                {user.id ? "Update User" : "Create User"}
              </Button>
              <Button
                tag={Link}
                to="/users"
                style={{
                  backgroundColor: COLORS.borderGray,
                  borderColor: COLORS.borderGray,
                  padding: '0.75rem 2rem',
                  borderRadius: '0.75rem',
                  fontWeight: 'bold',
                  fontSize: '1rem',
                  border: 'none',
                }}
              >
                Cancel
              </Button>
            </div>
          </Form>
        </div>
      </Card>
    </Container>
  );
}
