import tokenService from "./token.service";

const API_URL = "/api/v1/chat";

class ChatService {
    getAuthHeaders() {
        const token = tokenService.getLocalAccessToken();
        return {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
        };
    }

    async getGlobal() {
        const res = await fetch(API_URL, {
            method: "GET",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to load global messages");
        return res.json();
    }

    async sendGlobal(content) {
        const res = await fetch(API_URL, {
            method: "POST",
            headers: this.getAuthHeaders(),
            body: JSON.stringify({ content }),
        });
        if (!res.ok) throw new Error("Failed to send global message");
        return res.json();
    }

    async getPrivate(otherUsername) {
        const res = await fetch(
            `${API_URL}/private/${encodeURIComponent(otherUsername)}`,
            {
                method: "GET",
                headers: this.getAuthHeaders(),
            }
        );
        if (!res.ok) throw new Error("Failed to load private messages");
        return res.json();
    }

    async sendPrivate(otherUsername, content) {
        const res = await fetch(
            `${API_URL}/private/${encodeURIComponent(otherUsername)}`,
            {
                method: "POST",
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ content }),
            }
        );
        if (!res.ok) throw new Error("Failed to send private message");
        return res.json();
    }
    async getMatchMessages(matchId) {
        const res = await fetch(`${API_URL}/match/${matchId}`, {
            method: "GET",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to load global messages");
        return res.json();
    }

    async sendMatchMessages(matchId, content) {
        const res = await fetch(
            `${API_URL}/match/${matchId}`,
            {
                method: "POST",
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ content }),
            }
        );
        if (!res.ok) throw new Error("Failed to send private message");
        return res.json();
    }
}

export default new ChatService();
