import { useState } from "react";
import { toast } from 'sonner';

export function useHexActions(game, user, isPlacing) {
    const [selectedHexes, setSelectedHexes] = useState([]);
    const [selectedHexesForExpand, setSelectedHexesForExpand] = useState([]);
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

    const onHexClick = (hex, hexLevel) => {
        const isOwned = hex.owner && hex.owner.user.id === user.id;
        const isEmpty = !hex.owner;
        const belongsToOther = hex.owner && hex.owner.user.id !== user.id;

        if (isPlacing && game.phase === "INITIAL_PLACING") {
            if (hexLevel !== 1 || belongsToOther) return;

            setSelectedHexes((prev) => {
                if (!prev) prev = [];
                if (prev.length >= 1) return [...prev.slice(1), hex];
                return [...prev, hex];
            });
            return;
        }

        if (isPlacing && game.phase === "PERFORM_EXPAND") {
            if (isOwned) {
                const expandCount = 4 - game.players.filter(
                    (p) => p.plan[game.cardIndex] === "EXPAND"
                ).length;
                setSelectedHexes((prev) => {
                    if (prev.length >= expandCount) {
                        return [...prev.slice(1), hex];
                    }
                    return [...prev, hex];
                });
                setSelectedHexesForExpand((prev) => {
                    if (prev.length >= expandCount) {
                        return [...prev.slice(1), hex];
                    }
                    return [...prev, hex];
                });
            }
            else {
            toast.error("You may only place ships on hexes you control!", {
                        duration: 2000,
                    });
            }
            return;
        }

        if (isPlacing && game.phase === "PERFORM_EXPLORE") {
            
            if (selectedHexes.some((h) => h.id === hex.id)) return;

            if (selectedHexes.length === 0 && isOwned) {
                setMovingFleet({
                    hexId: hex.id,
                    hexOwner: hex.owner,
                    ships: 0,
                    hexStates: { [hex.id]: getCurrentShips(hex) },
                    movesLeft: 2,
                });
                setSelectedHexes([hex]);
                return;
            }

            if (selectedHexes.length >= 1 && selectedHexes.length <= 2) {
                const lastHex = selectedHexes[selectedHexes.length - 1];

                if (movingFleet.ships <= 0) {
                    clearSelection();
                    toast.error("No ships added to fleet!", {
                        description: "Add ships to the active fleet before attempting to move.",
                        duration: 2000,
                    });
                    return;
                }
                if (movingFleet.movesLeft <= 0) {
                    undoLastSelection();
                    toast.error("Fleet can't move any further!", {
                        description: "Each fleet may only move two tiles per turn.",
                        duration: 2000,
                    });
                    return;
                }
                if (!isOwned && !isEmpty) {
                    clearSelection();
                    toast.error("Target hex is owned by another player!", {
                        description: "Select a different tile to move to.",
                        duration: 2000,
                    });
                    return;
                }
                if (!isAdjacent(lastHex, hex)) {
                    clearSelection();
                    toast.error("Selected hexes are not adjacent!", {
                    description: "Each hex in a path must be adjacent.",
                    duration: 2000,
                    });
                    return;
                }

                if ((isOwned || isEmpty) && isAdjacent(lastHex, hex)) {
                    setMovingFleet((prevFleet) => {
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
                    setSelectedHexes((prev) => [...prev, hex]);
                }
                return;
            }

            if (selectedHexes.length > 2) {

                if (!isAdjacent(selectedHexes[selectedHexes.length - 1], hex)) {
                    clearSelection();
                    toast.error("Selected hexes are not adjacent!", {
                    description: "Each hex in a path must be adjacent.",
                    duration: 2000,
                    });
                    return;
                }

                if (selectedHexes.length === 3) {
                    undoLastSelection();
                    toast.error("Fleets can only move two tiles!", {
                        description: "Each fleet may only move two tiles per turn.",
                        duration: 2000,
                    });
                return;
            }
                if (movingFleet.ships <= 0) {
                        clearSelection();
                        toast.error("No ships added to fleet!", {
                        description: "Add ships to the active fleet before attempting to move.",
                        duration: 2000,
                    });
                        return;
                }
                if (true) {
                const currentShips = getCurrentShips(hex);
                setMovingFleet({
                    hexId: hex.id,
                    hexOwner: hex.owner,
                    ships: 0,
                    hexStates: { [hex.id]: currentShips },
                    movesLeft: 2,
                });
                setSelectedHexes([hex]);
                } else {
                    clearSelection();
                    console.warn("Cannot move: Not owned.");
                    return;
                }
            }

            return;
        }

        if (isPlacing && game.phase === "PERFORM_EXTERMINATE") {
            const targetSelected = selectedHexes.length > 0;
            const currentTarget = targetSelected ? selectedHexes[0] : null;

            if (!targetSelected) {
                if (hex.level <= 0) {
                    toast.error("You cannot invade a level 0 hex!", {
                        description: "You may only invade hexes that are atleast level I.",
                        duration: 2000,
                    });
                    return;
                }
                if (isOwned) {
                    toast.error("You cannot exterminate a system you already control!", {
                        description: "You may only hexes that are not already under your control.",
                        duration: 2000,
                    });
                    return;
                }

                setSelectedHexes([hex]);
                return;
            }

            if (currentTarget && hex.id === currentTarget.id) {
                setSelectedHexes([]);
                return;
            }

            const isSourceValid = isOwned && hex.ships > 0 && isAdjacent(currentTarget, hex);

            if (!isSourceValid) {
                if (!isOwned) {
                    toast.error("You may only attack from hexes you control!", {
                        description: "Each ship can only invade once per turn.",
                        duration: 2000,
                    });
                } else if (hex.ships <= 0) {
                    toast.error("You don't have any ships in this hex!", {
                        description: "You may only attack from hexes that have your ships.",
                        duration: 2000,
                    });
                } else if (!isAdjacent(currentTarget, hex)) {
                    toast.error("You may only attack from hexes that are adjacent to the target!", {
                        duration: 2000,
                    });
                }
                return;
            }

            const alreadySelected = selectedHexes.some((h) => h.id === hex.id);
            if (alreadySelected) {
                setSelectedHexes((prev) => prev.filter((h) => h.id !== hex.id));
            } else {
                setSelectedHexes((prev) => [...prev, hex]);
            }

            return;
        }

        if (isPlacing && game.phase === "EXPLOIT_SELECT") {
            if (!hex.owner) return;

            if (hex.level === 3) return;

            const sectorId = hex.sectorId;

            const sectorAlreadySelected = selectedHexes.some(h => h.sectorId === sectorId);

            const uniqueSelectedSectorIds = selectedHexes
                .map(h => h.sectorId)
                .filter((id, index, self) => self.indexOf(id) === index);

            const controlsTriPrime = game.players.find(p => p.user.id === user.id)?.isTriPrimeController;
            const requiredSelections = controlsTriPrime ? 2 : 1;

            if (sectorAlreadySelected) {
                setSelectedHexes(prev => prev.filter(h => h.sectorId !== sectorId));
            } else {
                if (uniqueSelectedSectorIds.length < requiredSelections) {
                    setSelectedHexes(prev => [...prev, hex]);
                } else {
                    setSelectedHexes(prev => {
                        if (requiredSelections === 1) {
                            return [hex];
                        }
                        const oldestSectorId = prev[0]?.sectorId;
                        const remaining = prev.filter(h => h.sectorId !== oldestSectorId);
                        return [...remaining, hex];
                    });
                }
            }
            return;
        }
    };


    const isSelectable = (player, hex) => {
        switch (game.phase) {
            case "INITIAL_PLACING":
                return (
                    !hex.owner ||
                    (!!player &&
                        hex.owner.id === player.id &&
                        player.user?.id === user.id)
                );

            case "PLAN":
                return false;

            case "PERFORM_EXPAND":
                return (
                    hex.owner &&
                    !!player &&
                    hex.owner.id === player.id &&
                    player.user?.id === user.id
                );

            case "PERFORM_EXTERMINATE": {
                if (!player || player.user?.id !== user.id) return false;

                const targetSelected = selectedHexes.length > 0;
                const target = targetSelected ? selectedHexes[0] : null;
                const isOwnedByPlayer =
                    hex.owner && hex.owner.id === player.id;
                const hasShips = hex.ships > 0;
                const isSystemHex =
                    typeof hex.level === "number" ? hex.level > 0 : false;

                if (!targetSelected) {
                    return isSystemHex && !isOwnedByPlayer;
                }

                if (target && hex.id === target.id) {
                    return true;
                }

                return (
                    isOwnedByPlayer &&
                    hasShips &&
                    target !== null &&
                    isAdjacent(target, hex)
                );

            }

            case "EXPLOIT_SELECT": {
                if (!player || player.user?.id !== user.id) return false;

                if (!hex.owner || hex.level === 3) return false;

                const uniqueSelectedSectorIds = selectedHexes
                    .map(h => h.sectorId)
                    .filter((id, index, self) => self.indexOf(id) === index);

                const controlsTriPrime = game.players.find(p => p.user.id === user.id)?.isTriPrimeController;
                const requiredSelections = controlsTriPrime ? 2 : 1;
                const sectorId = hex.sectorId;

                const isCurrentlySelected = selectedHexes.some(h => h.sectorId === sectorId);

                if (isCurrentlySelected) return true;

                if (game.scoredSectorIds?.includes(sectorId)) return false;

                if (uniqueSelectedSectorIds.length < requiredSelections) {
                    return true;
                }

                return false;
            }

            default:
                return false;
        }
    };

    const addShipsToFleet = () => {
        setMovingFleet((prev) => {
            const currentHexShips = prev.hexStates[prev.hexId] || 0;
            if (currentHexShips <= 0 && movingFleet.hexOwner !== null) {
                toast.error("All ships have been added!", {
                        duration: 2000,
                    });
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
    };

    const removeShipsFromFleet = () => {
        setMovingFleet((prev) => {
            if (prev.ships <= 0) {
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
    };

    const clearSelection = () => {
        setSelectedHexes([]);
        setSelectedHexesForExpand([]);
        setMovingFleet({
            hexId: null,
            hexOwner: null,
            ships: 0,
            movesLeft: 2,
            hexStates: {},
        });
    };

    const undoLastSelection = () => {
        setSelectedHexes((prev) => prev);

        setSelectedHexesForExpand((prev) => prev);
    };


    const evenRowOffsets = [
        [+1, 0],
        [0, +1],
        [-1, 1],
        [-1, 0],
        [-1, -1],
        [0, -1],
    ];

    const oddRowOffsets = [
        [+1, 0],
        [+1, +1],
        [0, +1],
        [-1, 0],
        [0, -1],
        [+1, -1],
    ];

    const isAdjacent = (hex1, hex2) => {
        const distanceX = parseInt(hex2.hexDefX) - parseInt(hex1.hexDefX);
        const distanceY = parseInt(hex2.hexDefY) - parseInt(hex1.hexDefY);
        const offsets =
            parseInt(hex1.hexDefY) % 2 === 0 ? evenRowOffsets : oddRowOffsets;

        return offsets.some(
            ([offsetX, offsetY]) =>
                offsetX === distanceX && offsetY === distanceY
        );
    };

    return {
        movingFleet,
        addShipsToFleet,
        removeShipsFromFleet,
        selectedHexes,
        selectedHexesForExpand,
        onHexClick,
        isSelectable,
        clearSelection,
    };
}
