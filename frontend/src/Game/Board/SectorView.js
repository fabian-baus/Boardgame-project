import React from 'react';
import tokenService from "../../services/token.service";
import {useGameContext} from "../../context/GameContext";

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

const Hexagon = ({ left, top, children, hex, hexLevel}) => {
    const { globalHexStates, selectedHexesForExpand, movingFleet, onHexClick, COLORS, isSelectable, game, selectedHexes } = useGameContext();

    const isSelected = selectedHexes?.some(h => h.id === hex.id);
    const addingCount = selectedHexesForExpand?.filter(h => h.id === hex.id).length;

    let shipCount = hex.ships;
    if (isSelected && movingFleet.hexStates[hex.id] !== undefined) {
        shipCount = movingFleet.hexStates[hex.id];
    }
    shipCount += addingCount;
    

    const hasShips = shipCount > 0;

    const ownerId = hex.owner?.id;

    const player = game?.players?.find(player => player.id === ownerId);
    const playerColor = player?.colour;
    const selectable = isSelectable(player, hex);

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
                cursor: selectable ? 'pointer' : 'not-allowed',
            }}
            onClick={() => onHexClick(hex, hexLevel)}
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
const SectorView = ({ fixedSector, randomlyOrderedSector }) => {
    const {COLORS} = useGameContext();
  if (!fixedSector || !fixedSector.hexes) {
    return <div style={{ color: COLORS.lightGrayText }}>No sector data</div>;
  }

  // Hexes has all hex information except level - that is in levelHexes
  const { hexes } = fixedSector;
  const { hexes: levelHexes } = randomlyOrderedSector;

  /**
  @param {Array<Hex>} hexList
  @returns {Array<Hex>}
  */
  const getCoreHexes = (hexList) => {
    const minX = Math.min(...hexList.map(h => h.hexDefX));
    const maxX = Math.max(...hexList.map(h => h.hexDefX));
    const medY = Math.min(...hexList.map(h => h.hexDefY)) + 1;

    let filteredHexList = [...hexList];

    // Case: Tri-Prime
    if (fixedSector.templateName == "SECTOR4") {return filteredHexList;}
    // Case: Left middle
    if (fixedSector.templateName == "SECTOR3") {return filteredHexList;}
    // Case: Right middle
    if (fixedSector.templateName == "SECTOR5") {return filteredHexList;}

    if (hexList.filter(h => h.hexDefX == minX).length == 1) 
    {
      filteredHexList = filteredHexList.filter(h => h.hexDefX != minX);
    }
    if (hexList.filter(h => h.hexDefX == maxX).length == 3) 
    {
      filteredHexList = filteredHexList.filter(h => h.hexDefX != maxX || h.hexDefY != medY);
    }
    return filteredHexList;
  };

  const getHexLevel = (hex) => {
    const coreHexes = getCoreHexes(hexes);
    const coreLevelHexes = getCoreHexes(levelHexes);

    // Case: hex level is not relevant
    if (coreHexes.filter(h => h.hexDefX == hex.hexDefX && h.hexDefY == hex.hexDefY).length == 0) { return 0; }

    const corePosX = Math.min(...coreHexes.map(h => h.hexDefX));
    const corePosY = Math.min(...coreHexes.map(h => h.hexDefY));
    const coreLevelPosX = Math.min(...coreLevelHexes.map(h => h.hexDefX));
    const coreLevelPosY = Math.min(...coreLevelHexes.map(h => h.hexDefY));

    const targetHex = coreLevelHexes.filter(
      h => h.hexDefX - coreLevelPosX == hex.hexDefX - corePosX &&
           h.hexDefY - coreLevelPosY == hex.hexDefY - corePosY
    );

    if (targetHex.length != 1) {return <div style={{ color: COLORS.redText }}>Possible duplicate sectors, values could not be attributed</div>;}
    return targetHex[0].level;
  }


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

    //hex.level = getHexLevel(hex);

    return { hex, i, pixelLeft, pixelTop };
  });

  const containerWidth = (maxPixelLeft || 0) + HEX_WIDTH_PX;
  const containerHeight = (maxPixelTop || 0) + HEX_HEIGHT_PX;
  // --- End Calculate Bounds ---

  if (isNaN(containerWidth) || isNaN(containerHeight)) {
      console.error("SectorView Crash Detected:", { fixedSector, maxPixelLeft, maxPixelTop, containerWidth, containerHeight });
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
            hex={hex}
            hexLevel={getHexLevel(hex)}
          >
            {displayLevel(getHexLevel(hex))}
          </Hexagon>
        );
      })}
    </div>
  );
};


export default SectorView;

