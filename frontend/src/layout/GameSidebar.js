import React, { useState, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { ChartBarIcon } from '@heroicons/react/24/outline';
import tokenService from '../services/token.service';
import jwt_decode from "jwt-decode";
import {
    HomeIcon,
    ArrowRightOnRectangleIcon,
    UserPlusIcon,
    RectangleStackIcon,
    TrophyIcon,
    UserGroupIcon,
    ChatBubbleLeftRightIcon,
    BookOpenIcon,
    CurrencyDollarIcon,
    UsersIcon,
    CodeBracketIcon,
    ChevronRightIcon,
    ChevronDownIcon,
    UserCircleIcon,
    ArrowLeftOnRectangleIcon,
    BellIcon,
    EnvelopeIcon
} from '@heroicons/react/24/outline';
import './GameSidebar.css';
import notificationService from '../services/notification.service';
import gameInviteService from '../services/gameInvite.service';

function GameSidebar({ roles = [] }) {
    const [username, setUsername] = useState("");
    const [moreExpanded, setMoreExpanded] = useState(false);
    const [unreadCount, setUnreadCount] = useState(0);
    const [unreadInvitesCount, setUnreadInvitesCount] = useState(0);
    const jwt = tokenService.getLocalAccessToken();
    const location = useLocation();

    useEffect(() => {
        if (jwt) {
            setUsername(jwt_decode(jwt).sub);
            loadUnreadCount();
            loadUnreadInvitesCount();
        }
    }, [jwt]);

    useEffect(() => {
        if (jwt) {
            const interval = setInterval(() => {
                loadUnreadCount();
                loadUnreadInvitesCount();
            }, 30000);
            return () => clearInterval(interval);
        }
    }, [jwt]);

    const loadUnreadCount = async () => {
        try {
            const data = await notificationService.getUnreadCount();
            setUnreadCount(data.count);
        } catch (err) {
            console.error("Failed to load unread count", err);
        }
    };

    const loadUnreadInvitesCount = async () => {
        try {
            const invites = await gameInviteService.getMyInvites();
            const pending = invites.filter(inv => inv.status === 'PENDING').length;
            setUnreadInvitesCount(pending);
        } catch (err) {
            console.error("Failed to load unread invites count", err);
        }
    };

    const isActive = (path) => {
        return location.pathname === path;
    };

    const toggleMore = () => {
        setMoreExpanded(!moreExpanded);
    };

    // Check if user has ADMIN or PLAYER roles
    const isAdmin = roles.includes("ADMIN");
    const isPlayer = roles.includes("PLAYER");

    return (
        <div className="game-sidebar">
            {/* Logo Section */}
            <div className="sidebar-header">
                <Link to="/" className="sidebar-logo">
                    <span>Pocket Imperium</span>
                </Link>
            </div>

            {/* Main Navigation */}
            <nav className="sidebar-nav">
                {!jwt ? (
                    // Public Navigation
                    <>
                        <Link to="/" className={`sidebar-item ${isActive('/') ? 'active' : ''}`}>
                            <HomeIcon className="sidebar-icon" />
                            <span className="sidebar-label">Home</span>
                        </Link>
                        <Link to="/login" className={`sidebar-item ${isActive('/login') ? 'active' : ''}`}>
                            <ArrowRightOnRectangleIcon className="sidebar-icon" />
                            <span className="sidebar-label">Login</span>
                        </Link>
                        <Link to="/register" className={`sidebar-item ${isActive('/register') ? 'active' : ''}`}>
                            <UserPlusIcon className="sidebar-icon" />
                            <span className="sidebar-label">Register</span>
                        </Link>
                    </>
                ) : (
                    // Authenticated Navigation
                    <>
                        <Link to="/" className={`sidebar-item ${isActive('/') ? 'active' : ''}`}>
                            <HomeIcon className="sidebar-icon" />
                            <span className="sidebar-label">Dashboard</span>
                        </Link>
                        <Link to="/matches" className={`sidebar-item ${isActive('/matches') ? 'active' : ''}`}>
                            <RectangleStackIcon className="sidebar-icon" />
                            <span className="sidebar-label">Matches</span>
                        </Link>
                        <Link to="/game_dashboard" className={`sidebar-item ${isActive('/game_dashboard') ? 'active' : ''}`}>
                            <RectangleStackIcon className="sidebar-icon" />
                            <span className="sidebar-label">Games</span>
                        </Link>
                        <Link to="/friends" className={`sidebar-item ${isActive('/friends') ? 'active' : ''}`}>
                            <UserGroupIcon className="sidebar-icon" />
                            <span className="sidebar-label">Friends</span>
                        </Link>
                        <Link to="/chat" className={`sidebar-item ${isActive('/chat') ? 'active' : ''}`}>
                            <ChatBubbleLeftRightIcon className="sidebar-icon" />
                            <span className="sidebar-label">Chat</span>
                        </Link>
                        <Link to="/notifications" className={`sidebar-item ${isActive('/notifications') ? 'active' : ''}`}>
                            <BellIcon className="sidebar-icon" />
                            <span className="sidebar-label">
                                Notifications
                                {unreadCount > 0 && (
                                    <span style={{
                                        marginLeft: '8px',
                                        backgroundColor: '#f44336',
                                        color: 'white',
                                        padding: '2px 6px',
                                        borderRadius: '10px',
                                        fontSize: '12px',
                                        fontWeight: 'bold'
                                    }}>
                                        {unreadCount}
                                    </span>
                                )}
                            </span>
                        </Link>
                        <Link to="/my-achievements" className={`sidebar-item ${isActive('/my-achievements') ? 'active' : ''}`}>
                            <TrophyIcon className="sidebar-icon" />
                            <span className="sidebar-label">My Achievements</span>
                        </Link>
                        <Link to="/game-invites" className={`sidebar-item ${isActive('/game-invites') ? 'active' : ''}`}>
                            <EnvelopeIcon className="sidebar-icon" />
                            <span className="sidebar-label">
                                Game Invites
                                {unreadInvitesCount > 0 && (
                                    <span style={{
                                        marginLeft: '8px',
                                        backgroundColor: '#f44336',
                                        color: 'white',
                                        padding: '2px 6px',
                                        borderRadius: '10px',
                                        fontSize: '12px',
                                        fontWeight: 'bold'
                                    }}>
                                        {unreadInvitesCount}
                                    </span>
                                )}
                            </span>
                        </Link>
                        {isPlayer && (
                            <>
                                <Link to="/statistics" className={`sidebar-item ${isActive('/statistics') ? 'active' : ''}`}>
                                    <ChartBarIcon className="sidebar-icon" />
                                    <span className="sidebar-label">Statistics</span>
                                </Link>
                            </>
                        )}
                    </>
                )}
            </nav>

            {/* More Section */}
            <div className="sidebar-more">
                <button className="sidebar-more-toggle" onClick={toggleMore}>
                    {moreExpanded ? (
                        <ChevronDownIcon className="sidebar-icon" />
                    ) : (
                        <ChevronRightIcon className="sidebar-icon" />
                    )}
                    <span className="sidebar-label">More</span>
                </button>
                {moreExpanded && (
                    <div className="sidebar-more-content">
                        <Link to="/docs" className={`sidebar-item small ${isActive('/docs') ? 'active' : ''}`}>
                            <BookOpenIcon className="sidebar-icon" />
                            <span className="sidebar-label">Docs</span>
                        </Link>
                        <Link to="/plans" className={`sidebar-item small ${isActive('/plans') ? 'active' : ''}`}>
                            <CurrencyDollarIcon className="sidebar-icon" />
                            <span className="sidebar-label">Pricing Plans</span>
                        </Link>
                        {isAdmin && (
                            <>
                                <Link to="/users" className={`sidebar-item small ${isActive('/users') ? 'active' : ''}`}>
                                    <UsersIcon className="sidebar-icon" />
                                    <span className="sidebar-label">Users</span>
                                </Link>
                                <Link to="/developers" className={`sidebar-item small ${isActive('/developers') ? 'active' : ''}`}>
                                    <CodeBracketIcon className="sidebar-icon" />
                                    <span className="sidebar-label">Developers</span>
                                </Link>
                                <Link to="/achievements" className={`sidebar-item small ${isActive('/achievements') ? 'active' : ''}`}>
                                    <TrophyIcon className="sidebar-icon" />
                                    <span className="sidebar-label">Achievements</span>
                                </Link>
                            </>
                        )}
                    </div>
                )}
            </div>

            {/* User Section */}
            {jwt && (
                <div className="sidebar-user">
                    <Link to="/profile" className={`sidebar-item ${isActive('/profile') ? 'active' : ''}`}>
                        <UserCircleIcon className="sidebar-icon" />
                        <span className="sidebar-label">{username}</span>
                    </Link>
                    <Link to="/logout" className="sidebar-item logout">
                        <ArrowLeftOnRectangleIcon className="sidebar-icon" />
                        <span className="sidebar-label">Logout</span>
                    </Link>
                </div>
            )}
        </div>
    );
}

export default GameSidebar;
