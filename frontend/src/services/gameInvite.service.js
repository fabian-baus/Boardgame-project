import tokenService from "./token.service";

const API_URL = "/api/v1/game-invites";

class GameInviteService {
    getAuthHeaders() {
        const token = tokenService.getLocalAccessToken();
        return {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
        };
    }

    async getMyInvites() {
        const res = await fetch(API_URL, {
            method: "GET",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to load invites");
        return res.json();
    }

    async sendInvite(recipientUsername, matchId, password) {
        const res = await fetch(API_URL, {
            method: "POST",
            headers: this.getAuthHeaders(),
            body: JSON.stringify({ recipientUsername, matchId, password }),
        });
        if (!res.ok) throw new Error("Failed to send invite");
        return res.json();
    }

    async acceptInvite(inviteId) {
        const res = await fetch(`${API_URL}/${inviteId}/accept`, {
            method: "POST",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to accept invite");
        return res.json();
    }

    async declineInvite(inviteId) {
        const res = await fetch(`${API_URL}/${inviteId}/decline`, {
            method: "POST",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to decline invite");
        return res.json();
    }
}

export default new GameInviteService();
