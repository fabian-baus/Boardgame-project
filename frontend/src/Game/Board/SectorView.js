import React, { useState } from 'react';
import tokenService from "../../services/token.service";
import {useGameContext} from "../../context/GameContext";

// --- Constants ---
const HEX_WIDTH_PX = 62; 
const HEX_HEIGHT_PX = 73; 
const HORIZ_SPACING_PX = HEX_WIDTH_PX;
const VERT_SPACING_PX = HEX_HEIGHT_PX * 0.75; 
const HORIZ_OFFSET_PX = HEX_WIDTH_PX / 2; 

const Hexagon = ({ left, top, children, hex, hexLevel}) => {
    const { globalHexStates, selectedHexesForExpand, movingFleet, onHexClick, COLORS, isSelectable, game, selectedHexes } = useGameContext();
    
    // Track hover state locally for instant feedback
    const [isHovered, setIsHovered] = useState(false);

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

    // This now only calculates the INNER fill color
    const getInnerBackgroundColor = () => {
        if (ownerId && playerColor) return playerColor; 
        if (isSelected) return COLORS.emerald; 
        return COLORS.appBackground; 
    };

    // Determine the BORDER color
    // If hovered => Emerald. If not => Indigo.
    const borderColor = isHovered ? COLORS.emerald : COLORS.appBackground;

    return ( 
        <div 
            // 1. POSITIONING CONTAINER (Invisible)
            style={{
                position: 'absolute',
                width: `${HEX_WIDTH_PX}px`,
                height: `${HEX_HEIGHT_PX}px`,
                left: `${left}px`,
                top: `${top}px`,
                pointerEvents: 'none', // Allow clicks to pass through empty corners
                zIndex: isHovered ? 100 : 1, // Pop to front on hover
            }}
        >   
            <div 
                // 2. BORDER HEXAGON (The "Outer" Shape)
                // We color this div to create the "Border" effect
                onClick={() => onHexClick(hex, hexLevel)}
                onMouseEnter={() => setIsHovered(true)}
                onMouseLeave={() => setIsHovered(false)}
                style={{
                    width: '100%',
                    height: '100%',
                    clipPath: 'polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%)',
                    
                    // THIS IS THE FIX: We change background color instead of using a filter
                    backgroundColor: borderColor, 
                    
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    cursor: selectable ? 'pointer' : 'default',
                    pointerEvents: 'all', 
                    
                    // Scale effect
                    transform: isHovered ? 'scale(1.05)' : 'scale(1)',
                    transition: 'transform 0.1s ease-out, background-color 0.1s ease-out',
                }}
            >
                <div 
                    // 3. CONTENT HEXAGON (The "Inner" Fill)
                    // Slightly smaller to reveal the parent div behind it (creating the border)
                    style={{
                        width: 'calc(100% - 4px)', // Adjust this number to make border thicker/thinner
                        height: 'calc(100% - 4px)', 
                        clipPath: 'polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%)',
                        backgroundColor: getInnerBackgroundColor(),
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        fontFamily: 'monospace',
                        fontSize: hasShips ? '1rem' : '0.6rem',
                        fontWeight: hasShips ? 'bold' : 'normal',
                        color: hasShips ? '#fff' : COLORS.lightGrayText,
                        textAlign: 'center',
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
        </div>
    )
}

// ... SectorView component remains exactly the same ...
const SectorView = ({ fixedSector, randomlyOrderedSector }) => {
    // (Keep your existing SectorView code unchanged)
    const {COLORS} = useGameContext();
    if (!fixedSector || !fixedSector.hexes) {
      return <div style={{ color: COLORS.lightGrayText }}>No sector data</div>;
    }
  
    const { hexes } = fixedSector;
    const { hexes: levelHexes } = randomlyOrderedSector;
  
    const getCoreHexes = (hexList) => {
      const minX = Math.min(...hexList.map(h => h.hexDefGlobalX));
      const maxX = Math.max(...hexList.map(h => h.hexDefGlobalX));
      const medY = Math.min(...hexList.map(h => h.hexDefGlobalY)) + 1;
  
      let filteredHexList = [...hexList];
  
      if (fixedSector.templateName == "SECTOR4") {return filteredHexList;}
      if (fixedSector.templateName == "SECTOR3") {return filteredHexList;}
      if (fixedSector.templateName == "SECTOR5") {return filteredHexList;}
  
      if (hexList.filter(h => h.hexDefGlobalX == minX).length == 1) 
      {
        filteredHexList = filteredHexList.filter(h => h.hexDefGlobalX != minX);
      }
      if (hexList.filter(h => h.hexDefGlobalX == maxX).length == 3) 
      {
        filteredHexList = filteredHexList.filter(h => h.hexDefGlobalX != maxX || h.hexDefGlobalY != medY);
      }
      return filteredHexList;
    };
  
    const getHexLevel = (hex) => {
      const coreHexes = getCoreHexes(hexes);
      const coreLevelHexes = getCoreHexes(levelHexes);
  
      if (coreHexes.filter(h => h.hexDefGlobalX == hex.hexDefGlobalX && h.hexDefGlobalY == hex.hexDefGlobalY).length == 0) { return 0; }
  
      const corePosX = Math.min(...coreHexes.map(h => h.hexDefGlobalX));
      const corePosY = Math.min(...coreHexes.map(h => h.hexDefGlobalY));
      const coreLevelPosX = Math.min(...coreLevelHexes.map(h => h.hexDefGlobalX));
      const coreLevelPosY = Math.min(...coreLevelHexes.map(h => h.hexDefGlobalY));
  
      const targetHex = coreLevelHexes.filter(
        h => h.hexDefGlobalX - coreLevelPosX == hex.hexDefGlobalX - corePosX &&
             h.hexDefGlobalY - coreLevelPosY == hex.hexDefGlobalY - corePosY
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
  
    const minX = hexes.length > 0 ? Math.min(...hexes.map(h => h.hexDefGlobalX)) : 0;
    const minY = hexes.length > 0 ? Math.min(...hexes.map(h => h.hexDefGlobalY)) : 0;
  
    let maxPixelLeft = 0;
    let maxPixelTop = 0;
  
    const positionedHexes = hexes.map((hex, i) => {
      const normX = (hex.hexDefGlobalX || 0) - minX;
      const normY = (hex.hexDefGlobalY || 0) - minY;
  
      const pixelLeft = (normX * HORIZ_SPACING_PX) + (normY % 2 === 1 ? HORIZ_OFFSET_PX : 0);
      const pixelTop = normY * VERT_SPACING_PX;
  
      if (pixelLeft > maxPixelLeft) maxPixelLeft = pixelLeft;
      if (pixelTop > maxPixelTop) maxPixelTop = pixelTop;
  
      return { hex, i, pixelLeft, pixelTop };
    });
  
    const containerWidth = (maxPixelLeft || 0) + HEX_WIDTH_PX;
    const containerHeight = (maxPixelTop || 0) + HEX_HEIGHT_PX;
  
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