import { useState } from "react";
import { useNavigate } from "react-router-dom";

import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./UserNew.module.css";
import SideBar from "./SideBar";

type UserRequest = {
    name: string;
    displayName: string;
    email: string;
    password: string;
};

type UserResponse = {
    displayId: string;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const UserNew = () => {
    const navigate = useNavigate();

    const { accessToken, setAccessToken } = useAccessToken();

    const [form, setForm] = useState<UserRequest>({
        name: "",
        displayName: "",
        email: "",
        password: "",
    });

    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    const handleChange = (
        event: React.ChangeEvent<HTMLInputElement>
    ) => {
        const { name, value } = event.target;

        setForm((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        setError(null);

        if (!form.name.trim()) {
            setError("名前を入力してください。");
            return;
        }

        if (!form.displayName.trim()) {
            setError("表示名を入力してください。");
            return;
        }

        if (!form.password) {
            setError("パスワードを入力してください。");
            return;
        }

        const nowAccessToken = await getAccessToken(
            accessToken,
            setAccessToken
        );

        if (nowAccessToken === null) {
            setError("ログインしていません。");
            return;
        }

        setLoading(true);

        try {
            const response = await fetchWithAuth({
                url: "http://localhost:8080/api/users",
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(form),
                nowAccessToken,
                setAccessToken,
            });

            if (!response.ok) {
                const errorResponse: ErrorResponse =
                    await response.json();

                setError(
                    getErrorMessage(errorResponse.code)
                );

                return;
            }

            const userResponse: UserResponse =
                await response.json();

            navigate(
                `/users/${userResponse.displayId}/profile`
            );
        } catch {
            setError(
                "ユーザーの作成に失敗しました。"
            );
        } finally {
            setLoading(false);
        }
    };

    const handleCancel = () => {
        navigate("/users");
    };

    return (
        <div className={styles.page}>
            <SideBar
                selected="create_user"
                displayCreateUser={true}
            />

            <main className={styles.content}>
                <h1 className={styles.title}>
                    ユーザー作成
                </h1>

                <form
                    className={styles.form}
                    onSubmit={handleSubmit}
                >
                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="name"
                        >
                            名前
                        </label>

                        <input
                            id="name"
                            name="name"
                            type="text"
                            className={styles.input}
                            value={form.name}
                            onChange={handleChange}
                            disabled={loading}
                            autoComplete="name"
                        />
                    </div>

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
                            className={styles.input}
                            value={form.displayName}
                            onChange={handleChange}
                            disabled={loading}
                            autoComplete="username"
                        />

                        <p className={styles.description}>
                            プロフィールなどで表示される名前です。
                        </p>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="email"
                        >
                            メールアドレス
                        </label>

                        <input
                            id="email"
                            name="email"
                            type="email"
                            className={styles.input}
                            value={form.email}
                            onChange={handleChange}
                            disabled={loading}
                            autoComplete="email"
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
                            className={styles.input}
                            value={form.password}
                            onChange={handleChange}
                            disabled={loading}
                            autoComplete="new-password"
                        />
                    </div>

                    {error && (
                        <div className={styles.error}>
                            {error}
                        </div>
                    )}

                    <div className={styles.actions}>
                        <button
                            type="button"
                            className={styles.cancelButton}
                            onClick={handleCancel}
                            disabled={loading}
                        >
                            キャンセル
                        </button>

                        <button
                            type="submit"
                            className={styles.createButton}
                            disabled={loading}
                        >
                            {loading
                                ? "作成中..."
                                : "ユーザーを作成"}
                        </button>
                    </div>
                </form>
            </main>
        </div>
    );
};

export default UserNew;
