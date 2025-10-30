import { Card } from "reactstrap";
import SectorView from './SectorView.js';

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
const HEX_GRID_COL_MARGIN_LEFT_PX = -31; // Negative margin to pull columns together

// --- NEW Constant to re-center the grid ---
// This counter-acts the rightward shift from the middle row's offset
const ADJUST_GRID_X = -10; // Adjust this value to 'eye-ball' the center
const ADJUST_GRID_Y = 20;

export default function BoardView({ sectors, error, COLORS }) {
    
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
        
        // Ensure we always have 9 sectors for a 3x3 display, pad with null if less
        const displaySectors = Array.from({ length: 9 }, (_, i) => sectors[i] || null);


        return (
            <div 
                style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(3, auto)',
                    justifyContent: 'center',
                    alignContent: 'center', // Vertically center the grid
                    gap: '0rem', // No direct gap, we use transforms for spacing
                    width: '100%',
                    height: '100%',
                    padding: '0rem', // Reset padding for easier centering
                    boxSizing: 'border-box', // More predictable layout
                    overflow: 'hidden', // Hide any overflow from transforms
                    position: 'relative', 
                    // --- MODIFIED: Apply a counter-transform to re-center ---
                    transform: `translateX(${ADJUST_GRID_X}px) translateY(${ADJUST_GRID_Y}px)`,
                }}
            >
                {displaySectors.map((sector, index) => {
                    if (!sector) return <div key={`empty-${index}`} />; // Render empty div for missing sectors

                    const row = Math.floor(index / 3);
                    const col = index % 3; // Get the column index
                    
                    let transform = 'scale(1)';
                    let zIndex = 1;
                    let marginLeft = '0px';

                    if (col === 1 || col === 2) {
                        marginLeft = `${HEX_GRID_COL_MARGIN_LEFT_PX}px`;
                    }

                    // Apply offset to specific rows for the hex pattern
                    if (row === 1) { // Middle row (indices 3, 4, 5)
                        transform += ` translateY(${HEX_GRID_ROW_OFFSET_Y_PX}px) translateX(${HEX_GRID_ROW_OFFSET_X_PX}px)`;
                    } else if (row === 2) { // Bottom row (indices 6, 7, 8)
                        transform += ` translateY(${HEX_GRID_ROW_OFFSET_Y_PX * 2}px)`; // Shift down twice as much
                    }
                    
                    return (
                        <div
                            key={sector.id || sector.name || `sector-${index}`}
                            style={{
                                display: 'grid',
                                placeItems: 'center',
                                position: 'relative', 
                                transform: transform, // Initial transform state
                                zIndex: zIndex,
                                marginLeft: marginLeft, // Apply horizontal margin
                                transition: 'transform 0.2s ease-out, z-index 0.2s ease-out, margin-left 0.2s ease-out',
                            }}
                            onMouseEnter={e => {
                                const currentTarget = e.currentTarget;
                                currentTarget.style.zIndex = 10;
                                const currentTransform = currentTarget.style.transform;
                                currentTarget.style.transform = `scale(1.2) ${currentTransform.replace('scale(1)', '').trim()}`;
                            }}
                            onMouseLeave={e => {
                                const currentTarget = e.currentTarget;
                                currentTarget.style.zIndex = 1;
                                currentTarget.style.transform = transform; 
                            }}
                        >
                            <SectorView 
                                sector={sector} 
                                COLORS={COLORS} 
                            />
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

