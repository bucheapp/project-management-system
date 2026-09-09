import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { useAccessToken } from "../../contexts/AccessTokenContext";
import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./ProjectRequest.module.css";

type ErrorResponse = {
    status: number;
    code: string;
};

type ProjectRequestProps = {
    pending?: boolean;
};

const ProjectRequest = ({
    pending = false,
}: ProjectRequestProps) => {
    const navigate = useNavigate();

    const { projectDisplayId } = useParams<{
        projectDisplayId: string;
    }>();

    const { accessToken, setAccessToken } = useAccessToken();

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const handleJoin = async () => {
        if (!projectDisplayId) {
            setError("プロジェクトが指定されていません。");
            return;
        }

        setLoading(true);
        setError(null);

        const nowAccessToken = await getAccessToken(
            accessToken,
            setAccessToken
        );

        if (nowAccessToken === null) {
            setError("ログインしていません。");
            setLoading(false);
            return;
        }

        try {
            const response = await fetchWithAuth({
                url: `http://localhost:8080/api/projects/${projectDisplayId}/members`,
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                nowAccessToken,
                setAccessToken,
            });

            if (!response.ok) {
                const errorResponse: ErrorResponse =
                    await response.json();

                setError(
                    getErrorMessage(errorResponse.code)
                );
                setLoading(false);
                return;
            }

            navigate(`/projects/${projectDisplayId}`, {
                replace: true,
            });
        } catch {
            setError(
                "プロジェクトへの参加リクエストに失敗しました。"
            );
            setLoading(false);
        }
    };

    const handleCancel = () => {
        navigate("/users/me/profile");
    };

    const isLoading = loading || pending;

    return (
        <div className={styles.page}>
            <main className={styles.content}>
                <div className={styles.card}>
                    <h1 className={styles.title}>
                        プロジェクトに参加していません
                    </h1>

                    <p className={styles.message}>
                        このプロジェクトには参加していません。
                    </p>

                    <p className={styles.question}>
                        {pending
                            ? "プロジェクトへの参加をリクエスト中です。"
                            : "プロジェクトの参加をリクエストしますか?"}
                    </p>

                    {error && (
                        <div className={styles.error}>
                            {error}
                        </div>
                    )}

                    <div className={styles.actions}>
                        <button
                            type="button"
                            className={styles.yesButton}
                            onClick={handleJoin}
                            disabled={isLoading || pending}
                        >
                            {isLoading
                                ? "リクエスト中..."
                                : "はい"}
                        </button>

                        <button
                            type="button"
                            className={styles.noButton}
                            onClick={handleCancel}
                            disabled={isLoading || pending}
                        >
                            いいえ
                        </button>
                    </div>
                </div>
            </main>
        </div>
    );
};

export default ProjectRequest;
