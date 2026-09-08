import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAccessToken } from "../../contexts/AccessTokenContext";
import { getAccessToken } from "../../utils/auth";
import { getErrorMessage } from "../../utils/errorMessage";
import { useUser } from "../../contexts/UserContext";
import { fetchWithAuth } from "../../utils/fetchWithAuth";

type UserResponse = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createdAt: string;
    updatedAt: string;
    permissions: Set<string>;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const Callback = () => {
    const { accessToken, setAccessToken } = useAccessToken();
    const { setUser } = useUser();
    const navigate = useNavigate();

    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const callback = async () => {
            try {
                const nowAccessToken = await getAccessToken(
                    accessToken,
                    setAccessToken
                );

                if (nowAccessToken === null) {
                    setError("ログインしていません。");
                    return;
                }

                const response = await fetchWithAuth({
                    url: "http://localhost:8080/api/users/me",
                    method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    nowAccessToken,
                    setAccessToken,
                });

                if (!response.ok) {
                    const errorResponse: ErrorResponse =
                        await response.json();

                    setError(getErrorMessage(errorResponse.code));
                    return;
                }

                const user: UserResponse = await response.json();

                setUser(user);

                navigate(`/users/me/profile`);
            } catch (error) {
                console.error(error);
                setError("予期しないエラーが発生しました。");
            } finally {
                setLoading(false);
            }
        };

        callback();
    }, [accessToken, setAccessToken, setUser, navigate]);

    if (loading) {
        return <div>ログイン情報を確認しています...</div>;
    }

    if (error) {
        return (
            <div>
                <p>{error}</p>
            </div>
        );
    }

    return null;
};

export default Callback;
