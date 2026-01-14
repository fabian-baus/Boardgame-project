import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Button, Card, Container, Form, Input, Label } from "reactstrap";

import tokenService from "../services/token.service";
import getErrorModal from "../util/getErrorModal";
import getIdFromUrl from "../util/getIdFromUrl";
import useFetchState from "../util/useFetchState";
import { COLORS } from "../static/StaticResources";

const jwt = tokenService.getLocalAccessToken();

const styles = {
  cardShadow: "0 20px 25px -5px rgba(0, 0, 0, 0.3)",
  buttonShadow: "0 10px 15px -3px rgba(0, 0, 0, 0.3)",
  label: { color: COLORS.emerald, fontWeight: 800, marginBottom: "0.5rem" },
  input: {
    backgroundColor: COLORS.inputBackground,
    borderColor: COLORS.borderGray,
    color: COLORS.textPrimary,
    borderRadius: "0.5rem",
    padding: "0.75rem",
  },
};

export default function AchievementEdit() {
  const id = getIdFromUrl(2);
  const navigate = useNavigate();

  const emptyAchievement = {
    id: id === "new" ? null : id,
    name: "",
    description: "",
    badgeImage: "",
    threshold: 1,
    metric: "GAMES_PLAYED",
    actualDescription: "",
  };

  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);

  const [achievement, setAchievement] = useFetchState(
    emptyAchievement,
    `/api/v1/achievements/${id}`,
    jwt,
    setMessage,
    setVisible,
    id
  );

  const modal = getErrorModal(setVisible, visible, message);

  function handleSubmit(event) {
    event.preventDefault();

    fetch("/api/v1/achievements" + (achievement.id ? "/" + achievement.id : ""), {
      method: achievement.id ? "PUT" : "POST",
      headers: {
        Authorization: `Bearer ${jwt}`,
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(achievement),
    })
      .then((response) => response.text())
      .then((data) => {
        if (data === "") navigate("/achievements");
        else {
          const json = JSON.parse(data);
          if (json.message) {
            setMessage(json.message);
            setVisible(true);
          } else navigate("/achievements");
        }
      })
      .catch((err) => {
        setMessage(err?.message || "Unexpected error.");
        setVisible(true);
      });
  }

  function handleChange(event) {
    const { name, value } = event.target;
    setAchievement({ ...achievement, [name]: value });
  }

  const isEdit = Boolean(achievement.id);

  return (
    <Container
      fluid
      className="d-flex justify-content-center align-items-center"
      style={{
        minHeight: "100vh",
        backgroundColor: COLORS.appBackground,
        padding: "3rem 1rem",
        fontFamily: "system-ui, -apple-system, sans-serif",
      }}
    >
      <Card
        className="shadow-lg"
        style={{
          maxWidth: "650px",
          width: "100%",
          borderRadius: "1.5rem",
          backgroundColor: COLORS.cardBackground,
          border: `2px solid ${COLORS.emerald}`,
          boxShadow: styles.cardShadow,
        }}
      >
        <div className="p-4">
          <h2
            className="fw-bold text-center mb-4"
            style={{ color: COLORS.emerald, fontSize: "2rem" }}
          >
            {isEdit ? "Edit Achievement" : "Create Achievement"}
          </h2>

          {modal}

          <Form onSubmit={handleSubmit}>
            <div className="mb-3">
              <Label for="name" style={styles.label}>
                Name
              </Label>
              <Input
                type="text"
                required
                name="name"
                id="name"
                value={achievement.name || ""}
                onChange={handleChange}
                style={styles.input}
              />
            </div>

            <div className="mb-3">
              <Label for="description" style={styles.label}>
                Description
              </Label>
              <Input
                type="text"
                required
                name="description"
                id="description"
                value={achievement.description || ""}
                onChange={handleChange}
                style={styles.input}
              />
            </div>

            <div className="mb-3">
              <Label for="badgeImage" style={styles.label}>
                Badge Image URL
              </Label>
              <Input
                type="text"
                name="badgeImage"
                id="badgeImage"
                value={achievement.badgeImage || ""}
                onChange={handleChange}
                style={styles.input}
              />
            </div>

            <div className="mb-3">
              <Label for="metric" style={styles.label}>
                Metric
              </Label>
              <Input
                type="select"
                required
                name="metric"
                id="metric"
                value={achievement.metric || ""}
                onChange={handleChange}
                style={styles.input}
              >
                <option value="GAMES_PLAYED">GAMES_PLAYED</option>
                <option value="VICTORIES">VICTORIES</option>
                <option value="TOTAL_PLAY_TIME">TOTAL_PLAY_TIME</option>
              </Input>
            </div>

            <div className="mb-4">
              <Label for="threshold" style={styles.label}>
                Threshold
              </Label>
              <Input
                type="number"
                required
                name="threshold"
                id="threshold"
                value={achievement.threshold ?? ""}
                onChange={handleChange}
                style={styles.input}
              />
            </div>

            <div className="d-flex gap-3 justify-content-center">
              <Button
                type="submit"
                style={{
                  backgroundColor: COLORS.emerald,
                  borderColor: COLORS.emerald,
                  padding: "0.75rem 2rem",
                  borderRadius: "0.75rem",
                  fontWeight: 900,
                  boxShadow: styles.buttonShadow,
                  border: "none",
                  color: COLORS.appBackground,
                }}
              >
                Save
              </Button>

              <Button
                tag={Link}
                to="/achievements"
                style={{
                  backgroundColor: COLORS.borderGray,
                  borderColor: COLORS.borderGray,
                  padding: "0.75rem 2rem",
                  borderRadius: "0.75rem",
                  fontWeight: 900,
                  border: "none",
                  color: COLORS.textPrimary,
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