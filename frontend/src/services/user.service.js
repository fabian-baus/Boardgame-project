import tokenService from "./token.service";

const API_URL = "/api/v1/users";

class UserService {
    getAuthHeaders() {
        return {
            "Authorization": `Bearer ${tokenService.getLocalAccessToken()}`,
            "Content-Type": "application/json"
        };
    }

    async getAllUsers() {
        const res = await fetch(API_URL, {
            headers: this.getAuthHeaders(),
        });

        if (!res.ok) {
            throw new Error("Failed to load users");
        }

        return res.json();
    }

    async getUserById(id) {
        const res = await fetch(`${API_URL}/${id}`, {
            headers: this.getAuthHeaders(),
        });

        if (!res.ok) {
            throw new Error("Failed to load user");
        }

        return res.json();
    }

    async searchUsers(username) {
        const res = await fetch(`${API_URL}/search?username=${encodeURIComponent(username)}`, {
            headers: this.getAuthHeaders(),
        });

        if (!res.ok) {
            throw new Error("Failed to search users");
        }

        return res.json();
    }

    async createUser(userData) {
        const res = await fetch(API_URL, {
            method: "POST",
            headers: this.getAuthHeaders(),
            body: JSON.stringify(userData),
        });

        if (!res.ok) {
            if (res.status === 409) {
                throw new Error("Username already exists");
            }
            throw new Error("Failed to create user");
        }

        return res.json();
    }

    async updateUser(id, userData) {
        const res = await fetch(`${API_URL}/${id}`, {
            method: "PUT",
            headers: this.getAuthHeaders(),
            body: JSON.stringify(userData),
        });

        if (!res.ok) {
            if (res.status === 409) {
                throw new Error("Username already exists");
            }
            throw new Error("Failed to update user");
        }

        return res.json();
    }

    async deleteUser(id) {
        const res = await fetch(`${API_URL}/${id}`, {
            method: "DELETE",
            headers: this.getAuthHeaders(),
        });

        if (!res.ok) {
            throw new Error("Failed to delete user");
        }
    }

    async getAuthorities() {
        const res = await fetch(`${API_URL}/authorities`, {
            headers: this.getAuthHeaders(),
        });

        if (!res.ok) {
            throw new Error("Failed to load authorities");
        }

        return res.json();
    }
}
const userService = new UserService();
export default userService;
