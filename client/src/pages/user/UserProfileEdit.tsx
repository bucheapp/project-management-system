import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./UserProfileEdit.module.css";
import { toResourceUrl } from "../../utils/resourceUrl";

type UserResponse = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createdAt: string;
    updatedAt: string;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const UserProfileEdit = () => {
    const navigate = useNavigate();

    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();

    const [name, setName] = useState("");
    const [displayName, setDisplayName] = useState("");
    const [iconFile, setIconFile] = useState<File | null>(null);
    const [iconPreview, setIconPreview] = useState<string | null>(null);

    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    useEffect(() => {
        const loadUser = async () => {
            if (user) {
                setName(user.name);
                setDisplayName(user.displayName);
                setIconPreview(
                    toResourceUrl("public/icons/", user.iconUrl)
                );
                setLoading(false);
                return;
            }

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
                    setLoading(false);
                    return;
                }

                const userResponse: UserResponse =
                    await response.json();

                setUser(userResponse);
                setName(userResponse.name);
                setDisplayName(userResponse.displayName);
                setIconPreview(userResponse.iconUrl);
            } catch {
                setError("ユーザー情報の取得に失敗しました。");
            }

            setLoading(false);
        };

        loadUser();
    }, [
        user,
        accessToken,
        setAccessToken,
        setUser,
    ]);

    const handleIconChange = (
        event: React.ChangeEvent<HTMLInputElement>
    ) => {
        const file = event.target.files?.[0];

        if (!file) {
            return;
        }

        setIconFile(file);

        const previewUrl = URL.createObjectURL(file);
        setIconPreview(previewUrl);
    };

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        setError(null);
        setSaving(true);

        const nowAccessToken = await getAccessToken(
            accessToken,
            setAccessToken
        );

        if (nowAccessToken === null) {
            setError("ログインしていません。");
            setSaving(false);
            return;
        }

        try {
            const formData = new FormData();

            formData.append("name", name);
            formData.append("displayName", displayName);

            if (iconFile) {
                formData.append("iconFile", iconFile);
            }

            const response = await fetchWithAuth({
                url: "http://localhost:8080/api/users/me",
                method: "PUT",
                headers: {
                },
                body: formData,
                nowAccessToken,
                setAccessToken,
            });

            if (!response.ok) {
                const errorResponse: ErrorResponse =
                    await response.json();

                setError(getErrorMessage(errorResponse.code));
                setSaving(false);
                return;
            }

            const getResponse = await fetchWithAuth({
                url: "http://localhost:8080/api/users/me",
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                },
                nowAccessToken,
                setAccessToken,
            });

            if (!getResponse.ok) {
                const errorResponse: ErrorResponse =
                    await getResponse.json();

                setError(getErrorMessage(errorResponse.code));
                setSaving(false);
                return;
            }

            const updatedUser: UserResponse =
                await getResponse.json();

            setUser(updatedUser);

            navigate("/users/me/profile");
        } catch {
            setError("ユーザー情報の更新に失敗しました。");
        }

        setSaving(false);
    };

    const handleCancel = () => {
        navigate("/users/me/profile");
    };

    if (loading) {
        return (
            <div className={styles.container}>
                <div className={styles.message}>
                    読み込み中...
                </div>
            </div>
        );
    }

    if (error && !user) {
        return (
            <div className={styles.container}>
                <div className={styles.error}>
                    {error}
                </div>
            </div>
        );
    }

    return (
        <div className={styles.container}>
            <div className={styles.profile}>
                <h1 className={styles.title}>
                    プロフィールを編集
                </h1>

                {error && (
                    <div className={styles.error}>
                        {error}
                    </div>
                )}

                <form
                    className={styles.form}
                    onSubmit={handleSubmit}
                >
                    <div className={styles.iconSection}>
                        <img
                            className={styles.icon}
                            src={
                                iconPreview ||
                                toResourceUrl("public/icons/", user?.iconUrl || "")
                            }
                            alt="プロフィールアイコン"
                        />

                        <label className={styles.iconButton}>
                            アイコンを変更
                            <input
                                className={styles.fileInput}
                                type="file"
                                accept="image/*"
                                onChange={handleIconChange}
                            />
                        </label>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="name"
                        >
                            名前
                        </label>

                        <input
                            id="name"
                            className={styles.input}
                            type="text"
                            value={name}
                            onChange={(event) =>
                                setName(event.target.value)
                            }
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
                            className={styles.input}
                            type="text"
                            value={displayName}
                            onChange={(event) =>
                                setDisplayName(event.target.value)
                            }
                        />
                    </div>

                    <div className={styles.buttons}>
                        <button
                            type="button"
                            className={styles.cancelButton}
                            onClick={handleCancel}
                            disabled={saving}
                        >
                            キャンセル
                        </button>

                        <button
                            type="submit"
                            className={styles.saveButton}
                            disabled={saving}
                        >
                            {saving ? "保存中..." : "保存"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default UserProfileEdit;