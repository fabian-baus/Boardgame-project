import { Table } from "reactstrap";
import useFetchState from "../util/useFetchState";

export default function DeveloperList() {
    const [developers] = useFetchState([], "/api/v1/developers");
    const imgnotfound = "https://cdn-icons-png.flaticon.com/512/48/48639.png";

    return (
        <div className="admin-page-container">
            <h1 className="text-center">Developers</h1>
            <Table className="mt-4">
                <thead>
                <tr>
                    <th className="text-center">Name</th>
                    <th className="text-center">E-mail</th>
                    <th className="text-center">URL</th>
                    <th className="text-center">Picture</th>
                </tr>
                </thead>
                <tbody>
                {developers.map((d, idx) => (
                    <tr key={d.id ?? idx}>
                        <td className="text-center">{d.name}</td>
                        <td className="text-center">{d.email}</td>
                        <td className="text-center">
                            {d.url ? (
                                <a href={d.url} target="_blank" rel="noreferrer">
                                    {d.url}
                                </a>
                            ) : (
                                "-"
                            )}
                        </td>
                        <td className="text-center">
                            <img
                                src={d.properties?.picUrl || imgnotfound}
                                alt={d.name}
                                width="50"
                                height="50"
                                style={{ objectFit: "cover", borderRadius: 6 }}
                            />
                        </td>
                    </tr>
                ))}
                </tbody>
            </Table>
        </div>
    );
}
