import { Card } from "reactstrap";
import SectorView from './SectorView.js';
import {useGameContext} from "../../context/GameContext";

const Placeholder = ({ message, color, COLORS }) => (
    <div className="d-flex align-items-center justify-content-center text-center" style={{ height: "100%" }}>
        <p style={{ fontWeight: "bold", color: color || COLORS.indigo }}>
            {message}
        </p>
    </div>
);

// Map dimensions
const MAP_WIDTH_PX = 420;
const MAP_HEIGHT_PX = 520;

export default function BoardView({ sectors, error }) {
    const {COLORS} = useGameContext();

    const renderContent = () => {
        if (error) {
            return <Placeholder message={`Error: ${error}`} color="#ef4444" COLORS={COLORS} />;
        }
        if (!sectors) {
            return <Placeholder message="Loading Sectors..." COLORS={COLORS} />;
        }
        if (sectors.length === 0) {
            return <Placeholder message="No sectors found." COLORS={COLORS} />;
        }

        const allSectors = [...sectors.boardSectors].sort((a, b) => a.id - b.id);

        return (
            <div
                style={{
                    position: 'relative',
                    width: '100%',
                    height: '100%',
                    overflow: 'auto',
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                }}
            >
                <div style={{
                    position: 'relative',
                    width: `${MAP_WIDTH_PX}px`,
                    height: `${MAP_HEIGHT_PX}px`,
                }}>
                    {allSectors.map((sector) => {
                        // UPDATED: Much thinner lines (1px) for the sector outline
                        const sectorFilter = `
                            drop-shadow(2px 0 0 ${COLORS.indigo})
                            drop-shadow(-2px 0 0 ${COLORS.indigo})
                            drop-shadow(0 1px 0 ${COLORS.indigo})
                            drop-shadow(0 -1px 0 ${COLORS.indigo})
                        `;

                        return (
                            <div
                                key={sector.id}
                                style={{
                                    position: 'absolute',
                                    top: 0,
                                    left: 0,
                                    width: '100%',
                                    height: '100%',
                                    pointerEvents: 'none',
                                    zIndex: 1,
                                    filter: sectorFilter,
                                    transition: 'filter 0.2s ease-out, z-index 0.2s',
                                }}
                                onMouseEnter={e => {
                                    e.currentTarget.style.zIndex = 10;
                                    e.currentTarget.style.filter = `drop-shadow(0 0 8px ${COLORS.emerald})`;
                                }}
                                onMouseLeave={e => {
                                    e.currentTarget.style.zIndex = 1;
                                    e.currentTarget.style.filter = sectorFilter;
                                }}
                            >
                                <SectorView
                                    fixedSector={sector}
                                    randomlyOrderedSector={sector}
                                />
                            </div>
                        );
                    })}
                </div>
            </div>
        );
    };

    return (
        <Card
            className="text-white"
            style={{
                width: "100%",
                height: "600px",
                borderRadius: "1.25rem",
                backgroundColor: COLORS.cardBackground,
                border: `2px solid ${COLORS.indigo}`,
                boxShadow: "0 20px 25px -5px rgba(0,0,0,0.3)",
                fontSize: "1.25rem",
                color: COLORS.lightGrayText,
                padding: 0,
                overflow: 'hidden',
            }}
        >
            {renderContent()}
        </Card>
    );
}
