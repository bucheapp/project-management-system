import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./PermissionChange.module.css";
import UserIcon from "../user/UserIcon";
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

type ProjectPermissionResponse = {
    projectPermissions: string[];
};

type ErrorResponse = {
    status: number;
    code: string;
};

type PermissionDefinition = {
    name: string;
    label: string;
};

type PermissionGroup = {
    name: string;
    permissions: PermissionDefinition[];
};

const PERMISSION_GROUPS: PermissionGroup[] = [
    {
        name: "プロジェクト",
        permissions: [
            { name: "EDIT", label: "プロジェクトを編集" },
            { name: "DELETE", label: "プロジェクトを削除" },
        ],
    },
    {
        name: "プロジェクトコメント",
        permissions: [
            {
                name: "VIEW_PROJECT_COMMENT",
                label: "コメントを閲覧",
            },
            {
                name: "CREATE_PROJECT_COMMENT",
                label: "コメントを作成",
            },
            {
                name: "DELETE_PROJECT_COMMENT",
                label: "コメントを削除",
            },
        ],
    },
    {
        name: "タスク",
        permissions: [
            {
                name: "CREATE_TASK",
                label: "タスクを作成",
            },
            {
                name: "EDIT_TASK",
                label: "タスクを編集",
            },
            {
                name: "EDIT_TASK_PROGRESS",
                label: "タスクの進捗を編集",
            },
            {
                name: "DELETE_TASK",
                label: "タスクを削除",
            },
        ],
    },
    {
        name: "タスクコメント",
        permissions: [
            {
                name: "VIEW_TASK_COMMENT",
                label: "コメントを閲覧",
            },
            {
                name: "CREATE_TASK_COMMENT",
                label: "コメントを作成",
            },
            {
                name: "DELETE_TASK_COMMENT",
                label: "コメントを削除",
            },
        ],
    },
    {
        name: "イベント",
        permissions: [
            {
                name: "CREATE_EVENT",
                label: "イベントを作成",
            },
            {
                name: "EDIT_EVENT",
                label: "イベントを編集",
            },
            {
                name: "DELETE_EVENT",
                label: "イベントを削除",
            },
        ],
    },
    {
        name: "イベントコメント",
        permissions: [
            {
                name: "VIEW_EVENT_COMMENT",
                label: "コメントを閲覧",
            },
            {
                name: "CREATE_EVENT_COMMENT",
                label: "コメントを作成",
            },
            {
                name: "DELETE_EVENT_COMMENT",
                label: "コメントを削除",
            },
        ],
    },
    {
        name: "お知らせ",
        permissions: [
            {
                name: "CREATE_ANNOUNCEMENT",
                label: "お知らせを作成",
            },
            {
                name: "EDIT_ANNOUNCEMENT",
                label: "お知らせを編集",
            },
            {
                name: "DELETE_ANNOUNCEMENT",
                label: "お知らせを削除",
            },
        ],
    },
    {
        name: "お知らせコメント",
        permissions: [
            {
                name: "VIEW_ANNOUNCEMENT_COMMENT",
                label: "コメントを閲覧",
            },
            {
                name: "CREATE_ANNOUNCEMENT_COMMENT",
                label: "コメントを作成",
            },
            {
                name: "DELETE_ANNOUNCEMENT_COMMENT",
                label: "コメントを削除",
            },
        ],
    },
    {
        name: "ドキュメント",
        permissions: [
            {
                name: "VIEW_DOCUMENT",
                label: "ドキュメントを閲覧",
            },
            {
                name: "CREATE_DOCUMENT",
                label: "ドキュメントを作成",
            },
            {
                name: "DELETE_DOCUMENT",
                label: "ドキュメントを削除",
            },
        ],
    },
    {
        name: "ドキュメントコメント",
        permissions: [
            {
                name: "VIEW_DOCUMENT_COMMENT",
                label: "コメントを閲覧",
            },
            {
                name: "CREATE_DOCUMENT_COMMENT",
                label: "コメントを作成",
            },
            {
                name: "DELETE_DOCUMENT_COMMENT",
                label: "コメントを削除",
            },
        ],
    },
    {
        name: "権限",
        permissions: [
            {
                name: "GRANT_PERMISSION",
                label: "権限を付与",
            },
            {
                name: "REVOKE_PERMISSION",
                label: "権限を剥奪",
            },
        ],
    },
    {
        name: "メンバー管理",
        permissions: [
            {
                name: "KICK_MEMBER",
                label: "メンバーをキック",
            },
            {
                name: "BAN_MEMBER",
                label: "メンバーをBAN",
            },
            {
                name: "MEMBER_APPROVAL",
                label: "メンバーの参加を承認",
            },
        ],
    },
];

const PermissionChange = () => {
    const navigate = useNavigate();

    const { projectDisplayId, memberDisplayId } = useParams<{
        projectDisplayId: string;
        memberDisplayId: string;
    }>();

    const { user, setUser } = useUser();

    const { accessToken, setAccessToken } =
        useAccessToken();

    const [myProjectPermissions, setMyProjectPermissions] =
        useState<Set<string>>(new Set());

    const [memberPermissions, setMemberPermissions] =
        useState<Set<string>>(new Set());

    const [originalPermissions, setOriginalPermissions] =
        useState<Set<string>>(new Set());

    const [loading, setLoading] = useState(true);

    const [saving, setSaving] = useState(false);

    const [error, setError] = useState<string | null>(null);

    const getAuthenticatedAccessToken = async (): Promise<
        string | null
    > => {
        let nowAccessToken = accessToken;

        if (!nowAccessToken) {
            nowAccessToken = await getAccessToken(
                accessToken,
                setAccessToken
            );
        }

        return nowAccessToken;
    };

    const loadUser = async (nowAccessToken: string) => {
        if (user !== null) {
            return true;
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

            setError(
                getErrorMessage(errorResponse.code)
            );

            return false;
        }

        const currentUser: UserResponse =
            await response.json();

        setUser(currentUser);

        return true;
    };

    const loadMyProjectPermissions = async (
        nowAccessToken: string
    ) => {
        if (!projectDisplayId) {
            throw new Error("URLが正しくありません。");
        }

        const response = await fetchWithAuth({
            url:
                `http://localhost:8080/api/projects/` +
                `${projectDisplayId}/members/me/permissions`,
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

            throw new Error(
                getErrorMessage(errorResponse.code)
            );
        }

        const data: ProjectPermissionResponse =
            await response.json();

        setMyProjectPermissions(
            new Set(data.projectPermissions ?? [])
        );
    };

    const loadMemberPermissions = async (
        nowAccessToken: string
    ) => {
        if (!projectDisplayId || !memberDisplayId) {
            throw new Error("URLが正しくありません。");
        }

        const response = await fetchWithAuth({
            url:
                `http://localhost:8080/api/projects/` +
                `${projectDisplayId}/members/` +
                `${memberDisplayId}/permissions`,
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

            throw new Error(
                getErrorMessage(errorResponse.code)
            );
        }

        const data: ProjectPermissionResponse =
            await response.json();

        const permissions = new Set(
            data.projectPermissions ?? []
        );

        setMemberPermissions(new Set(permissions));
        setOriginalPermissions(new Set(permissions));
    };

    useEffect(() => {
        const load = async () => {
            setLoading(true);
            setError(null);

            try {
                const nowAccessToken =
                    await getAuthenticatedAccessToken();

                if (nowAccessToken === null) {
                    setError("ログインしていません。");
                    return;
                }

                const userLoaded =
                    await loadUser(nowAccessToken);

                if (!userLoaded) {
                    return;
                }

                await loadMyProjectPermissions(
                    nowAccessToken
                );

                await loadMemberPermissions(
                    nowAccessToken
                );
            } catch (error) {
                if (error instanceof Error) {
                    setError(error.message);
                } else {
                    setError(
                        "権限情報の取得に失敗しました。"
                    );
                }
            } finally {
                setLoading(false);
            }
        };

        load();
    }, [
        projectDisplayId,
        memberDisplayId,
        user,
        accessToken,
        setUser,
        setAccessToken,
    ]);

    const canChangePermission = (
        permissionName: string
    ) => {
        return myProjectPermissions.has(permissionName);
    };

    const hasUnauthorizedMemberPermission =
        useMemo(() => {
            return Array.from(memberPermissions).some(
                (permission) =>
                    !myProjectPermissions.has(permission)
            );
        }, [
            memberPermissions,
            myProjectPermissions,
        ]);

    const handlePermissionChange = (
        permissionName: string,
        checked: boolean
    ) => {
        if (
            hasUnauthorizedMemberPermission ||
            !canChangePermission(permissionName)
        ) {
            return;
        }

        setMemberPermissions((previous) => {
            const next = new Set(previous);

            if (checked) {
                next.add(permissionName);
            } else {
                next.delete(permissionName);
            }

            return next;
        });
    };

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        if (hasUnauthorizedMemberPermission) {
            setError(
                "このメンバーは、自分が持っていない権限を所持しているため変更できません。"
            );
            return;
        }

        setError(null);
        setSaving(true);

        try {
            const nowAccessToken =
                await getAuthenticatedAccessToken();

            if (nowAccessToken === null) {
                setError("ログインしていません。");
                return;
            }

            const grantPermissions = Array.from(
                memberPermissions
            ).filter(
                (permission) =>
                    !originalPermissions.has(permission)
            );

            const revokePermissions = Array.from(
                originalPermissions
            ).filter(
                (permission) =>
                    !memberPermissions.has(permission)
            );

            if (
                grantPermissions.length === 0 &&
                revokePermissions.length === 0
            ) {
                navigate(
                    `/projects/${projectDisplayId}/members`
                );
                return;
            }

            if (grantPermissions.length > 0) {
                const response = await fetchWithAuth({
                    url:
                        `http://localhost:8080/api/projects/` +
                        `${projectDisplayId}/members/` +
                        `${memberDisplayId}/permissions/grant`,
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        projectPermissions:
                            grantPermissions,
                    }),
                    nowAccessToken,
                    setAccessToken,
                });

                if (!response.ok) {
                    const errorResponse: ErrorResponse =
                        await response.json();

                    setError(
                        getErrorMessage(
                            errorResponse.code
                        )
                    );
                    return;
                }
            }

            if (revokePermissions.length > 0) {
                const response = await fetchWithAuth({
                    url:
                        `http://localhost:8080/api/projects/` +
                        `${projectDisplayId}/members/` +
                        `${memberDisplayId}/permissions/revoke`,
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        projectPermissions:
                            revokePermissions,
                    }),
                    nowAccessToken,
                    setAccessToken,
                });

                if (!response.ok) {
                    const errorResponse: ErrorResponse =
                        await response.json();

                    setError(
                        getErrorMessage(
                            errorResponse.code
                        )
                    );
                    return;
                }
            }

            navigate(
                `/projects/${projectDisplayId}/members`
            );
        } catch {
            setError("権限の変更に失敗しました。");
        } finally {
            setSaving(false);
        }
    };

    const handleCancel = () => {
        navigate(
            `/projects/${projectDisplayId}/members`
        );
    };

    if (loading) {
        return (
            <div className={styles.container}>
                <div className={styles.formCard}>
                    <div className={styles.loading}>
                        権限情報を読み込み中...
                    </div>
                </div>
            </div>
        );
    }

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
                    権限を変更
                </h1>

                <p className={styles.description}>
                    付与する権限を選択してください。
                </p>

                {hasUnauthorizedMemberPermission && (
                    <div className={styles.error}>
                        このメンバーは、自分が持っていない権限を所持しているため変更できません。
                    </div>
                )}

                {error &&
                    !hasUnauthorizedMemberPermission && (
                        <div className={styles.error}>
                            {error}
                        </div>
                    )}

                <form
                    className={styles.form}
                    onSubmit={handleSubmit}
                >
                    {PERMISSION_GROUPS.map((group) => {
                        const availablePermissions =
                            group.permissions.filter(
                                (permission) =>
                                    canChangePermission(
                                        permission.name
                                    )
                            );

                        if (
                            availablePermissions.length ===
                            0
                        ) {
                            return null;
                        }

                        return (
                            <div
                                className={
                                    styles.permissionGroup
                                }
                                key={group.name}
                            >
                                <h2
                                    className={
                                        styles.groupTitle
                                    }
                                >
                                    {group.name}
                                </h2>

                                <div
                                    className={
                                        styles.permissionList
                                    }
                                >
                                    {availablePermissions.map(
                                        (permission) => {
                                            const checked =
                                                memberPermissions.has(
                                                    permission.name
                                                );

                                            return (
                                                <label
                                                    key={
                                                        permission.name
                                                    }
                                                    className={
                                                        styles.permissionItem
                                                    }
                                                >
                                                    <input
                                                        type="checkbox"
                                                        checked={
                                                            checked
                                                        }
                                                        disabled={
                                                            saving ||
                                                            hasUnauthorizedMemberPermission
                                                        }
                                                        onChange={(
                                                            event
                                                        ) =>
                                                            handlePermissionChange(
                                                                permission.name,
                                                                event
                                                                    .target
                                                                    .checked
                                                            )
                                                        }
                                                    />

                                                    <span
                                                        className={
                                                            styles.permissionText
                                                        }
                                                    >
                                                        {
                                                            permission.label
                                                        }
                                                    </span>
                                                </label>
                                            );
                                        }
                                    )}
                                </div>
                            </div>
                        );
                    })}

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
                            disabled={
                                saving ||
                                hasUnauthorizedMemberPermission
                            }
                        >
                            {saving
                                ? "変更中..."
                                : "変更を保存"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default PermissionChange;
