import tokenService from "./token.service";

const API_URL = "/api/v1/notifications";

class NotificationService {
    getAuthHeaders() {
        const token = tokenService.getLocalAccessToken();
        return {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
        };
    }

    async getAll() {
        const res = await fetch(API_URL, {
            method: "GET",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to load notifications");
        return res.json();
    }

    async getUnreadCount() {
        const res = await fetch(`${API_URL}/unread-count`, {
            method: "GET",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to load unread count");
        return res.json();
    }

    async markRead(id) {
        const res = await fetch(`${API_URL}/${id}/read`, {
            method: "POST",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to mark as read");
    }

    async markAllRead() {
        const res = await fetch(`${API_URL}/read-all`, {
            method: "POST",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to mark all as read");
    }

    async delete(id) {
        const res = await fetch(`${API_URL}/${id}`, {
            method: "DELETE",
            headers: this.getAuthHeaders(),
        });
        if (!res.ok) throw new Error("Failed to delete notification");
    }
}

export default new NotificationService();
