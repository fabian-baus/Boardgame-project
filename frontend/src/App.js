import React from "react";
import { Route, Routes } from "react-router-dom";
import jwt_decode from "jwt-decode";
import { ErrorBoundary } from "react-error-boundary";
import GameLayout from "./layout/GameLayout";
import Home from "./home";
import PrivateRoute from "./privateRoute";
import Register from "./auth/register";
import Login from "./auth/login";
import Logout from "./auth/logout";
import PlanList from "./public/plan";
import tokenService from "./services/token.service";
import UserListAdmin from "./admin/users/UserListAdmin";
import UserEditAdmin from "./admin/users/UserEditAdmin";
import SwaggerDocs from "./public/swagger";
import DeveloperList from "./developers";
import AchievementList from "./achievements/achievementList";
import AchievementEdit from "./achievements/achievementEdit";
import MatchList from "./match/MatchList";
import GameDashboard from "./Game/PreGame/gameDashboard";
import Profile from "./profile/profile";
import CreateGame from "./Game/PreGame/createGame";
import GamePlayingContainer from "./Game/View/GamePlayingContainer";
import GameLobby from "./Game/PreGame/gameLobby";
import ChatPage from "./chat/ChatPage";
import Friends from "./friends/Friends";
import GameViewContainer from "./Game/View/GameViewContainer";
import StatisticsPage from "./statistics/StatisticsPage";
import NotificationsPage from "./notifications/NotificationsPage";
import GameInvitesPage from "./invites/GameInvitesPage";
import MyAchievements from "./achievements/MyAchievements";
import { Toaster } from 'sonner';


function ErrorFallback({ error, resetErrorBoundary }) {
    return (
        <div role="alert">
            <p>Something went wrong:</p>
            <pre>{error.message}</pre>
            <button onClick={resetErrorBoundary}>Try again</button>
        </div>
    )
}

function App() {
    const jwt = tokenService.getLocalAccessToken();
    let roles = []
    if (jwt) {
        roles = getRolesFromJWT(jwt);
    }

    function getRolesFromJWT(jwt) {
        return jwt_decode(jwt).authorities;
    }

    let adminRoutes = <></>;
    let playerRoutes = <></>;
    let userRoutes = <></>;
    let vetRoutes = <></>;
    let publicRoutes = <></>;

    console.log("AppNavbar Roles:", roles);

    roles.forEach((role) => {
        if (role === "ADMIN") {
            adminRoutes = (
                <>
                    <Route path="/users" exact={true} element={<PrivateRoute><UserListAdmin /></PrivateRoute>} />
                    <Route path="/users/new" exact={true}
                        element={<PrivateRoute><UserEditAdmin /></PrivateRoute>} />
                    <Route path="/users/:id" exact={true}
                        element={<PrivateRoute><UserEditAdmin /></PrivateRoute>} />
                    <Route path="/developers" exact={true} element={<PrivateRoute><DeveloperList /></PrivateRoute>} />
                    <Route path="/achievements" exact={true} element={<PrivateRoute><AchievementList /></PrivateRoute>} />
                    <Route path="/achievements/:achievementId" exact={true}
                        element={<PrivateRoute><AchievementEdit /></PrivateRoute>} />
                    <Route path={"/game-lobby/:id"} exact={true} element={<PrivateRoute><GameLobby /></PrivateRoute>} />
                </>)
        }
        if (role === "PLAYER") {
            playerRoutes = (
                <>
                    <Route path={"/matches/new"} exact={true} element={<PrivateRoute><CreateGame /></PrivateRoute>} />
                    <Route path={"/game-lobby/:id"} exact={true} element={<PrivateRoute><GameLobby /></PrivateRoute>} />
                    <Route path="/statistics" exact={true} element={<PrivateRoute><StatisticsPage /></PrivateRoute>} />
                </>)
        }
    })
    if (!jwt) {
        publicRoutes = (
            <>
                <Route path="/register" element={<Register />} />
                <Route path="/login" element={<Login />} />
            </>
        )
    } else {
        userRoutes = (
            <>
                {/* <Route path="/dashboard" element={<PrivateRoute><Dashboard /></PrivateRoute>} /> */}
                <Route path="/logout" element={<Logout />} />
                <Route path="/login" element={<Login />} />
                <Route path="/matches" element={<PrivateRoute><MatchList /></PrivateRoute>} />
                <Route path="/game_dashboard" element={<PrivateRoute><GameDashboard /></PrivateRoute>} />
                <Route path="/profile" exact={true} element={<PrivateRoute><Profile /></PrivateRoute>} />
                <Route path="/game/:id" element={<GamePlayingContainer />} />
                <Route path="/viewMatch/:id" element={<GameViewContainer />} />
                <Route path="/chat" element={<PrivateRoute><ChatPage /></PrivateRoute>} />
                <Route path="/my-achievements" element={<PrivateRoute><MyAchievements /></PrivateRoute>} />
                <Route path="/friends" element={<PrivateRoute><Friends /></PrivateRoute>} />
                <Route path="/notifications" element={<PrivateRoute><NotificationsPage /></PrivateRoute>} />
                <Route path="/game-invites" element={<PrivateRoute><GameInvitesPage /></PrivateRoute>} />
            </>
        )
    }

    return (
        <div>
            <Toaster richColors position="top-right" 
                    toastOptions={{
                        style: {
                            width: '400px',   
                            fontSize: '18px',  
                            padding: '20px',   
                        },}}/>
            <ErrorBoundary FallbackComponent={ErrorFallback}>
                <GameLayout roles={roles}>
                    <Routes>
                        <Route path="/" exact={true} element={<Home />} />
                        <Route path="/plans" element={<PlanList />} />
                        <Route path="/docs" element={<SwaggerDocs />} />
                        {publicRoutes}
                        {userRoutes}
                        {adminRoutes}
                        {playerRoutes}
                        {vetRoutes}
                    </Routes>
                </GameLayout>
            </ErrorBoundary>
        </div>
    );
}

export default App;
