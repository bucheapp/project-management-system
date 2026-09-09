import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./UserProfile.module.css";
import SideBar from "./SideBar";
import { toResourceUrl } from "../../utils/resourceUrl";

type Permission = {
    name: string;
};

type UserResponse = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createdAt: string;
    updatedAt: string;
    permissions: {
        permissions: Permission[];
    };
};

type ErrorResponse = {
    status: number;
    code: string;
};

const UserProfile = () => {
    const { displayId } = useParams<{ displayId: string }>();
    const navigate = useNavigate();

    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();

    const [profileUser, setProfileUser] =
        useState<UserResponse | null>(null);

    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    const isMe = displayId === undefined;

    useEffect(() => {
        const loadUser = async () => {
            setLoading(true);
            setError(null);

            if (isMe) {
                if (user) {
                    setProfileUser(user);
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

                        setError(
                            getErrorMessage(errorResponse.code)
                        );

                        setLoading(false);
                        return;
                    }

                    const userResponse: UserResponse =
                        await response.json();

                    setUser(userResponse);
                    setProfileUser(userResponse);
                } catch {
                    setError(
                        "ユーザー情報の取得に失敗しました。"
                    );
                }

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
                    url: `http://localhost:8080/api/users/${displayId}`,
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

                    setError(
                        getErrorMessage(errorResponse.code)
                    );

                    setLoading(false);
                    return;
                }

                const userResponse: UserResponse =
                    await response.json();

                setProfileUser(userResponse);
            } catch {
                setError(
                    "ユーザー情報の取得に失敗しました。"
                );
            }

            setLoading(false);
        };

        loadUser();
    }, [
        displayId,
        isMe,
        user,
        accessToken,
        setAccessToken,
        setUser,
    ]);

    const handleEdit = () => {
        navigate("/users/me/profile/edit");
    };

    if (loading) {
        return (
            <div className={styles.page}>
                <SideBar selected="profile" />

                <main className={styles.content}>
                    <div className={styles.message}>
                        読み込み中...
                    </div>
                </main>
            </div>
        );
    }

    if (error) {
        return (
            <div className={styles.page}>
                <SideBar selected="profile" />

                <main className={styles.content}>
                    <div className={styles.error}>
                        {error}
                    </div>
                </main>
            </div>
        );
    }

    if (!profileUser) {
        return (
            <div className={styles.page}>
                <SideBar selected="profile" isMe={isMe} displayCreateUser={
                    user?.permissions.permissions.some(
                        (permission) => permission.name === "CREATE_USER"
                    )
                    || false} />

                <main className={styles.content}>
                    <div className={styles.message}>
                        ユーザー情報がありません。
                    </div>
                </main>
            </div>
        );
    }

    const createdAt = new Date(
        profileUser.createdAt
    ).toLocaleDateString("ja-JP");

    return (
        <div className={styles.page}>
                <SideBar selected="profile" isMe={isMe} displayCreateUser={
                    user?.permissions.permissions.some(
                        (permission) => permission.name === "CREATE_USER"
                    )
                    || false} />

            <main className={styles.content}>
                <h1 className={styles.title}>
                    プロフィール
                </h1>

                <div className={styles.profile}>
                    <div className={styles.header}>
                        <img
                            className={styles.icon}
                            src={toResourceUrl("public/icons/", profileUser.iconUrl)}
                            alt={`${profileUser.displayName}のアイコン`}
                        />

                        <div className={styles.userInfo}>
                            <h2 className={styles.displayName}>
                                {profileUser.name}
                            </h2>

                            <p className={styles.displayId}>
                                @{profileUser.displayName}
                            </p>
                        </div>
                    </div>

                    <div className={styles.details}>
                        <div className={styles.detail}>
                            <span className={styles.label}>
                                名前
                            </span>

                            <span className={styles.value}>
                                {profileUser.name}
                            </span>
                        </div>

                        <div className={styles.detail}>
                            <span className={styles.label}>
                                表示名
                            </span>

                            <span className={styles.value}>
                                @{profileUser.displayName}
                            </span>
                        </div>

                        <div className={styles.detail}>
                            <span className={styles.label}>
                                作成日
                            </span>

                            <span className={styles.value}>
                                {createdAt}
                            </span>
                        </div>
                    </div>

                    {isMe && (
                        <button
                            className={styles.editButton}
                            onClick={handleEdit}
                        >
                            編集
                        </button>
                    )}
                </div>
            </main>
        </div>
    );
};

export default UserProfile;
