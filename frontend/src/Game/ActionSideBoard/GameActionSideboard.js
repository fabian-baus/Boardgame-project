import CommandPlanner from "./CommandPlanner";
import InitialPlacing from "./InitialPlacing";
import PerformStep from "./PerformStep";
import ExploitSelectView from "./ExploitSelectView";


export default function GameActionSideboard({
                                        game,
                                        onPlansSubmit,
                                        onInitialSubmit,
                                        onExpandSubmit,
                                        onExploreSubmit,
                                        onExterminateSubmit,
                                        onExploitSelectSubmit,
                                        onExploitScoreReady,
                                        skipExterminate,
                                        skipExplore,
                                        isPlacing,
                                        playingUser
                                    }) {
    if (game.phase === "PLAN") {
        return (
            <CommandPlanner
                onSubmit={onPlansSubmit}
                colorClass="emerald"
                game={game}
            />
        );
    } else if (game.phase === "INITIAL_PLACING") {
        return (
            <InitialPlacing
                onSubmit={onInitialSubmit}
                game={game}
                isPlacing={isPlacing}
            />
        );
    } else if (game.phase.startsWith("PERFORM")) {
        return (
            <PerformStep
                submitExpand={onExpandSubmit}
                submitExplore={onExploreSubmit}
                submitExterminate={onExterminateSubmit}
                skipExterminate={skipExterminate}
                skipExplore={skipExplore}
                game={game}
                playingUser={playingUser}
            />
        );
    } else if (game.phase === "EXPLOIT_SELECT" || game.phase === "EXPLOIT_SCORE") {
        return (
            <ExploitSelectView
                onSubmit={onExploitSelectSubmit}
                onScoreReady={onExploitScoreReady}
            />
        );
    }
    return null;
}
