import React from 'react';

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

const Hexagon = ({ left, top, children, COLORS, hex, onHexClick }) => {
    function onHexClickHex (){
        onHexClick(hex)
    }
    return (<div // This outer div now acts as the border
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
        }}
    >
        <div // This inner div acts as the fill and content container
            style={{
                clipPath: 'polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%)',
                backgroundColor: hex.isOwned ? COLORS.emerald : COLORS.appBackground,
                width: `100%`,
                height: `100%`,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                fontFamily: 'monospace',
                fontSize: '0.6rem',
                color: COLORS.lightGrayText,
                textAlign: 'center',
                cursor: onHexClick ? 'pointer' : 'default',
            }}
            onClick={onHexClickHex}
        >
            {children}
        </div>
    </div>)
}

/**
 * SectorView Component
 * Lays out the hexagons for a given sector.
 */
const SectorView = ({ sector, COLORS, onHexClick }) => {
  if (!sector || !sector.hexes) {
    return <div style={{ color: COLORS.lightGrayText }}>No sector data</div>;
  }

  const { hexes } = sector;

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
          >
            {`(${hex.hexDefX},${hex.hexDefY})`}
          </Hexagon>
        );
      })}
    </div>
  );
};

export default SectorView;

