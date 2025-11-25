import tokenService from "./token.service";

const API_URL = "/api/v1/users";

class UserService {
    getAuthHeaders() {
        return {
            "Authorization": `Bearer ${tokenService.getLocalAccessToken()}`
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
}
const userService = new UserService();
export default userService;
