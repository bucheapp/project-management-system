import { useEffect, useState } from "react";
import { useNavigate, useParams, useSearchParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./Members.module.css";
import SideBar from "../project/SideBar";
import { toResourceUrl } from "../../utils/resourceUrl";
import UserIcon from "../user/UserIcon";
import MemberApproval from "./MemberApproval";

type MemberState = string;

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
    user: UserResponse;
    projectPermissions: Set<string> | string[];
    state: MemberState;
    createdAt: string;
    updatedAt: string;
};

type MemberResponses = {
    members: MemberResponse[];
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
    archivedAt: string;
    updatedAt: string;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const DEFAULT_PAGE = 0;
const DEFAULT_SIZE = 20;
const DEFAULT_SORT_BY = "createdAt";
const DEFAULT_DIRECTION = "ASC";

const Members = () => {
    const navigate = useNavigate();

    const { projectDisplayId } = useParams<{
        projectDisplayId: string;
    }>();

    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();

    const [searchParams, setSearchParams] = useSearchParams();

    const [members, setMembers] = useState<MemberResponse[]>([]);
    const [ownerDisplayId, setOwnerDisplayId] =
        useState<string | null>(null);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [hasNext, setHasNext] = useState(true);

    const [showMemberApproval, setShowMemberApproval] =
        useState(false);

    const pageParam = searchParams.get("page");
    const sizeParam = searchParams.get("size");
    const sortByParam = searchParams.get("sortBy");
    const directionParam = searchParams.get("direction");

    const currentPage =
        pageParam !== null && !isNaN(Number(pageParam))
            ? Number(pageParam)
            : DEFAULT_PAGE;

    const pageSize =
        sizeParam !== null && !isNaN(Number(sizeParam))
            ? Number(sizeParam)
            : DEFAULT_SIZE;

    const sortBy =
        sortByParam !== null && sortByParam !== ""
            ? sortByParam
            : DEFAULT_SORT_BY;

    const direction =
        directionParam === "ASC" || directionParam === "DESC"
            ? directionParam
            : DEFAULT_DIRECTION;

    useEffect(() => {
        const hasAllParams =
            pageParam !== null &&
            sizeParam !== null &&
            sortByParam !== null &&
            directionParam !== null;

        if (!hasAllParams) {
            setSearchParams({
                page: String(currentPage),
                size: String(pageSize),
                sortBy,
                direction,
            });
        }
    }, [
        pageParam,
        sizeParam,
        sortByParam,
        directionParam,
        currentPage,
        pageSize,
        sortBy,
        direction,
        setSearchParams,
    ]);

    useEffect(() => {
        const loadProject = async () => {
            if (!projectDisplayId) {
                return;
            }

            let nowAccessToken = accessToken;

            try {
                if (nowAccessToken === null) {
                    nowAccessToken = await getAccessToken(
                        accessToken,
                        setAccessToken
                    );

                    if (nowAccessToken === null) {
                        setError("ログインしていません。");
                        return;
                    }
                }

                const response = await fetchWithAuth({
                    url: `http://localhost:8080/api/projects/${projectDisplayId}`,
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

                    return;
                }

                const projectResponse: ProjectResponse =
                    await response.json();

                setOwnerDisplayId(
                    projectResponse.owner?.user?.displayId ?? null
                );
            } catch {
                setError(
                    "プロジェクト情報の取得に失敗しました。"
                );
            }
        };

        loadProject();
    }, [
        projectDisplayId,
        accessToken,
        setAccessToken,
    ]);

    useEffect(() => {
        const loadMembers = async () => {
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
                        `?page=${currentPage}` +
                        `&size=${pageSize}` +
                        `&sortBy=${encodeURIComponent(sortBy)}` +
                        `&direction=${direction}` +
                        `&state=JOINING`,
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

                const newMembers =
                    memberResponses.members ?? [];

                const sortedMembers = [...newMembers].sort(
                    (a, b) =>
                        new Date(a.createdAt).getTime() -
                        new Date(b.createdAt).getTime()
                );

                setMembers(sortedMembers);

                setHasNext(
                    newMembers.length === pageSize
                );
            } catch {
                setError(
                    "メンバー情報の取得に失敗しました。"
                );
            }

            setLoading(false);
        };

        loadMembers();
    }, [
        projectDisplayId,
        currentPage,
        pageSize,
        sortBy,
        direction,
        user,
        accessToken,
        setUser,
        setAccessToken,
    ]);

    const handleProfileClick = (
        userDisplayId: string
    ) => {
        navigate(
            `/users/${userDisplayId}/profile`
        );
    };

    const handlePermissionClick = (
        memberDisplayId: string
    ) => {
        navigate(
            `/projects/${projectDisplayId}/members/${memberDisplayId}/permission`
        );
    };

    const handleKick = (
        memberDisplayId: string
    ) => {
        console.log(
            "kick member:",
            memberDisplayId
        );
    };

    const handleNext = () => {
        if (!hasNext) {
            return;
        }

        setSearchParams({
            page: String(currentPage + 1),
            size: String(pageSize),
            sortBy,
            direction,
        });
    };

    const handlePrevious = () => {
        if (currentPage <= 0) {
            return;
        }

        setSearchParams({
            page: String(currentPage - 1),
            size: String(pageSize),
            sortBy,
            direction,
        });
    };

    const isOwner = (
        member: MemberResponse
    ) => {
        return (
            ownerDisplayId !== null &&
            member.user.displayId === ownerDisplayId
        );
    };

    const currentUserMember = members.find(
        (member) =>
            user !== null &&
            member.user.displayId === user.displayId
    );

    const currentUserProjectPermissions =
        currentUserMember?.projectPermissions;

    const hasCurrentUserProjectPermission = (
        permission: string
    ) => {
        if (!currentUserProjectPermissions) {
            return false;
        }

        if (
            currentUserProjectPermissions instanceof Set
        ) {
            return currentUserProjectPermissions.has(
                permission
            );
        }

        return currentUserProjectPermissions.includes(
            permission
        );
    };

    const canChangePermission =
        hasCurrentUserProjectPermission(
            "GRANT_PERMISSION"
        ) ||
        hasCurrentUserProjectPermission(
            "REVOKE_PERMISSION"
        );

    const canKick =
        hasCurrentUserProjectPermission(
            "KICK_MEMBER"
        );

    const canMemberApproval =
        hasCurrentUserProjectPermission(
            "MEMBER_APPROVAL"
        );

    const isCurrentUser = (
        member: MemberResponse
    ) => {
        return (
            user !== null &&
            member.user.displayId === user.displayId
        );
    };

    if (loading) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="member"
                    projectDisplayId={projectDisplayId}
                />

                <main className={styles.content}>
                    <div className={styles.message}>
                        読み込み中...
                    </div>
                </main>
            </div>
        );
    }

    if (error && members.length === 0) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="member"
                    projectDisplayId={projectDisplayId}
                />

                <main className={styles.content}>
                    <div className={styles.error}>
                        {error}
                    </div>
                </main>
            </div>
        );
    }

    return (
        <div className={styles.page}>
            <UserIcon
                iconUrl={toResourceUrl(
                    "public/icons/",
                    user?.iconUrl || ""
                )}
            />

            <SideBar
                selected="member"
                projectDisplayId={projectDisplayId}
            />

            <main className={styles.content}>
                <div className={styles.header}>
                    <h1 className={styles.title}>
                        メンバー
                    </h1>

                    {canMemberApproval && (
                        <button
                            type="button"
                            className={
                                styles.approvalButton
                            }
                            onClick={() =>
                                setShowMemberApproval(
                                    true
                                )
                            }
                        >
                            加入申請
                        </button>
                    )}
                </div>

                {error && (
                    <div className={styles.errorMessage}>
                        {error}
                    </div>
                )}

                {members.length === 0 ? (
                    <div className={styles.empty}>
                        メンバーがいません。
                    </div>
                ) : (
                    <>
                        <div className={styles.memberList}>
                            <div
                                className={`${styles.memberRow} ${styles.memberHeader}`}
                            >
                                <div
                                    className={
                                        styles.memberInfo
                                    }
                                >
                                    <span>
                                        メンバー
                                    </span>
                                </div>

                                <div
                                    className={
                                        styles.joinedAt
                                    }
                                >
                                    加入日
                                </div>

                                <div
                                    className={
                                        styles.actionsHeader
                                    }
                                >
                                    操作
                                </div>
                            </div>

                            {members.map((member) => (
                                <div
                                    key={
                                        member.user
                                            .displayId
                                    }
                                    className={
                                        styles.memberRow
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

                                        {isOwner(
                                            member
                                        ) && (
                                            <span
                                                className={
                                                    styles.owner
                                                }
                                            >
                                                オーナー
                                            </span>
                                        )}
                                    </div>

                                    <div
                                        className={
                                            styles.joinedAt
                                        }
                                    >
                                        {new Date(
                                            member.createdAt
                                        ).toLocaleDateString(
                                            "ja-JP"
                                        )}
                                    </div>

                                    <div
                                        className={
                                            styles.actions
                                        }
                                    >
                                        <button
                                            type="button"
                                            className={
                                                styles.profileButton
                                            }
                                            onClick={() =>
                                                handleProfileClick(
                                                    member
                                                        .user
                                                        .displayId
                                                )
                                            }
                                        >
                                            プロフィール
                                        </button>

                                        {canChangePermission &&
                                            !isCurrentUser(
                                                member
                                            ) && (
                                                <button
                                                    type="button"
                                                    className={
                                                        styles.permissionButton
                                                    }
                                                    onClick={() =>
                                                        handlePermissionClick(
                                                            member
                                                                .user
                                                                .displayId
                                                        )
                                                    }
                                                >
                                                    権限変更
                                                </button>
                                            )}

                                        {canKick &&
                                            !isCurrentUser(
                                                member
                                            ) && (
                                                <button
                                                    type="button"
                                                    className={
                                                        styles.kickButton
                                                    }
                                                    onClick={() =>
                                                        handleKick(
                                                            member
                                                                .user
                                                                .displayId
                                                        )
                                                    }
                                                >
                                                    キック
                                                </button>
                                            )}
                                    </div>
                                </div>
                            ))}
                        </div>

                        <div className={styles.pagination}>
                            <button
                                type="button"
                                className={
                                    styles.pageButton
                                }
                                onClick={
                                    handlePrevious
                                }
                                disabled={
                                    currentPage <= 0
                                }
                            >
                                Previous
                            </button>

                            <span
                                className={
                                    styles.pageNumber
                                }
                            >
                                {currentPage + 1}
                            </span>

                            <button
                                type="button"
                                className={
                                    styles.pageButton
                                }
                                onClick={handleNext}
                                disabled={!hasNext}
                            >
                                Next
                            </button>
                        </div>
                    </>
                )}
            </main>

            {showMemberApproval &&
                projectDisplayId && (
                    <MemberApproval
                        projectDisplayId={
                            projectDisplayId
                        }
                        onClose={() =>
                            setShowMemberApproval(
                                false
                            )
                        }
                    />
                )}
        </div>
    );
};

export default Members;
