import { useEffect, useState } from "react";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./MemberApproval.module.css";
import { toResourceUrl } from "../../utils/resourceUrl";

type MemberState =
    | "PENDING"
    | "JOINING"
    | "LEFT"
    | "KICKED"
    | "BANNED";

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
    projectPermissions: Set<string> | string[];
    state: MemberState;
    createdAt: string;
    updatedAt: string;
};

type MemberResponses = {
    members: MemberResponse[];
};

type ErrorResponse = {
    status: number;
    code: string;
};

type UpdateMemberStateRequest = {
    state: MemberState;
};

const DEFAULT_PAGE = 0;
const DEFAULT_SIZE = 20;
const DEFAULT_SORT_BY = "createdAt";
const DEFAULT_DIRECTION = "ASC";

type MemberApprovalProps = {
    projectDisplayId: string;
    onClose: () => void;
};

const MemberApproval = ({
    projectDisplayId,
    onClose,
}: MemberApprovalProps) => {
    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();

    const [members, setMembers] = useState<MemberResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [approvingMemberId, setApprovingMemberId] =
        useState<string | null>(null);

    const loadPendingMembers = async () => {
        if (!projectDisplayId) {
            setError("プロジェクトが指定されていません。");
            setLoading(false);
            return;
        }

        setLoading(true);
        setError(null);

        let nowAccessToken = accessToken;

        try {
            if (nowAccessToken === null) {
                nowAccessToken = await getAccessToken(
                    accessToken,
                    setAccessToken
                );

                if (nowAccessToken === null) {
                    setError("ログインしていません。");
                    setLoading(false);
                    return;
                }
            }

            if (user === null) {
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

                    setError(
                        getErrorMessage(errorResponse.code)
                    );
                    setLoading(false);
                    return;
                }

                const currentUser: UserResponse =
                    await userResponse.json();

                setUser(currentUser);
            }

            const response = await fetchWithAuth({
                url:
                    `http://localhost:8080/api/projects/${projectDisplayId}/members` +
                    `?page=${DEFAULT_PAGE}` +
                    `&size=${DEFAULT_SIZE}` +
                    `&sortBy=${encodeURIComponent(
                        DEFAULT_SORT_BY
                    )}` +
                    `&direction=${DEFAULT_DIRECTION}` +
                    `&state=PENDING`,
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

            const memberResponses: MemberResponses =
                await response.json();

            const pendingMembers =
                memberResponses.members ?? [];

            const sortedMembers = [
                ...pendingMembers,
            ].sort(
                (a, b) =>
                    new Date(a.createdAt).getTime() -
                    new Date(b.createdAt).getTime()
            );

            setMembers(sortedMembers);
        } catch {
            setError(
                "加入申請の取得に失敗しました。"
            );
        }

        setLoading(false);
    };

    useEffect(() => {
        loadPendingMembers();
    }, [projectDisplayId]);

    const handleApprove = async (
        memberDisplayId: string
    ) => {
        if (!projectDisplayId) {
            return;
        }

        setApprovingMemberId(memberDisplayId);
        setError(null);

        let nowAccessToken = accessToken;

        try {
            if (nowAccessToken === null) {
                nowAccessToken = await getAccessToken(
                    accessToken,
                    setAccessToken
                );

                if (nowAccessToken === null) {
                    setError("ログインしていません。");
                    setApprovingMemberId(null);
                    return;
                }
            }

            const requestBody: UpdateMemberStateRequest = {
                state: "JOINING",
            };

            const response = await fetchWithAuth({
                url:
                    `http://localhost:8080/api/projects/${projectDisplayId}` +
                    `/members/${memberDisplayId}/state`,
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(requestBody),
                nowAccessToken,
                setAccessToken,
            });

            if (!response.ok) {
                let errorCode = "";

                try {
                    const errorResponse: ErrorResponse =
                        await response.json();

                    errorCode = errorResponse.code;
                } catch {
                    // レスポンスボディがない場合
                }

                setError(
                    errorCode
                        ? getErrorMessage(errorCode)
                        : "加入申請の承認に失敗しました。"
                );

                setApprovingMemberId(null);
                return;
            }

            setMembers((currentMembers) =>
                currentMembers.filter(
                    (member) =>
                        member.displayId !== memberDisplayId
                )
            );
        } catch {
            setError(
                "加入申請の承認に失敗しました。"
            );
        } finally {
            setApprovingMemberId(null);
        }
    };

    const handleOverlayClick = (
        event: React.MouseEvent<HTMLDivElement>
    ) => {
        if (event.target === event.currentTarget) {
            onClose();
        }
    };

    return (
        <div
            className={styles.overlay}
            onClick={handleOverlayClick}
        >
            <div className={styles.card}>
                <div className={styles.header}>
                    <div>
                        <h2 className={styles.title}>
                            加入申請
                        </h2>

                        <p className={styles.description}>
                            プロジェクトへの加入を申請している
                            メンバーです。
                        </p>
                    </div>

                    <button
                        type="button"
                        className={styles.closeButton}
                        onClick={onClose}
                        aria-label="閉じる"
                    >
                        ×
                    </button>
                </div>

                {loading ? (
                    <div className={styles.message}>
                        読み込み中...
                    </div>
                ) : (
                    <>
                        {error && (
                            <div className={styles.error}>
                                {error}
                            </div>
                        )}

                        {members.length === 0 ? (
                            <div className={styles.empty}>
                                現在、加入申請はありません。
                            </div>
                        ) : (
                            <div className={styles.memberList}>
                                {members.map((member) => {
                                    const memberDisplayId =
                                        member.displayId;

                                    const isApproving =
                                        approvingMemberId ===
                                        memberDisplayId;

                                    return (
                                        <div
                                            key={
                                                memberDisplayId
                                            }
                                            className={
                                                styles.memberCard
                                            }
                                        >
                                            <div
                                                className={
                                                    styles.memberInfo
                                                }
                                            >
                                                <div
                                                    className={
                                                        styles.icon
                                                    }
                                                >
                                                    <img
                                                        src={toResourceUrl(
                                                            "public/icons/",
                                                            member.user
                                                                .iconUrl ||
                                                                ""
                                                        )}
                                                        alt={`${member.user.displayName}のアイコン`}
                                                        className={
                                                            styles.memberIcon
                                                        }
                                                    />
                                                </div>

                                                <div
                                                    className={
                                                        styles.userInfo
                                                    }
                                                >
                                                    <div
                                                        className={
                                                            styles.name
                                                        }
                                                    >
                                                        {
                                                            member
                                                                .user
                                                                .name
                                                        }
                                                    </div>

                                                    <div
                                                        className={
                                                            styles.displayName
                                                        }
                                                    >
                                                        @
                                                        {
                                                            member
                                                                .user
                                                                .displayName
                                                        }
                                                    </div>
                                                </div>
                                            </div>

                                            <div
                                                className={
                                                    styles.detail
                                                }
                                            >
                                                <span
                                                    className={
                                                        styles.label
                                                    }
                                                >
                                                    申請日
                                                </span>

                                                <span
                                                    className={
                                                        styles.date
                                                    }
                                                >
                                                    {new Date(
                                                        member.createdAt
                                                    ).toLocaleDateString(
                                                        "ja-JP"
                                                    )}
                                                </span>
                                            </div>

                                            <div
                                                className={
                                                    styles.detail
                                                }
                                            >
                                                <span
                                                    className={
                                                        styles.label
                                                    }
                                                >
                                                    ステータス
                                                </span>

                                                <span
                                                    className={
                                                        styles.pending
                                                    }
                                                >
                                                    加入申請中
                                                </span>
                                            </div>

                                            <div
                                                className={
                                                    styles.actions
                                                }
                                            >
                                                <button
                                                    type="button"
                                                    className={
                                                        styles.approveButton
                                                    }
                                                    onClick={() =>
                                                        handleApprove(
                                                            memberDisplayId
                                                        )
                                                    }
                                                    disabled={
                                                        isApproving
                                                    }
                                                >
                                                    {isApproving
                                                        ? "承認中..."
                                                        : "承認"}
                                                </button>
                                            </div>
                                        </div>
                                    );
                                })}
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
};

export default MemberApproval;
