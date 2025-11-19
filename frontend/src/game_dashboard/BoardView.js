import { Card } from "reactstrap";
import SectorView from './SectorView.js';
import {useGameContext} from "../context/GameContext";

/**
 * Renders a placeholder with a message (e.g., loading, error).
 */
const Placeholder = ({ message, color, COLORS }) => (
    <div className="d-flex align-items-center justify-content-center text-center" style={{ height: "100%" }}>
        <p style={{ fontWeight: "bold", color: color || COLORS.indigo }}>
            {message}
        </p>
    </div>
);

// --- Constants for Hexagonal Grid Offset ---
const HEX_GRID_ROW_OFFSET_Y_PX = -18; // Adjust vertically to interlock
const HEX_GRID_ROW_OFFSET_X_PX = 31;  // Adjust horizontally for staggering
// --- Use 0, as this logic was moved to transform ---
const HEX_GRID_COL_MARGIN_LEFT_PX = 0; 

// --- Constant to re-center the grid ---
const ADJUST_GRID_X = 20; // Adjust this value to 'eye-ball' the center
const ADJUST_GRID_Y = 20;

const INDIVIDUAL_ADJUSTMENTS = [
  { x: 45, y: 0 }, // Cell 0 (Top-Left)
  { x: 16, y: 0 }, // Cell 1 (Top-Middle)
  { x: -28, y: 0 }, // Cell 2 (Top-Right)
  
  { x: 0, y: 0 }, // Cell 3 (Mid-Left)
  { x: -31, y: 0 }, // Cell 4 (Mid-Middle)
  { x: -44, y: 0 }, // Cell 5 (Mid-Right)

  { x: 45, y: 0 }, // Cell 6 (Bottom-Left)
  { x: 16, y: 0 }, // Cell 7 (Bottom-Middle)
  { x: -28, y: 0 }, // Cell 8 (Bottom-Right)
];

// --- Hitbox Size ---
const HITBOX_WIDTH_PX = 82;
const HITBOX_HEIGHT_PX = 105;

// --- Negative margin for columns (moved to transform) ---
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

        //use ordering from database straight away, changed variable names to match db variable names
        const fixedSectors = [...sectors.boardSectors].sort((a, b) => a.templateName.localeCompare(b.templateName, undefined, { numeric: true }));;
        const randomlyOrderedSectors = [...sectors.boardSectors].sort((a, b) =>
            a.boardIndex - b.boardIndex
        );
        //map boardHexes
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
                {fixedSectors.map((sector, index) => {
                    if (!sector) return <div key={`empty-${index}`} />; 

                    let temp = randomlyOrderedSectors.at(index);
                    if (temp.templateName == "SECTOR3" || temp.templateName == "SECTOR4" || temp.templateName == "SECTOR5")
                    { temp = sector; }

                    const randomlyOrderedSector = temp;

                    const row = Math.floor(index / 3);
                    const col = index % 3;
                    
                    const individualAdjust = INDIVIDUAL_ADJUSTMENTS[index] || { x: 0, y: 0 };
                    
                    let transform = 'scale(1)';
                    let zIndex = 1;
                    
                    let baseTranslateX = 0;
                    let baseTranslateY = 0;

                    if (row === 1) { // Middle row
                        baseTranslateX = HEX_GRID_ROW_OFFSET_X_PX;
                        baseTranslateY = HEX_GRID_ROW_OFFSET_Y_PX;
                    } else if (row === 2) { // Bottom row
                        baseTranslateY = HEX_GRID_ROW_OFFSET_Y_PX * 2;
                    }

                    let finalTranslateX = baseTranslateX + individualAdjust.x;
                    const finalTranslateY = baseTranslateY + individualAdjust.y;
                    
                    // --- Re-add column offset logic ---
                    if (col === 1) {
                        finalTranslateX += COL_TRANSFORM_OFFSET_PX;
                    } else if (col === 2) {
                         finalTranslateX += COL_TRANSFORM_OFFSET_PX * 2;
                    }
                    // --- End re-add ---

                    transform += ` translateY(${finalTranslateY}px) translateX(${finalTranslateX}px)`;
                    
                    // --- Define the filter styles ---
                    const baseFilter = `
                        drop-shadow(1.5px 0 0 ${COLORS.indigo})
                        drop-shadow(-1.5px 0 0 ${COLORS.indigo})
                        drop-shadow(0 1.5px 0 ${COLORS.indigo})
                        drop-shadow(0 -1.5px 0 ${COLORS.indigo})
                    `;
                    
                    const hoverFilter = `
                        drop-shadow(2px 0 0 ${COLORS.emerald})
                        drop-shadow(-2px 0 0 ${COLORS.emerald})
                        drop-shadow(0 2px 0 ${COLORS.emerald})
                        drop-shadow(0 -2px 0 ${COLORS.emerald})
                    `;
                    // --- End filter styles ---
                    
                    return (
                        <div
                            key={sector.id || sector.name || `sector-${index}`}
                            style={{
                                display: 'grid',
                                placeItems: 'center',
                                position: 'relative', 
                                transform: transform, 
                                zIndex: zIndex,
                                // --- Apply base filter ---
                                filter: baseFilter,
                                transition: 'transform 0.2s ease-out, z-index 0.2s ease-out, filter 0.2s ease-out',
                                //pointerEvents: 'none',
                            }}
                            onMouseEnter={e => {
                                const currentTarget = e.currentTarget;
                                currentTarget.style.zIndex = 10;
                                const currentTransform = currentTarget.style.transform;
                                currentTarget.style.transform = `scale(1.2) ${currentTransform.replace('scale(1)', '').trim()}`;
                                // --- Apply hover filter ---
                                currentTarget.style.filter = hoverFilter;
                            }}
                            onMouseLeave={e => {
                                const currentTarget = e.currentTarget;
                                currentTarget.style.zIndex = 1;
                                currentTarget.style.transform = transform; 
                                // --- Revert to base filter ---
                                currentTarget.style.filter = baseFilter;
                            }}
                        >
                            {/* Hitbox Div}
                            <div 
                                style={{
                                    position: 'absolute',
                                    width: `${HITBOX_WIDTH_PX}px`,
                                    height: `${HITBOX_HEIGHT_PX}px`,
                                    zIndex: 5,
                                    pointerEvents: 'auto',
                                }}
                            {/>*/}

                            {/* Visual Sector Div */}
                            <div /*style={{ pointerEvents: 'none' }}*/>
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

