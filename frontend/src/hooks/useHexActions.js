
import {useState} from "react";

export function useHexActions(game, user, isPlacing) {
    const [selectedHexes, setSelectedHexes] = useState([]);
    const [movingFleet, setMovingFleet] = useState({
        hexId: null,
        hexOwner: null,
        ships: 0,
        movesLeft: 2,
        hexStates: {},
    });

    const getCurrentShips = (hex) => {
        if (movingFleet.hexStates[hex.id] !== undefined) {
            return movingFleet.hexStates[hex.id];
        }
        return hex.ships;
    };

    //Defines what happens on hex click, to specify whether the selction is valid or not (only for display purposes)
    const onHexClick = (hex, hexLevel) => {
        const isOwned = hex.owner && hex.owner.user.id === user.id;
        const isEmpty = !hex.owner;
        const belongsToOther = hex.owner && hex.owner.user.id !== user.id;

        if (isPlacing && game.phase === "INITIAL_PLACING") {
            if ((hexLevel !== 1) || belongsToOther) return;

            setSelectedHexes(prev => {
                if (!prev) prev = [];
                if (prev.length >= 1) return [...prev.slice(1), hex];
                return [...prev, hex];
            });
            return;
        }

        if (isPlacing && game.phase === "PERFORM_EXPAND") {
            if (isOwned) {
                const exploreCount = game.players.filter(p => p.plan[game.cardIndex] === "EXPAND").length;
                setSelectedHexes(prev => {
                    if (prev.length >= (4 - exploreCount)) {
                        return [...prev.slice(1), hex];
                    }
                    return [...prev, hex];
                });
            }
            return;
        }

        if (isPlacing && game.phase === "PERFORM_EXPLORE") {
            if (selectedHexes.some(h => h.id === hex.id)) return;
            if (selectedHexes.length === 0 && isOwned) {
                setMovingFleet({
                    hexId: hex.id,
                    hexOwner: hex.owner,
                    ships: 0,
                    hexStates: { [hex.id] : getCurrentShips(hex) },
                    movesLeft: 2,
                });
                setSelectedHexes([hex]);
                return;
            }
            if (selectedHexes.length >= 1 && selectedHexes.length <= 2) {
                const lastHex = selectedHexes[selectedHexes.length - 1];

                // Validate
                if (movingFleet.ships <= 0) {
                    console.warn("Cannot move: No ships loaded.");
                    return;
                }
                if (movingFleet.movesLeft <= 0) {
                    console.warn("Cannot move: No moves left.");
                    return;
                }
                if (!isOwned && !isEmpty) {
                    console.warn("Cannot move: Target hex is owned by another player.");
                    return;
                }
                if (!isAdjacent(lastHex, hex)) {
                    console.warn("Cannot move: Hexes are not adjacent.");
                    return;
                }
                if ((isOwned || isEmpty) && isAdjacent(lastHex, hex)) {
                    setMovingFleet(prevFleet => {
                        const newHexStates = { ...prevFleet.hexStates };
                        newHexStates[hex.id] = getCurrentShips(hex) || 0;

                        return {
                            ...prevFleet,
                            hexId: hex.id,
                            hexOwner: hex.owner,
                            hexStates: newHexStates,
                            movesLeft: prevFleet.movesLeft - 1,
                        };
                    });
                    setSelectedHexes(prev => [...prev, hex]);
                }
                return;
            }
            if (selectedHexes.length > 2 && isOwned) {
                const currentShips = getCurrentShips(hex)
                setMovingFleet({
                    hexId: hex.id,
                    hexOwner: hex.owner,
                    ships: 0,
                    hexStates: { [hex.id]: currentShips },
                    movesLeft: 2,
                });
                setSelectedHexes([hex]);
            }
        }
    }

    //specifies for gui which hexes are selectable
    const isSelectable = (player, hex) => {
        switch (game.phase) {
            case "INITIAL_PLACING":
                return !hex.owner || (!!player && hex.owner.id === player.id && player.user?.id === user.id);
            case "PLAN":
                return false;
            case "PERFORM_EXPAND":
                return (hex.owner && !!player && hex.owner.id === player.id && player.user?.id === user.id);
            default:
                return false;
        }
    };
    const addShipsToFleet = () => {
        setMovingFleet(prev => {
            const currentHexShips = prev.hexStates[prev.hexId] || 0;
            if (currentHexShips <= 0 && movingFleet.hexOwner !== null) {
                console.warn("No ships to move");
                return prev;
            }
            return {
                ...prev,
                ships: prev.ships + 1,
                hexStates: {
                    ...prev.hexStates,
                    [prev.hexId]: currentHexShips - 1,
                },
            };
        });
    }
    const removeShipsFromFleet = () => {
        setMovingFleet(prev => {
            if (prev.ships <= 0) {
                console.warn("No ships in fleet to remove.");
                return prev;
            }
            const currentHexShips = prev.hexStates[prev.hexId] || 0;
            return {
                ...prev,
                ships: prev.ships - 1,
                hexStates: {
                    ...prev.hexStates,
                    [prev.hexId]: currentHexShips + 1,
                },
            };
        });
    }
    const clearSelection = () => {
        setSelectedHexes([]);
        setMovingFleet({
            hexId: null,
            hexOwner: null,
            ships: 0,
            movesLeft: 2,
            hexStates: {}
        })
    }
    const evenRowOffsets = [
        [+1,  0],  // Right
        [0, +1],   // Bottom-right
        [-1, +1],  // Bottom-left
        [-1,  0],  // Left
        [-1, -1],  // Top-left
        [0, -1]    // Top-right
    ];
    const oddRowOffsets = [
        [+1,  0],  // Right
        [+1, +1],  // Bottom-right
        [0, +1],   // Bottom-left
        [-1,  0],  // Left
        [0, -1],   // Top-left
        [+1, -1]   // Top-right
    ];
    const isAdjacent = (hex1, hex2) => {
        const distanceX = hex2.hexDefX - hex1.hexDefX;
        const distanceY = hex2.hexDefY - hex1.hexDefY;
        const offsets = hex1.hexDefY % 2 === 0 ? evenRowOffsets : oddRowOffsets;

        return offsets.some(([offsetX, offsetY]) => offsetX === distanceX && offsetY === distanceY);
    };

    return { movingFleet, addShipsToFleet, removeShipsFromFleet, selectedHexes, onHexClick, isSelectable, clearSelection };
}
