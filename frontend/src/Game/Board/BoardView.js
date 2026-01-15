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

const HEX_GRID_ROW_OFFSET_Y_PX = -18;
const HEX_GRID_ROW_OFFSET_X_PX = 31;
const HEX_GRID_COL_MARGIN_LEFT_PX = 0;

const ADJUST_GRID_X = 20;
const ADJUST_GRID_Y = 20;

const INDIVIDUAL_ADJUSTMENTS = [
    { x: 45, y: 0 },
    { x: 16, y: 0 },
    { x: -28, y: 0 },

    { x: 0, y: 0 },
    { x: -31, y: 0 },
    { x: -44, y: 0 },

    { x: 45, y: 0 },
    { x: 16, y: 0 },
    { x: -28, y: 0 },
];

const HITBOX_WIDTH_PX = 82;
const HITBOX_HEIGHT_PX = 105;

const COL_TRANSFORM_OFFSET_PX = -31;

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

        const fixedSectors = [...sectors.boardSectors].sort((a, b) => a.templateName.localeCompare(b.templateName, undefined, { numeric: true }));;
        const randomlyOrderedSectors = [...sectors.boardSectors].sort((a, b) =>
            a.boardIndex - b.boardIndex
        );
        return (
            <div
                style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(3, auto)',
                    justifyContent: 'center',
                    alignContent: 'center',
                    gap: '0rem',
                    width: '100%',
                    height: '100%',
                    padding: '0rem',
                    boxSizing: 'border-box',
                    overflow: 'hidden',
                    position: 'relative',
                    transform: `translateX(${ADJUST_GRID_X}px) translateY(${ADJUST_GRID_Y}px)`,
                }}
            >
                {randomlyOrderedSectors.map((sector, index) => {
                    if (!sector) return <div ke={`empty-${index}`} />;

                    const randomlyOrderedSector = randomlyOrderedSectors.find(
                        s => s.id === sector.id
                    );

                    if (!randomlyOrderedSector) {
                        console.error('Could not find matching sector!', sector);
                        return null;
                    }

                    const row = Math.floor(index / 3);
                    const col = index % 3;

                    const individualAdjust = INDIVIDUAL_ADJUSTMENTS[index] || { x: 0, y: 0 };

                    let transform = 'scale(1)';
                    let zIndex = 1;

                    let baseTranslateX = 0;
                    let baseTranslateY = 0;

                    if (row === 1) {
                        baseTranslateX = HEX_GRID_ROW_OFFSET_X_PX;
                        baseTranslateY = HEX_GRID_ROW_OFFSET_Y_PX;
                    } else if (row === 2) {
                        baseTranslateY = HEX_GRID_ROW_OFFSET_Y_PX * 2;
                    }

                    let finalTranslateX = baseTranslateX + individualAdjust.x;
                    const finalTranslateY = baseTranslateY + individualAdjust.y;

                    if (col === 1) {
                        finalTranslateX += COL_TRANSFORM_OFFSET_PX;
                    } else if (col === 2) {
                        finalTranslateX += COL_TRANSFORM_OFFSET_PX * 2;
                    }

                    transform += ` translateY(${finalTranslateY}px) translateX(${finalTranslateX}px)`;

                    const baseFilter = `
                        drop-shadow(1.5px 0 0 ${COLORS.indigo})
                        drop-shadow(-1.5px 0 0 ${COLORS.indigo})
                        drop-shadow(0 1.5px 0 ${COLORS.indigo})
                        drop-shadow(0 -1.5px 0 ${COLORS.indigo})
                    `;

                    const hoverSectorFilter = `
                        drop-shadow(2px 0 0 rgba(161, 163, 251, 1))
                        drop-shadow(-2px 0 0 rgba(161, 163, 251, 1))
                        drop-shadow(0 2px 0 rgba(161, 163, 251, 1))
                        drop-shadow(0 -2px 0 rgba(161, 163, 251, 1))
                    `;

                    return (
                        <div
                            key={sector.id || sector.name || `sector-${index}`}
                            style={{
                                display: 'grid',
                                placeItems: 'center',
                                position: 'relative',
                                transform: transform,
                                zIndex: zIndex,
                                filter: baseFilter,
                                transition: 'transform 0.2s ease-out, z-index 0.2s ease-out, filter 0.2s ease-out',
                            }}
                            onMouseEnter={e => {
                                const currentTarget = e.currentTarget;
                                currentTarget.style.zIndex = 10;
                                const currentTransform = currentTarget.style.transform;
                                currentTarget.style.transform = `scale(1.01) ${currentTransform.replace('scale(1)', '').trim()}`;
                                currentTarget.style.filter = hoverSectorFilter;
                            }}
                            onMouseLeave={e => {
                                const currentTarget = e.currentTarget;
                                currentTarget.style.zIndex = 1;
                                currentTarget.style.transform = transform;
                                currentTarget.style.filter = baseFilter;
                            }}
                        >
                            <div>
                                <SectorView
                                    fixedSector={sector}
                                    randomlyOrderedSector={randomlyOrderedSector}
                                />
                            </div>
                        </div>
                    );
                })}
            </div>
        );
    };

    return (
        <Card
            className="text-white"
            style={{
                width: "100%",
                height: "550px",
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
