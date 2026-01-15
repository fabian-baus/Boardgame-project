import { useState } from "react";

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
                    console.warn("Cannot move: No ships loaded.");
                    return;
                }
                if (movingFleet.movesLeft <= 0) {
                    clearSelection();
                    console.warn("Cannot move: No moves left.");
                    return;
                }
                if (!isOwned && !isEmpty) {
                    clearSelection();
                    console.warn(
                        "Cannot move: Target hex is owned by another player."
                    );
                    return;
                }
                if (!isAdjacent(lastHex, hex)) {
                    clearSelection();
                    console.warn("Cannot move: Hexes are not adjacent.");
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
                if (movingFleet.ships <= 0) {
                        clearSelection();
                        console.warn("Cannot move: No ships loaded.");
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
                    console.warn("The objective must be a system.");
                    return;
                }
                if (isOwned) {
                    console.warn(
                        "You cannot exterminate a system you already control."
                    );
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
                    console.warn("You can only attack from your own systems.");
                } else if (hex.ships <= 0) {
                    console.warn("No ships in this system to attack.");
                } else if (!isAdjacent(currentTarget, hex)) {
                    console.warn("The attacking system must be adjacent to the objective.");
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
    };

    const removeShipsFromFleet = () => {
        setMovingFleet((prev) => {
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

        console.log(parseInt(hex2.hexDefX))
        console.log(parseInt(hex2.hexDefY))
        console.log(parseInt(hex1.hexDefX))
        console.log(parseInt(hex1.hexDefY))
        console.log(distanceX)
        console.log(distanceY)
        console.log(offsets)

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
