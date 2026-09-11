import {
    useCallback,
    useEffect,
    useRef,
    useState,
} from "react";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./Announcement.module.css";

type Permission = {
    name: string;
};

type AnnouncementUser = {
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

type AnnouncementMember = {
    displayId: string;
    user: AnnouncementUser;
    projectPermissions: string[];
    state: string;
    createdAt: string;
    updatedAt: string;
};

type AnnouncementProject = {
    displayId: string;
    title: string;
    description: string;
    creator: AnnouncementMember;
    owner: AnnouncementMember;
    startDate: string;
    endDate: string;
    createdAt: string;
    archivedAt: string | null;
    updatedAt: string;
};

type AnnouncementResponse = {
    displayId: string;
    title: string;
    content: string;
    project: AnnouncementProject;
    creator: AnnouncementMember;
    createdAt: string;
    updatedAt: string;
};

type AnnouncementResponses = {
    announcements: AnnouncementResponse[];
};

type ProjectPermissionResponses = {
    projectPermissions: string[];
};

type ErrorResponse = {
    status: number;
    code: string;
};

type AnnouncementProps = {
    open: boolean;
    onClose: () => void;
    projectDisplayId: string;
    canCreate: boolean;
};

const PAGE_SIZE = 10;

const Announcement = ({
    open,
    onClose,
    projectDisplayId,
}: AnnouncementProps) => {
    const { user } = useUser();

    const { accessToken, setAccessToken } =
        useAccessToken();

    const [announcements, setAnnouncements] =
        useState<AnnouncementResponse[]>([]);

    const [loading, setLoading] =
        useState(false);

    const [loadingMore, setLoadingMore] =
        useState(false);

    const [error, setError] =
        useState<string | null>(null);

    const [projectPermissions, setProjectPermissions] =
        useState<string[]>([]);

    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");

    const [creating, setCreating] =
        useState(false);

    const [editingAnnouncementId, setEditingAnnouncementId] =
        useState<string | null>(null);

    const [editingTitle, setEditingTitle] =
        useState("");

    const [editingContent, setEditingContent] =
        useState("");

    const [deletingAnnouncementId, setDeletingAnnouncementId] =
        useState<string | null>(null);

    const scrollRef =
        useRef<HTMLDivElement | null>(null);

    const loadingMoreRef =
        useRef(false);

    const hasMoreRef =
        useRef(true);

    const nextPageRef =
        useRef(0);

    const loadedPagesRef =
        useRef<Set<number>>(new Set());

    const loadedAnnouncementIdsRef =
        useRef<Set<string>>(new Set());

    const announcementsRef =
        useRef<AnnouncementResponse[]>([]);

    const sortAnnouncements = (
        items: AnnouncementResponse[]
    ) => {
        return [...items].sort(
            (a, b) =>
                new Date(a.createdAt).getTime() -
                new Date(b.createdAt).getTime()
        );
    };

    const setHasMoreValue = (
        value: boolean
    ) => {
        hasMoreRef.current = value;
    };

    const mergeAnnouncements = (
        newAnnouncements: AnnouncementResponse[]
    ) => {
        const merged =
            new Map<
                string,
                AnnouncementResponse
            >();

        announcementsRef.current.forEach(
            (announcement) => {
                merged.set(
                    announcement.displayId,
                    announcement
                );
            }
        );

        newAnnouncements.forEach(
            (announcement) => {
                merged.set(
                    announcement.displayId,
                    announcement
                );
            }
        );

        const result =
            sortAnnouncements(
                Array.from(
                    merged.values()
                )
            );

        announcementsRef.current =
            result;

        setAnnouncements(result);

        return result;
    };

    const getAnnouncements = useCallback(
        async (
            targetPage: number,
            append: boolean
        ) => {
            if (!projectDisplayId) {
                return false;
            }

            if (
                append &&
                !hasMoreRef.current
            ) {
                return false;
            }

            if (
                loadedPagesRef.current.has(
                    targetPage
                )
            ) {
                return false;
            }

            if (append) {
                setLoadingMore(true);
            } else {
                setLoading(true);
            }

            setError(null);

            const nowAccessToken =
                await getAccessToken(
                    accessToken,
                    setAccessToken
                );

            if (nowAccessToken === null) {
                setError(
                    "ログインしていません。"
                );

                setLoading(false);
                setLoadingMore(false);

                return false;
            }

            try {
                const response =
                    await fetchWithAuth({
                        url:
                            `http://localhost:8080/api/projects/` +
                            `${projectDisplayId}/announcements` +
                            `?page=${targetPage}` +
                            `&size=${PAGE_SIZE}` +
                            `&sortBy=createdAt` +
                            `&direction=DESC`,
                        method: "GET",
                        headers: {
                            "Content-Type":
                                "application/json",
                        },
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

                    return false;
                }

                const responseData:
                    AnnouncementResponses =
                    await response.json();

                const newAnnouncements =
                    responseData.announcements ??
                    [];

                loadedPagesRef.current.add(
                    targetPage
                );

                if (!append) {
                    const uniqueAnnouncements =
                        Array.from(
                            new Map(
                                newAnnouncements.map(
                                    (
                                        announcement
                                    ) => [
                                        announcement.displayId,
                                        announcement,
                                    ]
                                )
                            ).values()
                        );

                    const sorted =
                        sortAnnouncements(
                            uniqueAnnouncements
                        );

                    announcementsRef.current =
                        sorted;

                    setAnnouncements(
                        sorted
                    );

                    loadedAnnouncementIdsRef.current =
                        new Set(
                            sorted.map(
                                (
                                    announcement
                                ) =>
                                    announcement.displayId
                            )
                        );
                } else {
                    const uniqueNewAnnouncements =
                        newAnnouncements.filter(
                            (
                                announcement
                            ) =>
                                !loadedAnnouncementIdsRef.current.has(
                                    announcement.displayId
                                )
                        );

                    uniqueNewAnnouncements.forEach(
                        (
                            announcement
                        ) => {
                            loadedAnnouncementIdsRef.current.add(
                                announcement.displayId
                            );
                        }
                    );

                    mergeAnnouncements(
                        uniqueNewAnnouncements
                    );
                }

                nextPageRef.current =
                    targetPage + 1;

                const more =
                    newAnnouncements.length >=
                    PAGE_SIZE;

                setHasMoreValue(more);

                return true;
            } catch {
                setError(
                    append
                        ? "古いお知らせの取得に失敗しました。"
                        : "お知らせの取得に失敗しました。"
                );

                return false;
            } finally {
                setLoading(false);
                setLoadingMore(false);
            }
        },
        [
            projectDisplayId,
            accessToken,
            setAccessToken,
        ]
    );

    const getMyProjectPermissions =
        useCallback(async () => {
            if (!projectDisplayId) {
                return false;
            }

            const nowAccessToken =
                await getAccessToken(
                    accessToken,
                    setAccessToken
                );

            if (nowAccessToken === null) {
                setError(
                    "ログインしていません。"
                );

                return false;
            }

            try {
                const response =
                    await fetchWithAuth({
                        url:
                            `http://localhost:8080/api/projects/` +
                            `${projectDisplayId}/members/me/permissions`,
                        method: "GET",
                        headers: {
                            "Content-Type":
                                "application/json",
                        },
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

                    return false;
                }

                const responseData:
                    ProjectPermissionResponses =
                    await response.json();

                setProjectPermissions(
                    responseData.projectPermissions ??
                        []
                );

                return true;
            } catch {
                setError(
                    "プロジェクト権限の取得に失敗しました。"
                );

                return false;
            }
        }, [
            projectDisplayId,
            accessToken,
            setAccessToken,
        ]);

    useEffect(() => {
        if (
            !open ||
            !projectDisplayId
        ) {
            return;
        }

        announcementsRef.current = [];

        loadedPagesRef.current.clear();

        loadedAnnouncementIdsRef.current.clear();

        nextPageRef.current = 0;

        hasMoreRef.current = true;

        loadingMoreRef.current = false;

        setAnnouncements([]);

        setProjectPermissions([]);

        setError(null);

        setEditingAnnouncementId(null);

        setEditingTitle("");

        setEditingContent("");

        void Promise.all([
            getMyProjectPermissions(),
            getAnnouncements(0, false),
        ]);
    }, [
        open,
        projectDisplayId,
        getAnnouncements,
        getMyProjectPermissions,
    ]);

    useEffect(() => {
        if (!open) {
            return;
        }

        requestAnimationFrame(() => {
            const element =
                scrollRef.current;

            if (element) {
                element.scrollTop =
                    element.scrollHeight;
            }
        });
    }, [open]);

    const loadMoreAnnouncements =
        async () => {
            const element =
                scrollRef.current;

            if (!element) {
                return;
            }

            if (
                loadingMoreRef.current ||
                loadingMore ||
                !hasMoreRef.current
            ) {
                return;
            }

            loadingMoreRef.current = true;

            const targetPage =
                nextPageRef.current;

            if (
                loadedPagesRef.current.has(
                    targetPage
                )
            ) {
                nextPageRef.current =
                    targetPage + 1;

                loadingMoreRef.current =
                    false;

                return;
            }

            const firstVisibleAnnouncement =
                announcementsRef.current.find(
                    (announcement) => {
                        const announcementElement =
                            element.querySelector<HTMLElement>(
                                `[data-announcement-id="${announcement.displayId}"]`
                            );

                        if (!announcementElement) {
                            return false;
                        }

                        const elementRect =
                            element.getBoundingClientRect();

                        const announcementRect =
                            announcementElement.getBoundingClientRect();

                        return (
                            announcementRect.bottom >
                            elementRect.top
                        );
                    }
                );

            const anchorId =
                firstVisibleAnnouncement
                    ?.displayId ?? null;

            const anchorElement =
                anchorId
                    ? element.querySelector<HTMLElement>(
                        `[data-announcement-id="${anchorId}"]`
                    )
                    : null;

            const beforeTop =
                anchorElement
                    ? anchorElement.getBoundingClientRect()
                        .top
                    : null;

            const result =
                await getAnnouncements(
                    targetPage,
                    true
                );

            if (!result) {
                loadingMoreRef.current =
                    false;

                return;
            }

            requestAnimationFrame(() => {
                const currentElement =
                    scrollRef.current;

                if (!currentElement) {
                    loadingMoreRef.current =
                        false;

                    return;
                }

                if (
                    anchorId !== null &&
                    beforeTop !== null
                ) {
                    const newAnchorElement =
                        currentElement.querySelector<HTMLElement>(
                            `[data-announcement-id="${anchorId}"]`
                        );

                    if (newAnchorElement) {
                        const afterTop =
                            newAnchorElement
                                .getBoundingClientRect()
                                .top;

                        const difference =
                            afterTop -
                            beforeTop;

                        currentElement.scrollTop +=
                            difference;
                    }
                }

                loadingMoreRef.current =
                    false;
            });
        };

    const handleScroll = () => {
        const element =
            scrollRef.current;

        if (!element) {
            return;
        }

        if (
            element.scrollTop <= 40 &&
            !loadingMoreRef.current &&
            !loadingMore &&
            hasMoreRef.current
        ) {
            void loadMoreAnnouncements();
        }
    };

    const canCreateAnnouncement =
        projectPermissions.includes(
            "CREATE_ANNOUNCEMENT"
        );

    const canDeleteAnnouncement =
        projectPermissions.includes(
            "DELETE_ANNOUNCEMENT"
        );

    const isMyAnnouncement = (
        announcement: AnnouncementResponse
    ) => {
        if (!user) {
            return false;
        }

        return (
            announcement.creator?.user
                ?.displayId ===
            user.displayId
        );
    };

    const handleCreate =
        async () => {
            if (!projectDisplayId) {
                return;
            }

            if (!canCreateAnnouncement) {
                setError(
                    "お知らせを作成する権限がありません。"
                );

                return;
            }

            if (
                !title.trim() ||
                !content.trim()
            ) {
                return;
            }

            const nowAccessToken =
                await getAccessToken(
                    accessToken,
                    setAccessToken
                );

            if (nowAccessToken === null) {
                setError(
                    "ログインしていません。"
                );

                return;
            }

            setCreating(true);
            setError(null);

            try {
                const response =
                    await fetchWithAuth({
                        url:
                            `http://localhost:8080/api/projects/` +
                            `${projectDisplayId}/announcements`,
                        method: "POST",
                        headers: {
                            "Content-Type":
                                "application/json",
                        },
                        body: JSON.stringify({
                            title:
                                title.trim(),
                            content:
                                content.trim(),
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

                const newAnnouncement:
                    AnnouncementResponse =
                    await response.json();

                mergeAnnouncements([
                    newAnnouncement,
                ]);

                loadedAnnouncementIdsRef.current.add(
                    newAnnouncement.displayId
                );

                setTitle("");
                setContent("");

                requestAnimationFrame(() => {
                    const element =
                        scrollRef.current;

                    if (element) {
                        element.scrollTop =
                            element.scrollHeight;
                    }
                });
            } catch {
                setError(
                    "お知らせの作成に失敗しました。"
                );
            } finally {
                setCreating(false);
            }
        };

    const handleUpdate =
        async (
            announcementDisplayId: string
        ) => {
            if (!projectDisplayId) {
                return;
            }

            const announcement =
                announcementsRef.current.find(
                    (item) =>
                        item.displayId ===
                        announcementDisplayId
                );

            if (!announcement) {
                return;
            }

            if (
                !isMyAnnouncement(
                    announcement
                )
            ) {
                setError(
                    "自分のお知らせのみ編集できます。"
                );

                return;
            }

            if (
                !editingTitle.trim() ||
                !editingContent.trim()
            ) {
                return;
            }

            const nowAccessToken =
                await getAccessToken(
                    accessToken,
                    setAccessToken
                );

            if (nowAccessToken === null) {
                setError(
                    "ログインしていません。"
                );

                return;
            }

            try {
                const response =
                    await fetchWithAuth({
                        url:
                            `http://localhost:8080/api/projects/` +
                            `${projectDisplayId}/announcements/` +
                            `${announcementDisplayId}`,
                        method: "PUT",
                        headers: {
                            "Content-Type":
                                "application/json",
                        },
                        body: JSON.stringify({
                            title:
                                editingTitle.trim(),
                            content:
                                editingContent.trim(),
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

                const updatedAnnouncement = {
                    ...announcement,
                    title:
                        editingTitle.trim(),
                    content:
                        editingContent.trim(),
                    updatedAt:
                        new Date().toISOString(),
                };

                const updated =
                    announcementsRef.current.map(
                        (item) =>
                            item.displayId ===
                            announcementDisplayId
                                ? updatedAnnouncement
                                : item
                    );

                announcementsRef.current =
                    updated;

                setAnnouncements(updated);

                setEditingAnnouncementId(
                    null
                );

                setEditingTitle("");

                setEditingContent("");
            } catch {
                setError(
                    "お知らせの更新に失敗しました。"
                );
            }
        };

    const handleDelete =
        async (
            announcementDisplayId: string
        ) => {
            if (!projectDisplayId) {
                return;
            }

            if (
                deletingAnnouncementId !==
                null
            ) {
                return;
            }

            const announcement =
                announcementsRef.current.find(
                    (item) =>
                        item.displayId ===
                        announcementDisplayId
                );

            if (!announcement) {
                return;
            }

            const mine =
                isMyAnnouncement(
                    announcement
                );

            if (
                !mine &&
                !canDeleteAnnouncement
            ) {
                setError(
                    "お知らせを削除する権限がありません。"
                );

                return;
            }

            setDeletingAnnouncementId(
                announcementDisplayId
            );

            setError(null);

            const nowAccessToken =
                await getAccessToken(
                    accessToken,
                    setAccessToken
                );

            if (nowAccessToken === null) {
                setError(
                    "ログインしていません。"
                );

                setDeletingAnnouncementId(
                    null
                );

                return;
            }

            try {
                const response =
                    await fetchWithAuth({
                        url:
                            `http://localhost:8080/api/projects/` +
                            `${projectDisplayId}/announcements/` +
                            `${announcementDisplayId}`,
                        method: "DELETE",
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

                const updated =
                    announcementsRef.current.filter(
                        (item) =>
                            item.displayId !==
                            announcementDisplayId
                    );

                announcementsRef.current =
                    updated;

                setAnnouncements(updated);

                loadedAnnouncementIdsRef.current.delete(
                    announcementDisplayId
                );
            } catch {
                setError(
                    "お知らせの削除に失敗しました。"
                );
            } finally {
                setDeletingAnnouncementId(
                    null
                );
            }
        };

    const formatDate = (
        dateString: string
    ) => {
        return new Date(
            dateString
        ).toLocaleString(
            "ja-JP",
            {
                year: "numeric",
                month: "2-digit",
                day: "2-digit",
                hour: "2-digit",
                minute: "2-digit",
            }
        );
    };

    const handleOverlayClick = (
        event: React.MouseEvent<HTMLDivElement>
    ) => {
        if (
            event.target ===
            event.currentTarget
        ) {
            onClose();
        }
    };

    if (!open) {
        return null;
    }

    return (
        <div
            className={styles.overlay}
            onClick={handleOverlayClick}
        >
            <div className={styles.card}>
                <div className={styles.header}>
                    <div>
                        <h2 className={styles.title}>
                            お知らせ
                        </h2>

                        <p className={styles.description}>
                            プロジェクトのお知らせを確認できます。
                        </p>
                    </div>

                    <button
                        type="button"
                        className={
                            styles.closeButton
                        }
                        onClick={onClose}
                        aria-label="お知らせを閉じる"
                    >
                        ×
                    </button>
                </div>

                <div
                    ref={scrollRef}
                    className={
                        styles.announcementList
                    }
                    onScroll={handleScroll}
                >
                    {loadingMore && (
                        <div
                            className={
                                styles.loadingMore
                            }
                        >
                            古いお知らせを読み込み中...
                        </div>
                    )}

                    {loading && (
                        <div
                            className={
                                styles.message
                            }
                        >
                            読み込み中...
                        </div>
                    )}

                    {error && (
                        <div
                            className={
                                styles.error
                            }
                        >
                            {error}
                        </div>
                    )}

                    {!loading &&
                        announcements.length ===
                            0 && (
                            <div
                                className={
                                    styles.empty
                                }
                            >
                                お知らせはありません。
                            </div>
                        )}

                    {announcements.map(
                        (announcement) => {
                            const mine =
                                isMyAnnouncement(
                                    announcement
                                );

                            const creator =
                                announcement
                                    .creator?.user;

                            const isDeleting =
                                deletingAnnouncementId ===
                                announcement.displayId;

                            return (
                                <article
                                    key={
                                        announcement.displayId
                                    }
                                    data-announcement-id={
                                        announcement.displayId
                                    }
                                    className={
                                        styles.announcement
                                    }
                                >
                                    {editingAnnouncementId ===
                                    announcement.displayId ? (
                                        <div
                                            className={
                                                styles.editForm
                                            }
                                        >
                                            <input
                                                type="text"
                                                className={
                                                    styles.editTitle
                                                }
                                                value={
                                                    editingTitle
                                                }
                                                onChange={(
                                                    event
                                                ) =>
                                                    setEditingTitle(
                                                        event
                                                            .target
                                                            .value
                                                    )
                                                }
                                            />

                                            <textarea
                                                className={
                                                    styles.textarea
                                                }
                                                value={
                                                    editingContent
                                                }
                                                onChange={(
                                                    event
                                                ) =>
                                                    setEditingContent(
                                                        event
                                                            .target
                                                            .value
                                                    )
                                                }
                                            />

                                            <div
                                                className={
                                                    styles.editActions
                                                }
                                            >
                                                <button
                                                    type="button"
                                                    className={
                                                        styles.cancelButton
                                                    }
                                                    onClick={() => {
                                                        setEditingAnnouncementId(
                                                            null
                                                        );
                                                        setEditingTitle(
                                                            ""
                                                        );
                                                        setEditingContent(
                                                            ""
                                                        );
                                                    }}
                                                >
                                                    キャンセル
                                                </button>

                                                <button
                                                    type="button"
                                                    className={
                                                        styles.saveButton
                                                    }
                                                    onClick={() =>
                                                        handleUpdate(
                                                            announcement.displayId
                                                        )
                                                    }
                                                    disabled={
                                                        !editingTitle.trim() ||
                                                        !editingContent.trim()
                                                    }
                                                >
                                                    保存
                                                </button>
                                            </div>
                                        </div>
                                    ) : (
                                        <>
                                            <div
                                                className={
                                                    styles.announcementHeader
                                                }
                                            >
                                                <div
                                                    className={
                                                        styles.announcementHeading
                                                    }
                                                >
                                                    <h3
                                                        className={
                                                            styles.announcementTitle
                                                        }
                                                    >
                                                        {
                                                            announcement.title
                                                        }
                                                    </h3>

                                                    <div
                                                        className={
                                                            styles.meta
                                                        }
                                                    >
                                                        <span>
                                                            {creator?.name ??
                                                                "名前未設定"}
                                                        </span>

                                                        <span>
                                                            @
                                                            {creator?.displayName ??
                                                                "displayName未設定"}
                                                        </span>

                                                        <span>
                                                            {formatDate(
                                                                announcement.createdAt
                                                            )}
                                                        </span>
                                                    </div>
                                                </div>
                                            </div>

                                            <p
                                                className={
                                                    styles.announcementContent
                                                }
                                            >
                                                {
                                                    announcement.content
                                                }
                                            </p>

                                            {(mine ||
                                                canDeleteAnnouncement) && (
                                                <div
                                                    className={
                                                        styles.actions
                                                    }
                                                >
                                                    {mine && (
                                                        <button
                                                            type="button"
                                                            className={
                                                                styles.editButton
                                                            }
                                                            onClick={() => {
                                                                setEditingAnnouncementId(
                                                                    announcement.displayId
                                                                );
                                                                setEditingTitle(
                                                                    announcement.title
                                                                );
                                                                setEditingContent(
                                                                    announcement.content
                                                                );
                                                                setError(
                                                                    null
                                                                );
                                                            }}
                                                        >
                                                            編集
                                                        </button>
                                                    )}

                                                    {(mine ||
                                                        canDeleteAnnouncement) && (
                                                        <button
                                                            type="button"
                                                            className={
                                                                styles.deleteButton
                                                            }
                                                            onClick={() =>
                                                                handleDelete(
                                                                    announcement.displayId
                                                                )
                                                            }
                                                            disabled={
                                                                isDeleting
                                                            }
                                                        >
                                                            {isDeleting
                                                                ? "削除中..."
                                                                : "削除"}
                                                        </button>
                                                    )}
                                                </div>
                                            )}
                                        </>
                                    )}
                                </article>
                            );
                        }
                    )}
                </div>

                {canCreateAnnouncement && (
                    <div
                        className={
                            styles.form
                        }
                    >
                        <div
                            className={
                                styles.formHeader
                            }
                        >
                            <span
                                className={
                                    styles.formTitle
                                }
                            >
                                お知らせを投稿
                            </span>
                        </div>

                        <input
                            type="text"
                            className={
                                styles.input
                            }
                            value={title}
                            onChange={(event) =>
                                setTitle(
                                    event.target
                                        .value
                                )
                            }
                            placeholder="タイトル"
                        />

                        <textarea
                            className={
                                styles.textarea
                            }
                            value={content}
                            onChange={(event) =>
                                setContent(
                                    event.target
                                        .value
                                )
                            }
                            placeholder="お知らせの内容を入力..."
                        />

                        <button
                            type="button"
                            className={
                                styles.createButton
                            }
                            onClick={
                                handleCreate
                            }
                            disabled={
                                creating ||
                                !title.trim() ||
                                !content.trim()
                            }
                        >
                            {creating
                                ? "投稿中..."
                                : "投稿"}
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
};

export default Announcement;
