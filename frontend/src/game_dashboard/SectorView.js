import React from 'react';
import tokenService from "../services/token.service";

// --- Constants for Hexagon Grid (Pointy-Top, "Odd-R" Layout) ---
const HEX_WIDTH_PX = 62; 
const HEX_HEIGHT_PX = 73; 

const HORIZ_SPACING_PX = HEX_WIDTH_PX;
const VERT_SPACING_PX = HEX_HEIGHT_PX * 0.75; // 42
const HORIZ_OFFSET_PX = HEX_WIDTH_PX / 2; // 24

/**
 * Hexagon Component
 * Renders a single hexagon shape (pointy-top) with a consistent border.
 */

const Hexagon = ({ left, top, children, COLORS, hex, onHexClick, game, isSelected }) => {
    function onHexClickHex (){
        onHexClick(hex)
    }
    const user = tokenService.getUser();
    const hasShips = hex.ships > 0;
    const shipCount = hex.ships || 0;
    const ownerId = hex.owner?.id;

    const player = game?.players?.find(player => player.id === ownerId);
    const playerColor = player?.colour;

    const isSelectable = !hex.owner || (hex.owner.id === player.id && player.user.id === user.id);
    const getBackgroundColor = () => {
        if (ownerId && playerColor) {
            return playerColor; // Owner's colour
        }
        if (isSelected) return COLORS.emerald; // Currently selecting
        return COLORS.appBackground; // Empty hex
    };

    return ( <div // This outer div now acts as the border
            style={{
                position: 'absolute',
                width: `${HEX_WIDTH_PX}px`,
                height: `${HEX_HEIGHT_PX}px`,
                left: `${left}px`,
                top: `${top}px`,
                border: `0px solid ${COLORS.indigo}`,
                boxSizing: 'border-box',
                clipPath: 'polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                cursor: isSelectable ? 'pointer' : 'not-allowed',
                opacity: isSelectable ? 1 : 0.7,
            }}
            onClick={onHexClickHex}
        >
            <div // This inner div acts as the fill and content container
                style={{
                    clipPath: 'polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%)',
                    backgroundColor: isSelected ? COLORS.emerald : getBackgroundColor(),
                    width: `100%`,
                    height: `100%`,
                    display: 'flex',
                    flexDirection: 'column',
                    alignItems: 'center',
                    justifyContent: 'center',
                    fontFamily: 'monospace',
                    fontSize: hasShips ? '1rem' : '0.6rem',
                    fontWeight: hasShips ? 'bold' : 'normal',
                    color: hasShips ? '#fff' : COLORS.lightGrayText,
                    textAlign: 'center',
                    cursor: onHexClick ? 'pointer' : 'default',
                }}
            >
                {hasShips ? (
                    <>
                        <div style={{fontFamily: 'monospace'}}>{children}</div>
                        <div style={{fontFamily: 'monospace'}}>{shipCount}</div>
                    </>
                ) : (
                    children
                )}
            </div>
        </div>
    )
}

/**
 * SectorView Component
 * Lays out the hexagons for a given sector.
 */
const SectorView = ({ sector, COLORS, onHexClick, game, selectedHexes }) => {
  if (!sector || !sector.hexes) {
    return <div style={{ color: COLORS.lightGrayText }}>No sector data</div>;
  }

  const { hexes } = sector;
    const displayLevel = (level) => {
        switch (level) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            default: return "";
        }
    };
  // --- Calculate Bounds ---
    const minX = hexes.length > 0 ? Math.min(...hexes.map(h => h.hexDefX)) : 0;
    const minY = hexes.length > 0 ? Math.min(...hexes.map(h => h.hexDefY)) : 0;

  let maxPixelLeft = 0;
  let maxPixelTop = 0;

  // Pre-calculate positions and find max bounds
  const positionedHexes = hexes.map((hex, i) => {
      const normX = (hex.hexDefX || 0) - minX;
      const normY = (hex.hexDefY || 0) - minY;

    const pixelLeft = (normX * HORIZ_SPACING_PX) + (normY % 2 === 1 ? HORIZ_OFFSET_PX : 0);
    const pixelTop = normY * VERT_SPACING_PX;

    if (pixelLeft > maxPixelLeft) maxPixelLeft = pixelLeft;
    if (pixelTop > maxPixelTop) maxPixelTop = pixelTop;

    return { hex, i, pixelLeft, pixelTop };
  });

  const containerWidth = (maxPixelLeft || 0) + HEX_WIDTH_PX;
  const containerHeight = (maxPixelTop || 0) + HEX_HEIGHT_PX;
  // --- End Calculate Bounds ---

  if (isNaN(containerWidth) || isNaN(containerHeight)) {
      console.error("SectorView Crash Detected:", { sector, maxPixelLeft, maxPixelTop, containerWidth, containerHeight });
  }
  
  return (
    <div
      style={{
        position: 'relative',
        width: `${containerWidth}px`,
        height: `${containerHeight}px`,
        overflow: 'visible',
        boxSizing: 'border-box',
      }}
    >
      {positionedHexes.map(({ hex, i, pixelLeft, pixelTop }) => {
        return (
          <Hexagon
            key={hex.id || i}
            left={pixelLeft}
            top={pixelTop}
            COLORS={COLORS}
            hex={hex}
            onHexClick={onHexClick}
            game={game}
            isSelected={selectedHexes?.some(h => h.id === hex.id)}
          >
            {displayLevel(hex.level)}
          </Hexagon>
        );
      })}
    </div>
  );
};

export default SectorView;

