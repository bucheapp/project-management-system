import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { getErrorMessage } from "../../utils/errorMessage";
import styles from "./UserLogin.module.css";

export default function UserLogin() {
    const navigate = useNavigate();

    const [displayName, setDisplayName] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (
        event: FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        setError("");

        if (!displayName.trim() || !password) {
            setError(
                "表示名とパスワードを入力してください。"
            );
            return;
        }

        setLoading(true);

        try {
            const loginResponse = await fetch(
                "http://localhost:8080/api/auth/login",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    credentials: "include",
                    body: JSON.stringify({
                        displayName: displayName.trim(),
                        password,
                    }),
                }
            );

            if (!loginResponse.ok) {
                let errorCode = "";

                try {
                    const errorBody =
                        await loginResponse.json();

                    errorCode = errorBody.code ?? "";
                } catch {
                    // JSONではないレスポンスの場合
                }

                setError(
                    errorCode
                        ? getErrorMessage(errorCode)
                        : "ログインに失敗しました。"
                );

                return;
            }

            navigate("/users/me/profile");
        } catch(e) {
            console.error(e);
            setError(
                "サーバーとの通信に失敗しました。"
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <main className={styles.container}>
            <form
                className={styles.form}
                onSubmit={handleSubmit}
            >
                <h1 className={styles.title}>
                    ログイン
                </h1>

                <div className={styles.field}>
                    <label
                        className={styles.label}
                        htmlFor="displayName"
                    >
                        表示名
                    </label>

                    <input
                        id="displayName"
                        name="displayName"
                        type="text"
                        autoComplete="username"
                        value={displayName}
                        onChange={(event) =>
                            setDisplayName(event.target.value)
                        }
                        disabled={loading}
                        className={styles.input}
                        placeholder="表示名を入力"
                    />
                </div>

                <div className={styles.field}>
                    <label
                        className={styles.label}
                        htmlFor="password"
                    >
                        パスワード
                    </label>

                    <input
                        id="password"
                        name="password"
                        type="password"
                        autoComplete="current-password"
                        value={password}
                        onChange={(event) =>
                            setPassword(event.target.value)
                        }
                        disabled={loading}
                        className={styles.input}
                        placeholder="パスワードを入力"
                    />
                </div>

                {error && (
                    <p
                        className={styles.error}
                        role="alert"
                    >
                        {error}
                    </p>
                )}

                <button
                    type="submit"
                    className={styles.button}
                    disabled={loading}
                >
                    {loading
                        ? "ログイン中..."
                        : "ログイン"}
                </button>
            </form>
        </main>
    );
}
