import React, { useState } from 'react';
import {useGameContext} from "../../context/GameContext";

// --- Constants ---
const HEX_WIDTH_PX = 62;
const HEX_HEIGHT_PX = 73;
const HORIZ_SPACING_PX = HEX_WIDTH_PX;
const VERT_SPACING_PX = HEX_HEIGHT_PX * 0.75;
const HORIZ_OFFSET_PX = HEX_WIDTH_PX / 2;

const Hexagon = ({ left, top, children, hex, hexLevel}) => {
    const { globalHexStates, selectedHexesForExpand, movingFleet, onHexClick, COLORS, isSelectable, game, selectedHexes } = useGameContext();
    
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

    const getInnerBackgroundColor = () => {
        if (ownerId && playerColor) return playerColor;
        if (isSelected) return COLORS.emerald;
        return COLORS.appBackground;
    };

    const borderColor = isHovered ? COLORS.emerald : COLORS.borderGray;

    return (
        <div
            style={{
                position: 'absolute',
                width: `${HEX_WIDTH_PX}px`,
                height: `${HEX_HEIGHT_PX}px`,
                left: `${left}px`,
                top: `${top}px`,
                pointerEvents: 'none',
                zIndex: isHovered ? 100 : 1,
            }}
        >
            <div
                onClick={() => onHexClick(hex, hexLevel)}
                onMouseEnter={() => setIsHovered(true)}
                onMouseLeave={() => setIsHovered(false)}
                style={{
                    width: '100%',
                    height: '100%',
                    clipPath: 'polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%)',
                    backgroundColor: borderColor,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    cursor: selectable ? 'pointer' : 'default',
                    pointerEvents: 'all',
                    transform: isHovered ? 'scale(1.05)' : 'scale(1)',
                    transition: 'transform 0.1s ease-out, background-color 0.1s ease-out',
                }}
            >
                <div
                    style={{
                        // FIX: Changed to -1px.
                        // 1px total reduction = 0.5px border on each side.
                        width: 'calc(100% - 1px)',
                        height: 'calc(100% - 1px)',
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

const SectorView = ({ fixedSector, randomlyOrderedSector }) => {
    const {COLORS} = useGameContext();

    const sectorData = randomlyOrderedSector || fixedSector;

    if (!sectorData || !sectorData.hexes) {
        return <div style={{ color: COLORS.lightGrayText }}>No sector data</div>;
    }

    const { hexes } = sectorData;

    const displayLevel = (level) => {
        switch (level) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            default: return "";
        }
    };

    const positionedHexes = hexes.map((hex, i) => {
        const globalX = hex.hexDefX || 0;
        const globalY = hex.hexDefY || 0;

        const pixelLeft = (globalX * HORIZ_SPACING_PX) + (globalY % 2 === 1 ? HORIZ_OFFSET_PX : 0);
        const pixelTop = globalY * VERT_SPACING_PX;

        return { hex, i, pixelLeft, pixelTop };
    });

    return (
        <div
            style={{
                position: 'relative',
                width: '100%',
                height: '100%',
                overflow: 'visible',
                pointerEvents: 'none',
            }}
        >
            {positionedHexes.map(({ hex, i, pixelLeft, pixelTop }) => {
                return (
                    <Hexagon
                        key={hex.id || i}
                        left={pixelLeft}
                        top={pixelTop}
                        hex={hex}
                        hexLevel={hex.level}
                    >
                        {displayLevel(hex.level)}
                    </Hexagon>
                );
            })}
        </div>
    );
};

export default SectorView;
