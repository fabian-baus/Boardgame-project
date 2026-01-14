import { Table, Button } from "reactstrap";
import { Link } from "react-router-dom";
import { useState } from "react";

import useFetchState from "../util/useFetchState";
import tokenService from "../services/token.service";
import deleteFromList from "../util/deleteFromList";
import getErrorModal from "../util/getErrorModal";
import { COLORS } from "../static/StaticResources";

const jwt = tokenService.getLocalAccessToken();
const imgNotFound = "https://cdn-icons-png.flaticon.com/512/5778/5778223.png";

export default function AchievementList() {
  const [alerts, setAlerts] = useState([]);
  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);

  const [achievements, setAchievements] = useFetchState(
    [],
    "/api/v1/achievements",
    jwt
  );

  const modal = getErrorModal(setVisible, visible, message);

  const rows = achievements.map((a) => (
    <tr
      key={a.id}
      style={{
        backgroundColor: COLORS.cardBackground,
        borderBottom: `1px solid ${COLORS.borderGray}`,
      }}
    >
      <td style={cellStyle(true)}>{a.name}</td>
      <td style={cellStyle()}>{a.description}</td>
      <td style={cellStyle()}>
        <img
          src={a.badgeImage || imgNotFound}
          alt={a.name}
          width="40"
        />
      </td>
      <td style={cellStyle()}>{a.threshold}</td>
      <td style={cellStyle()}>{a.metric}</td>
      <td style={cellStyle()}>
        <div className="d-flex gap-2 justify-content-center">
          <Button
            size="sm"
            tag={Link}
            to={`/achievements/${a.id}`}
            style={{
              backgroundColor: COLORS.indigo,
              border: "none",
              fontWeight: "bold",
            }}
          >
            Edit
          </Button>
          <Button
            size="sm"
            style={{
              backgroundColor: COLORS.danger,
              border: "none",
              fontWeight: "bold",
            }}
            onClick={() =>
              deleteFromList(
                `/api/v1/achievements/${a.id}`,
                a.id,
                [achievements, setAchievements],
                [alerts, setAlerts],
                setMessage,
                setVisible
              )
            }
          >
            Delete
          </Button>
        </div>
      </td>
    </tr>
  ));

  return (
    <div
      style={{
        minHeight: "100vh",
        padding: "3rem",
        backgroundColor: COLORS.appBackground,
      }}
    >
      <div
        style={{
          backgroundColor: COLORS.cardBackground,
          borderRadius: "1.5rem",
          border: `2px solid ${COLORS.emerald}`,
          padding: "2rem",
        }}
      >
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h1 style={{ color: COLORS.emerald, fontWeight: "bold" }}>
            Achievements
          </h1>

          <Button
            tag={Link}
            to="/achievements/new"
            style={{
              backgroundColor: COLORS.emerald,
              border: "none",
              fontWeight: "bold",
            }}
          >
            + Create Achievement
          </Button>
        </div>

        {alerts.map((a) => a.alert)}
        {modal}

        <Table
          aria-label="achievements"
          responsive
          style={{
            backgroundColor: "transparent",
            color: COLORS.lightGrayText,
            borderCollapse: "collapse",
          }}
        >
          <thead>
            <tr style={{ borderBottom: `2px solid ${COLORS.borderGray}` }}>
              <th style={headerStyle}>Name</th>
              <th style={headerStyle}>Description</th>
              <th style={headerStyle}>Badge</th>
              <th style={headerStyle}>Threshold</th>
              <th style={headerStyle}>Metric</th>
              <th style={headerStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>{rows}</tbody>
        </Table>
      </div>
    </div>
  );
}

/* ---------- styles ---------- */

const headerStyle = {
  backgroundColor: "transparent",
  color: COLORS.emerald,
  fontWeight: "bold",
  textAlign: "center",
  padding: "1rem",
};

const cellStyle = (highlight = false) => ({
  backgroundColor: "transparent",
  color: highlight ? COLORS.emerald : COLORS.lightGrayText,
  fontWeight: highlight ? "bold" : "normal",
  textAlign: "center",
  padding: "1rem",
});