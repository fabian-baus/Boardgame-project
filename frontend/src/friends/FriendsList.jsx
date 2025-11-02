export default function FriendsList({ friends }) {
    return (
        <div className="mb-6">
            {friends.length === 0 ? (
                <p>Feeling lonely? Find some Friends...</p>
            ) : (
                <ul className="border rounded p-2">
                    {friends.map((friend) => (
                        <li key={friend.id} className="flex justify-between items-center mb-2">
                            <span>{friend.username}</span>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}