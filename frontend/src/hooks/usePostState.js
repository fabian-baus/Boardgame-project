import {useState} from "react";

export function usePostState(jwt, setMessage, setVisible) {
    const post = async (url, body, onSuccess) => {
        try {
            const res = await fetch(url, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${jwt}`
                },
                body: JSON.stringify(body),
            });
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            const data = await res.json();
            onSuccess?.(data);
            return data;
        } catch (err) {
            setMessage(err);
            setVisible(true)
            console.error("POST failed:", err);
            throw err;
        }
    };
    return post;
}
