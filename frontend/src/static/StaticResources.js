

export const COLORS = {
    appBackground: "#1a1d29",
    cardBackground: "#2d3748",
    emerald: "#10b981",
    emeraldHover: "#34d399",
    indigo: "#6366f1",
    indigoHover: "#818cf8",
    lightGrayText: "#d1d5db",
    iconBackground: "#4a5568",
    footerText: "#6b7280",
    red: '#ef4444',
};

export const EMPTY_GAME = {
    id: 0,
    name: "",
    start: null,
    finish: null,
    password: null,
    creator: {
        id: 0,
        username: "",
        emailAdress: "",
        age: 0,
        joinDate: "",
        nationality: "",
        authority: { id: 0, authority: "" }
    },
    players: [],
    phase: "LOBBY",
    round: 0,
    placementRound: 0,
    startPlayerIndex: 0,
    currentPerformIndex: 0,
    sectors: [],
    scoredSectorIds: [],
};
