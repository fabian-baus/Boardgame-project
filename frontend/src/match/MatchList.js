import { useState } from "react";
import tokenService from "../services/token.service";
import useFetchState from "../util/useFetchState";
import getErrorModal from "../util/getErrorModal";
import { Button, ButtonGroup, Table } from "reactstrap";
import {Link, useSearchParams} from "react-router-dom";


const jwt = tokenService.getLocalAccessToken();

export default function MatchList() {
    const [searchParams] = useSearchParams();
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const url = searchParams.get("status") ? "/api/v1/matches?status=" + searchParams.get("status") : "/api/v1/matches"
    const [matches, setMatches] = useFetchState(
        [],
        url,
        jwt,
        setMessage,
        setVisible
    );

    const matchesList =
        matches.map((match) => {
            const status = !match.start ? 'Waiting' : (match.finish ? 'Finished' : 'In Progress');
            const players = match.players ? match.players.map(p => p.username).join(', ') : '';

            return (
                <tr key={match.id}>
                    <td className="text-center">{match.name}</td>
                    <td className="text-center">{match.code?"private":"public"}</td>
                    <td className="text-center">{match.start || ''}</td>
                    <td className="text-center">{match.finish || ''}</td>
                    <td className="text-center">{status}</td>
                    <td className="text-center">{match.creator ? match.creator.username : ''}</td>
                    <td className="text-center">{players}</td>
                    <td className="text-center">
                        <ButtonGroup>
                            {(match.start == null) ? (
                            <Button
                                size="sm"
                                color="primary"
                                aria-label={"join " + match.name}
                                tag={Link}
                                to={"/game-lobby/" + match.id}
                            >
                                Join
                            </Button>)
                                :
                                (<Button
                                size="sm"
                                color="secondary"
                                aria-label={"join " + match.name}
                                tag={Link}
                                to={"/archive/" + match.id}
                            >
                                View
                            </Button>)}
                        </ButtonGroup>
                    </td>
                </tr>
            );
        });


    const modal = getErrorModal(setVisible, visible, message);

    return (
        <div>
            <div className="admin-page-container">
                <h1 className="text-center">Matches</h1>
                {modal}
                <div>
                    <Table aria-label="matches" className="mt-4">
                        <thead>
                        <tr>
                            <th width="10%" className="text-center">Name</th>
                            <th width="10%" className="text-center">Type</th>
                            <th width="15%" className="text-center">Start</th>
                            <th width="15%" className="text-center">Finish</th>
                            <th width="10%" className="text-center">Status</th>
                            <th width="10%" className="text-center">Creator</th>
                            <th width="15%" className="text-center">Players</th>
                            <th width="15%" className="text-center">Actions</th>
                        </tr>
                        </thead>
                        <tbody>{matchesList}</tbody>
                    </Table>
                </div>
            </div>
        </div>
    );
}
