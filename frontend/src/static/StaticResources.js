
// Strategy Game Theme Colors - Aligned with CSS Variables
export const COLORS = {
    // Backgrounds
    appBackground: "#0a0e27",        // --bg-primary
    cardBackground: "#1a2235",       // --bg-panel
    sidebarBackground: "#080b1a",    // --bg-sidebar
    elevatedBackground: "#1f2840",   // --bg-elevated
    inputBackground: "#141b2e",      // --bg-input
    
    // Text
    textPrimary: "#e2e8f0",          // --text-primary
    lightGrayText: "#94a3b8",        // --text-secondary (muted gray-blue)
    textMuted: "#64748b",            // --text-muted
    textDim: "#475569",              // --text-dim
    
    // Accent (Muted teal/cyan)
    emerald: "#4dd9c0",              // --accent-primary
    emeraldHover: "#3bc4ad",         // --accent-hover
    accentMuted: "rgba(77, 217, 192, 0.12)",  // --accent-muted
    
    // Status colors
    success: "#10b981",              // --status-success
    warning: "#f59e0b",              // --status-warning
    red: "#ef4444",                  // --status-danger
    danger: "#ef4444",
    info: "#6366f1",                 // --status-info
    
    // Legacy compatibility
    indigo: "#6366f1",
    indigoHover: "#818cf8",
    iconBackground: "#1a2235",
    footerText: "#64748b",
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
