// useHexSelection.js
import {useState} from "react";

export function useHexActions(game, user, isPlacing) {
    const [selectedHexes, setSelectedHexes] = useState([]);

    //Defines what happens on hex click, to specify whether the selction is valid or not (only for display purposes)
    const onHexClick = (hex, hexLevel) => {
        setSelectedHexes(prev => {
            if (!prev) prev = [];
            if (!isPlacing) return; //do not select if current player is not placing
            if (game.phase === "INITIAL_PLACING") { //initial phase
                if ((hexLevel !== 1) || (hex.owner && hex.owner.user.id !== user.id)) return prev; //do not select if hex is owned by someone else or hex is not level 1
                if (prev.length >= 1) { // only 1 choices erlaubt
                    return [...prev.slice(1), hex];
                }
                return [...prev, hex];
            }

            if (game.phase === "PLAN") return prev;
            if (game.phase === "PERFORM_EXPAND"){
                if (hex.owner && hex.owner.user.id === user.id) { // ensure hex is owned by player
                    const exploreCount = game.players.filter(p => p.plan[game.cardIndex] === "EXPAND").length;
                    if (prev.length >= (4 - exploreCount)) // ensure either the appropriate number of hexes can be picked depending on chosen cards
                    {
                        return [...prev.slice(1), hex];
                    }
                    return [...prev, hex];
                }
                return prev;
            }
        });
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

    const clearSelection = () => setSelectedHexes([]);

    return { selectedHexes, onHexClick, isSelectable, clearSelection };
}
