import { useState } from "react";
import { Link } from "react-router-dom";
import { Button, Container, Card, Table, Alert } from "reactstrap";
import tokenService from "../../services/token.service";
import { COLORS } from "../../static/StaticResources";
import deleteFromList from "../../util/deleteFromList";
import getErrorModal from "../../util/getErrorModal";
import useFetchState from "../../util/useFetchState";
import "./UserListAdmin.css";

const jwt = tokenService.getLocalAccessToken();

const customStyles = {
  cardShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.3)',
  buttonShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.3)',
};

export default function UserListAdmin() {
  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);
  const [users, setUsers] = useFetchState(
    [],
    `/api/v1/users`,
    jwt,
    setMessage,
    setVisible
  );
  const [alerts, setAlerts] = useState([]);
  const [hoveredRow, setHoveredRow] = useState(null);

  const handleDelete = (userId) => {
    deleteFromList(
      `/api/v1/users/${userId}`,
      userId,
      [users, setUsers],
      [alerts, setAlerts],
      setMessage,
      setVisible
    );
  };

  const userList = users.map((user, index) => {
    const isHovered = hoveredRow === index;
    return (
      <tr 
        key={user.id}
        onMouseEnter={() => setHoveredRow(index)}
        onMouseLeave={() => setHoveredRow(null)}
        style={{
          backgroundColor: isHovered ? COLORS.elevatedBackground : 'transparent',
          transition: 'all 0.2s ease',
          borderLeft: `4px solid ${COLORS.emerald}`,
          borderBottom: `1px solid ${COLORS.borderGray}`,
        }}
      >
        <td style={{ color: COLORS.emerald, fontWeight: 'bold', padding: '1rem' }}>
          {user.username}
        </td>
        <td style={{ color: COLORS.lightGrayText, padding: '1rem' }}>
          {user.emailAddress || '-'}
        </td>
        <td style={{ color: COLORS.lightGrayText, padding: '1rem' }}>
          {user.age || '-'}
        </td>
        <td style={{ color: COLORS.lightGrayText, padding: '1rem' }}>
          {user.nationality || '-'}
        </td>
        <td style={{ padding: '1rem' }}>
          <span
            style={{
              backgroundColor: user.authority?.authority === 'ADMIN' ? COLORS.danger : COLORS.indigo,
              color: 'white',
              padding: '0.35rem 0.75rem',
              borderRadius: '0.5rem',
              fontSize: '0.85rem',
              fontWeight: 'bold',
            }}
          >
            {user.authority?.authority || '-'}
          </span>
        </td>
        <td style={{ padding: '1rem' }}>
          <div className="d-flex gap-2">
            <Button
              size="sm"
              color="primary"
              aria-label={"edit-" + user.id}
              tag={Link}
              to={"/users/" + user.id}
              style={{
                backgroundColor: COLORS.indigo,
                borderColor: COLORS.indigo,
                borderRadius: '0.5rem',
                padding: '0.4rem 0.8rem',
                fontWeight: 'bold',
                boxShadow: isHovered ? '0 4px 8px rgba(0, 0, 0, 0.2)' : 'none',
              }}
            >
              Edit
            </Button>
            <Button
              size="sm"
              color="danger"
              aria-label={"delete-" + user.id}
              onClick={() => handleDelete(user.id)}
              style={{
                backgroundColor: COLORS.danger,
                borderColor: COLORS.danger,
                borderRadius: '0.5rem',
                padding: '0.4rem 0.8rem',
                fontWeight: 'bold',
                boxShadow: isHovered ? '0 4px 8px rgba(0, 0, 0, 0.2)' : 'none',
              }}
            >
              Delete
            </Button>
          </div>
        </td>
      </tr>
    );
  });

  const modal = getErrorModal(setVisible, visible, message);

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
          maxWidth: '1400px',
          width: '100%',
          borderRadius: '1.5rem',
          backgroundColor: COLORS.cardBackground,
          border: `2px solid ${COLORS.emerald}`,
          boxShadow: customStyles.cardShadow,
        }}
      >
        <div className="p-4">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h1 className="fw-bold mb-0" style={{ color: COLORS.emerald, fontSize: '2.5rem' }}>
              User Management
            </h1>
            <Button
              color="success"
              tag={Link}
              to="/users/new"
              style={{
                backgroundColor: COLORS.emerald,
                borderColor: COLORS.emerald,
                padding: '0.75rem 1.5rem',
                borderRadius: '0.75rem',
                fontWeight: 'bold',
                fontSize: '1rem',
                boxShadow: customStyles.buttonShadow,
              }}
            >
              + Add User
            </Button>
          </div>

          {alerts.map((a) => a.alert)}
          {modal}

          {users.length === 0 ? (
            <p className="text-center" style={{ color: COLORS.lightGrayText, padding: '3rem' }}>
              No users found
            </p>
          ) : (
            <div style={{ overflowX: 'auto' }}>
              <Table 
                aria-label="users" 
                className="mt-4 admin-users-table"
                style={{
                  backgroundColor: 'transparent',
                  borderCollapse: 'collapse',
                }}
              >
                <thead>
                  <tr style={{ borderBottom: `2px solid ${COLORS.borderGray}` }}>
                    <th style={{ 
                      color: COLORS.emerald, 
                      fontWeight: 'bold',
                      padding: '1rem',
                      backgroundColor: COLORS.cardBackground,
                    }}>
                      Username
                    </th>
                    <th style={{ 
                      color: COLORS.emerald, 
                      fontWeight: 'bold',
                      padding: '1rem',
                      backgroundColor: COLORS.cardBackground,
                    }}>
                      Email
                    </th>
                    <th style={{ 
                      color: COLORS.emerald, 
                      fontWeight: 'bold',
                      padding: '1rem',
                      backgroundColor: COLORS.cardBackground,
                    }}>
                      Age
                    </th>
                    <th style={{ 
                      color: COLORS.emerald, 
                      fontWeight: 'bold',
                      padding: '1rem',
                      backgroundColor: COLORS.cardBackground,
                    }}>
                      Nationality
                    </th>
                    <th style={{ 
                      color: COLORS.emerald, 
                      fontWeight: 'bold',
                      padding: '1rem',
                      backgroundColor: COLORS.cardBackground,
                    }}>
                      Role
                    </th>
                    <th style={{ 
                      color: COLORS.emerald, 
                      fontWeight: 'bold',
                      padding: '1rem',
                      backgroundColor: COLORS.cardBackground,
                    }}>
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody>{userList}</tbody>
              </Table>
            </div>
          )}
        </div>
      </Card>

      {users.length > 0 && (
        <div
          style={{
            position: 'fixed',
            bottom: '2rem',
            right: '2rem',
            backgroundColor: COLORS.elevatedBackground,
            border: `1px solid ${COLORS.emerald}`,
            borderRadius: '0.75rem',
            padding: '0.75rem 1rem',
            boxShadow: customStyles.cardShadow,
          }}
        >
          <span style={{ color: COLORS.emerald, fontWeight: 'bold' }}>
            Total Users: {users.length}
          </span>
        </div>
      )}
    </Container>
  );
}
