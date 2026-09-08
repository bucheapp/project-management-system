import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";
import {
    useProject,
    type Project,
} from "../../contexts/ProjectContext";
import {
    useEvent,
    type Event,
} from "../../contexts/EventContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./EventDelete.module.css";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";

type UserResponse = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createAt: string;
};

type ApiMemberResponse = {
    user: UserResponse;
    projectPermissions: string[];
};

type ApiProjectResponse = {
    displayId: string;
    title: string;
    description: string;
    creator: ApiMemberResponse;
    owner: ApiMemberResponse;
    startDate: string | null;
    endDate: string | null;
    createdAt: string;
    archivedAt: string | null;
    updatedAt: string | null;
    deletedAt: string | null;
};

type ApiEventResponse = {
    displayId: string;
    title: string;
    content: string;

    creator: ApiMemberResponse;

    progress: string;
    type: string;
    priority: string;

    project: ApiProjectResponse;

    startDate: string | null;
    endDate: string | null;
    createdAt: string;
    updatedAt: string | null;
    deletedAt: string | null;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const EventDelete = () => {
    const navigate = useNavigate();

    const {
        projectDisplayId,
        eventDisplayId,
    } = useParams<{
        projectDisplayId: string;
        eventDisplayId: string;
    }>();

    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } =
        useAccessToken();

    const { project, setProject } = useProject();
    const { event, setEvent } = useEvent();

    const [projectData, setProjectData] =
        useState<Project | null>(null);

    const [eventData, setEventData] =
        useState<Event | null>(null);

    const [loading, setLoading] =
        useState(true);

    const [deleting, setDeleting] =
        useState(false);

    const [error, setError] =
        useState<string | null>(null);

    useEffect(() => {
        const loadData = async () => {
            if (!projectDisplayId) {
                setError(
                    "プロジェクトが指定されていません。"
                );
                setLoading(false);
                return;
            }

            if (!eventDisplayId) {
                setError(
                    "イベントが指定されていません。"
                );
                setLoading(false);
                return;
            }

            setError(null);
            setLoading(true);

            try {
                let nowAccessToken = accessToken;

                if (user === null) {
                    nowAccessToken =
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

                    const userResponse =
                        await fetchWithAuth({
                            url: "http://localhost:8080/api/users/me",
                            method: "GET",
                            headers: {
                                "Content-Type":
                                    "application/json",
                            },
                            nowAccessToken,
                            setAccessToken,
                        });

                    if (!userResponse.ok) {
                        const errorResponse: ErrorResponse =
                            await userResponse.json();

                        setError(
                            getErrorMessage(
                                errorResponse.code
                            )
                        );
                        return;
                    }

                    const userData: UserResponse =
                        await userResponse.json();

                    setUser(userData);
                }

                if (nowAccessToken === null) {
                    nowAccessToken =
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
                }

                if (
                    project !== null &&
                    project.displayId ===
                    projectDisplayId
                ) {
                    setProjectData(project);
                } else {
                    const projectResponse =
                        await fetchWithAuth({
                            url: `http://localhost:8080/api/projects/${projectDisplayId}`,
                            method: "GET",
                            headers: {
                                "Content-Type":
                                    "application/json",
                            },
                            nowAccessToken,
                            setAccessToken,
                        });

                    if (!projectResponse.ok) {
                        const errorResponse: ErrorResponse =
                            await projectResponse.json();

                        setError(
                            getErrorMessage(
                                errorResponse.code
                            )
                        );
                        return;
                    }

                    const projectResponseData: ApiProjectResponse =
                        await projectResponse.json();

                    const targetProject: Project = {
                        ...projectResponseData,

                        startDate:
                            projectResponseData.startDate ??
                            "",

                        endDate:
                            projectResponseData.endDate ??
                            "",

                        createdAt:
                            projectResponseData.createdAt,

                        updatedAt:
                            projectResponseData.updatedAt ??
                            "",

                        archivedAt:
                            projectResponseData.archivedAt ??
                            "",

                        deletedAt:
                            projectResponseData.deletedAt ??
                            "",

                        creator: {
                            ...projectResponseData.creator,

                            projectPermissions:
                                new Set(
                                    projectResponseData
                                        .creator
                                        .projectPermissions
                                ),
                        },

                        owner: {
                            ...projectResponseData.owner,

                            projectPermissions:
                                new Set(
                                    projectResponseData
                                        .owner
                                        .projectPermissions
                                ),
                        },
                    };

                    setProject(
                        targetProject
                    );

                    setProjectData(
                        targetProject
                    );
                }

                if (
                    event !== null &&
                    event.displayId ===
                    eventDisplayId
                ) {
                    setEventData(event);
                    return;
                }

                const eventResponse =
                    await fetchWithAuth({
                        url: `http://localhost:8080/api/projects/${projectDisplayId}/events/${eventDisplayId}`,
                        method: "GET",
                        headers: {
                            "Content-Type":
                                "application/json",
                        },
                        nowAccessToken,
                        setAccessToken,
                    });

                if (!eventResponse.ok) {
                    const errorResponse: ErrorResponse =
                        await eventResponse.json();

                    setError(
                        getErrorMessage(
                            errorResponse.code
                        )
                    );
                    return;
                }

                const eventResponseData: ApiEventResponse =
                    await eventResponse.json();

                const eventProject: Project = {
                    ...eventResponseData.project,

                    startDate:
                        eventResponseData.project
                            .startDate ?? "",

                    endDate:
                        eventResponseData.project
                            .endDate ?? "",

                    createdAt:
                        eventResponseData.project
                            .createdAt,

                    updatedAt:
                        eventResponseData.project
                            .updatedAt ?? "",

                    archivedAt:
                        eventResponseData.project
                            .archivedAt ?? "",

                    deletedAt:
                        eventResponseData.project
                            .deletedAt ?? "",

                    creator: {
                        ...eventResponseData.project
                            .creator,

                        projectPermissions:
                            new Set(
                                eventResponseData
                                    .project
                                    .creator
                                    .projectPermissions
                            ),
                    },

                    owner: {
                        ...eventResponseData.project
                            .owner,

                        projectPermissions:
                            new Set(
                                eventResponseData
                                    .project
                                    .owner
                                    .projectPermissions
                            ),
                    },
                };

                const targetEvent: Event = {
                    displayId:
                        eventResponseData.displayId,

                    title:
                        eventResponseData.title,

                    content:
                        eventResponseData.content,

                    creator: {
                        user:
                            eventResponseData
                                .creator.user,

                        projectPermissions:
                            new Set(
                                eventResponseData
                                    .creator
                                    .projectPermissions
                            ),
                    },

                    progress:
                        eventResponseData.progress,

                    type:
                        eventResponseData.type,

                    priority:
                        eventResponseData.priority,

                    project:
                        eventProject,

                    startDate:
                        eventResponseData.startDate ??
                        "",

                    endDate:
                        eventResponseData.endDate ??
                        "",

                    createdAt:
                        eventResponseData.createdAt,

                    updatedAt:
                        eventResponseData.updatedAt ??
                        "",

                    deletedAt:
                        eventResponseData.deletedAt ??
                        "",
                };

                setEvent(targetEvent);
                setEventData(targetEvent);
            } catch (error) {
                console.error(
                    "EventDelete loadData error:",
                    error
                );

                setError(
                    "プロジェクトまたはイベントの取得に失敗しました。"
                );
            } finally {
                setLoading(false);
            }
        };

        loadData();
    }, [
        projectDisplayId,
        eventDisplayId,
        user,
        accessToken,
        project,
        event,
        setAccessToken,
        setProject,
        setEvent,
        setUser,
    ]);

    const handleDelete = async () => {
        if (!projectDisplayId) {
            setError(
                "プロジェクトが指定されていません。"
            );
            return;
        }

        if (!eventDisplayId) {
            setError(
                "イベントが指定されていません。"
            );
            return;
        }

        setError(null);
        setDeleting(true);

        try {
            let nowAccessToken = accessToken;

            if (user === null) {
                nowAccessToken =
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

                const userResponse =
                    await fetchWithAuth({
                        url: "http://localhost:8080/api/users/me",
                        method: "GET",
                        headers: {
                            "Content-Type":
                                "application/json",
                        },
                        nowAccessToken,
                        setAccessToken,
                    });

                if (!userResponse.ok) {
                    const errorResponse: ErrorResponse =
                        await userResponse.json();

                    setError(
                        getErrorMessage(
                            errorResponse.code
                        )
                    );
                    return;
                }

                const userData: UserResponse =
                    await userResponse.json();

                setUser(userData);
            }

            if (nowAccessToken === null) {
                nowAccessToken =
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
            }

            const response =
                await fetchWithAuth({
                    url: `http://localhost:8080/api/projects/${projectDisplayId}/events/${eventDisplayId}`,
                    method: "DELETE",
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
                return;
            }

            setEvent(null);

            navigate(
                `/projects/${projectDisplayId}`
            );
        } catch (error) {
            console.error(
                "EventDelete error:",
                error
            );

            setError(
                "イベントの削除に失敗しました。"
            );
        } finally {
            setDeleting(false);
        }
    };

    const handleCancel = () => {
        if (
            !projectDisplayId ||
            !eventDisplayId
        ) {
            navigate("/projects");
            return;
        }

        navigate(
            `/projects/${projectDisplayId}/events/${eventDisplayId}`
        );
    };

    if (loading) {
        return (
            <div className={styles.container}>
                <div className={styles.formCard}>
                    <p>読み込み中...</p>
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
                    イベントを削除
                </h1>

                {projectData && (
                    <div className={styles.projectName}>
                        プロジェクト：
                        {projectData.title}
                    </div>
                )}

                {error && (
                    <div className={styles.error}>
                        {error}
                    </div>
                )}

                {eventData && (
                    <div className={styles.confirmArea}>
                        <p className={styles.message}>
                            以下のイベントを削除します。
                        </p>

                        <div className={styles.eventInfo}>
                            <div className={styles.eventTitle}>
                                {eventData.title}
                            </div>

                            <div
                                className={
                                    styles.eventDisplayId
                                }
                            >
                                #{eventData.displayId}
                            </div>

                            {eventData.startDate && (
                                <div
                                    className={
                                        styles.eventDate
                                    }
                                >
                                    開始：
                                    {eventData.startDate}
                                </div>
                            )}

                            {eventData.endDate && (
                                <div
                                    className={
                                        styles.eventDate
                                    }
                                >
                                    終了：
                                    {eventData.endDate}
                                </div>
                            )}

                            {eventData.content && (
                                <div
                                    className={
                                        styles.eventContent
                                    }
                                >
                                    {eventData.content}
                                </div>
                            )}
                        </div>

                        <p className={styles.warning}>
                            この操作は取り消すことができません。
                        </p>
                    </div>
                )}

                <div className={styles.buttons}>
                    <button
                        type="button"
                        className={
                            styles.cancelButton
                        }
                        onClick={handleCancel}
                        disabled={deleting}
                    >
                        キャンセル
                    </button>

                    <button
                        type="button"
                        className={
                            styles.deleteButton
                        }
                        onClick={handleDelete}
                        disabled={
                            deleting ||
                            eventData === null
                        }
                    >
                        {deleting
                            ? "削除中..."
                            : "削除"}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default EventDelete;