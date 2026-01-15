import tokenService from "./token.service";

const API_URL = "/api/v1/achievements/me";

class AchievementMeService {
  getAuthHeaders() {
    const token = tokenService.getLocalAccessToken();
    return {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    };
  }

  async getMyAchievements() {
    const res = await fetch(API_URL, {
      method: "GET",
      headers: this.getAuthHeaders(),
    });
    if (!res.ok) throw new Error("Failed to load my achievements");
    return res.json();
  }
}

export default new AchievementMeService();