import { useState } from "react";
import { useNavigate } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./ProjectNew.module.css";
import { useProject } from "../../contexts/ProjectContext";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";

type ProjectRequest = {
    title: string;
    description: string;
    startDate: string | null;
    endDate: string | null;
};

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

type MemberResponse = {
    displayId: string;
    user: UserResponse;
    projectPermissions: Set<string>;
    state: string;
    createdAt: string;
    updatedAt: string;
};

type ProjectResponse = {
    displayId: string;
    title: string;
    description: string;
    creator: MemberResponse;
    owner: MemberResponse;
    startDate: string;
    endDate: string;
    createdAt: string;
    archivedAt: string | null;
    updatedAt: string;
    deletedAt: string | null;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const ProjectNew = () => {
    const navigate = useNavigate();

    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();
    const { setProject } = useProject();

    const [title, setTitle] = useState("");
    const [description, setDescription] = useState("");

    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");

    const [noStartDate, setNoStartDate] = useState(false);
    const [noEndDate, setNoEndDate] = useState(false);

    const [error, setError] = useState<string | null>(null);
    const [saving, setSaving] = useState(false);

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        setError(null);
        setSaving(true);

        try {
            let nowAccessToken = accessToken;

            if (!user) {
                nowAccessToken = await getAccessToken(
                    accessToken,
                    setAccessToken
                );

                if (nowAccessToken === null) {
                    setError("ログインしていません。");
                    setSaving(false);
                    return;
                }

                const userResponse = await fetchWithAuth({
                    url: "http://localhost:8080/api/users/me",
                    method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    nowAccessToken,
                    setAccessToken,
                });

                if (!userResponse.ok) {
                    const errorResponse: ErrorResponse =
                        await userResponse.json();

                    setError(getErrorMessage(errorResponse.code));
                    setSaving(false);
                    return;
                }

                const userData: UserResponse =
                    await userResponse.json();

                setUser(userData);
            }

            if (!nowAccessToken) {
                nowAccessToken = await getAccessToken(
                    accessToken,
                    setAccessToken
                );

                if (nowAccessToken === null) {
                    setError("ログインしていません。");
                    setSaving(false);
                    return;
                }
            }

            const projectRequest: ProjectRequest = {
                title,
                description,
                startDate:
                    noStartDate || !startDate
                        ? null
                        : new Date(startDate).toISOString(),
                endDate:
                    noEndDate || !endDate
                        ? null
                        : new Date(endDate).toISOString(),
            };

            const response = await fetchWithAuth({
                url: "http://localhost:8080/api/projects",
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(projectRequest),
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

            const projectResponse: ProjectResponse =
                await response.json();

            setProject(projectResponse);

            navigate(
                `/projects/${projectResponse.displayId}`
            );
        } catch {
            setError("プロジェクトの作成に失敗しました。");
        } finally {
            setSaving(false);
        }
    };

    const handleCancel = () => {
        navigate("/users/me/projects");
    };

    return (
        <div className={styles.container}>
            <UserIcon
                iconUrl={toResourceUrl(
                    "public/icons/",
                    user?.iconUrl || ""
                )}
            />
            <div className={styles.formCard}>
                <h1 className={styles.title}>
                    プロジェクトを作成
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
                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="title"
                        >
                            タイトル
                        </label>

                        <input
                            id="title"
                            className={styles.input}
                            type="text"
                            value={title}
                            onChange={(event) =>
                                setTitle(event.target.value)
                            }
                            required
                        />
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="description"
                        >
                            説明
                        </label>

                        <textarea
                            id="description"
                            className={styles.textarea}
                            value={description}
                            onChange={(event) =>
                                setDescription(event.target.value)
                            }
                            rows={6}
                        />
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="startDate"
                        >
                            開始日
                        </label>

                        <input
                            id="startDate"
                            className={styles.input}
                            type="datetime-local"
                            value={startDate}
                            onChange={(event) =>
                                setStartDate(event.target.value)
                            }
                            disabled={noStartDate}
                        />

                        <label className={styles.checkboxLabel}>
                            <input
                                type="checkbox"
                                checked={noStartDate}
                                onChange={(event) => {
                                    setNoStartDate(event.target.checked);

                                    if (event.target.checked) {
                                        setStartDate("");
                                    }
                                }}
                            />
                            指定しない
                        </label>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="endDate"
                        >
                            終了日
                        </label>

                        <input
                            id="endDate"
                            className={styles.input}
                            type="datetime-local"
                            value={endDate}
                            onChange={(event) =>
                                setEndDate(event.target.value)
                            }
                            disabled={noEndDate}
                        />

                        <label className={styles.checkboxLabel}>
                            <input
                                type="checkbox"
                                checked={noEndDate}
                                onChange={(event) => {
                                    setNoEndDate(event.target.checked);

                                    if (event.target.checked) {
                                        setEndDate("");
                                    }
                                }}
                            />
                            指定しない
                        </label>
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
                            className={styles.createButton}
                            disabled={saving}
                        >
                            {saving ? "作成中..." : "作成"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default ProjectNew;