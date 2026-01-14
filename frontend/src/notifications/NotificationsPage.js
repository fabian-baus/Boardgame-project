import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Container, Card, Button, ListGroup, ListGroupItem } from 'reactstrap';
import notificationService from '../services/notification.service';
import { COLORS } from '../static/StaticResources';

const customStyles = {
    cardShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.3)',
    buttonShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.3)',
};

function NotificationsPage() {
    const [notifications, setNotifications] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const navigate = useNavigate();

    useEffect(() => {
        loadNotifications();
    }, []);

    const loadNotifications = async () => {
        try {
            setLoading(true);
            const data = await notificationService.getAll();
            setNotifications(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const handleMarkRead = async (id) => {
        try {
            await notificationService.markRead(id);
            setNotifications(notifications.map(n => 
                n.id === id ? { ...n, read: true } : n
            ));
        } catch (err) {
            setError(err.message);
        }
    };

    const handleMarkAllRead = async () => {
        try {
            await notificationService.markAllRead();
            setNotifications(notifications.map(n => ({ ...n, read: true })));
        } catch (err) {
            setError(err.message);
        }
    };

    const handleDelete = async (id) => {
        try {
            await notificationService.delete(id);
            setNotifications(notifications.filter(n => n.id !== id));
        } catch (err) {
            setError(err.message);
        }
    };

    const handleNotificationClick = (notification) => {
        if (!notification.read) {
            handleMarkRead(notification.id);
        }
        if (notification.link) {
            navigate(notification.link);
        }
    };

    if (loading) return (
        <Container 
            fluid 
            className="d-flex justify-content-center align-items-center"
            style={{ minHeight: '100vh', backgroundColor: COLORS.appBackground, padding: '3rem' }}
        >
            <p style={{ color: COLORS.lightGrayText }}>Loading...</p>
        </Container>
    );

    if (error) return (
        <Container 
            fluid 
            className="d-flex justify-content-center align-items-center"
            style={{ minHeight: '100vh', backgroundColor: COLORS.appBackground, padding: '3rem' }}
        >
            <p style={{ color: COLORS.danger }}>Error: {error}</p>
        </Container>
    );

    const unreadNotifications = notifications.filter(n => !n.read);
    const readNotifications = notifications.filter(n => n.read);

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
                    maxWidth: '1000px',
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
                            Notifications
                        </h1>
                        {unreadNotifications.length > 0 && (
                            <Button
                                onClick={handleMarkAllRead}
                                style={{
                                    backgroundColor: COLORS.emerald,
                                    borderColor: COLORS.emerald,
                                    padding: '0.5rem 1rem',
                                    borderRadius: '0.75rem',
                                    fontWeight: 'bold',
                                    boxShadow: customStyles.buttonShadow,
                                }}
                            >
                                Mark All Read
                            </Button>
                        )}
                    </div>

                    {notifications.length === 0 ? (
                        <p className="text-center" style={{ color: COLORS.lightGrayText, padding: '3rem' }}>
                            No notifications
                        </p>
                    ) : (
                        <>
                            {unreadNotifications.length > 0 && (
                                <>
                                    <h5 className="mb-3" style={{ color: COLORS.emerald }}>
                                        Unread ({unreadNotifications.length})
                                    </h5>
                                    <ListGroup className="mb-4">
                                        {unreadNotifications.map(notification => (
                                            <NotificationItem
                                                key={notification.id}
                                                notification={notification}
                                                onMarkRead={handleMarkRead}
                                                onDelete={handleDelete}
                                                onClick={handleNotificationClick}
                                            />
                                        ))}
                                    </ListGroup>
                                </>
                            )}

                            {readNotifications.length > 0 && (
                                <>
                                    <h5 className="mb-3" style={{ color: COLORS.lightGrayText }}>
                                        Read
                                    </h5>
                                    <ListGroup>
                                        {readNotifications.map(notification => (
                                            <NotificationItem
                                                key={notification.id}
                                                notification={notification}
                                                onMarkRead={handleMarkRead}
                                                onDelete={handleDelete}
                                                onClick={handleNotificationClick}
                                            />
                                        ))}
                                    </ListGroup>
                                </>
                            )}
                        </>
                    )}
                </div>
            </Card>
        </Container>
    );
}

function NotificationItem({ notification, onMarkRead, onDelete, onClick }) {
    const [isHovered, setIsHovered] = useState(false);

    return (
        <ListGroupItem
            style={{
                backgroundColor: COLORS.cardBackground,
                borderColor: notification.read ? COLORS.borderGray : COLORS.emerald,
                borderLeft: notification.read ? `1px solid ${COLORS.borderGray}` : `4px solid ${COLORS.emerald}`,
                marginBottom: '0.75rem',
                borderRadius: '0.75rem',
                padding: '1rem',
                cursor: 'pointer',
                transition: 'transform 0.2s, box-shadow 0.2s',
                transform: isHovered ? 'scale(1.01)' : 'scale(1)',
                boxShadow: isHovered ? '0 4px 12px rgba(0, 0, 0, 0.15)' : 'none',
            }}
            onMouseEnter={() => setIsHovered(true)}
            onMouseLeave={() => setIsHovered(false)}
        >
            <div className="d-flex justify-content-between align-items-start">
                <div 
                    className="flex-grow-1"
                    onClick={() => onClick(notification)}
                >
                    <div className="d-flex align-items-center gap-2 mb-2">
                        <strong style={{ color: COLORS.emerald, fontSize: '1.1rem' }}>
                            {notification.title}
                        </strong>
                        {!notification.read && (
                            <span
                                style={{
                                    backgroundColor: COLORS.emerald,
                                    color: COLORS.appBackground,
                                    padding: '0.15rem 0.5rem',
                                    borderRadius: '0.75rem',
                                    fontSize: '0.75rem',
                                    fontWeight: 'bold',
                                }}
                            >
                                NEW
                            </span>
                        )}
                    </div>
                    <p className="mb-2" style={{ color: COLORS.lightGrayText }}>
                        {notification.message}
                    </p>
                    <small style={{ color: COLORS.borderGray }}>
                        {new Date(notification.createdAt).toLocaleString()}
                    </small>
                </div>
                <div className="d-flex gap-2 ms-3">
                    {!notification.read && (
                        <Button
                            size="sm"
                            onClick={(e) => {
                                e.stopPropagation();
                                onMarkRead(notification.id);
                            }}
                            style={{
                                backgroundColor: COLORS.indigo,
                                borderColor: COLORS.indigo,
                                padding: '0.4rem 0.8rem',
                                fontSize: '0.85rem',
                            }}
                        >
                            Mark Read
                        </Button>
                    )}
                    <Button
                        size="sm"
                        onClick={(e) => {
                            e.stopPropagation();
                            onDelete(notification.id);
                        }}
                        style={{
                            backgroundColor: COLORS.danger,
                            borderColor: COLORS.danger,
                            padding: '0.4rem 0.8rem',
                            fontSize: '0.85rem',
                        }}
                    >
                        Delete
                    </Button>
                </div>
            </div>
        </ListGroupItem>
    );
}

export default NotificationsPage;
