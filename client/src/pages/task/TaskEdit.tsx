import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";
import {
    useProject,
    type Project,
} from "../../contexts/ProjectContext";
import {
    useTask,
    type Task,
} from "../../contexts/TaskContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./TaskEdit.module.css";
import { toResourceUrl } from "../../utils/resourceUrl";
import UserIcon from "../user/UserIcon";

type TaskPriority =
    | "LOW"
    | "MEDIUM"
    | "HIGH"
    | "URGENT";

type TaskProgress =
    | "TODO"
    | "IN_PROGRESS"
    | "REVIEW"
    | "DONE";

type TaskType =
    | "FEATURE"
    | "ISSUE";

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

type ApiTaskResponse = {
    displayId: string;
    title: string;
    content: string;
    creator: ApiMemberResponse;
    assigneeMembers: {
        members: ApiMemberResponse[];
    };
    type: string;
    progress: string;
    priority: string;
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

type TaskRequest = {
    title: string;
    content: string;
    assigneeMembers: unknown[];
    progress: TaskProgress;
    type: TaskType;
    priority: TaskPriority;
    startDate: string | null;
    endDate: string | null;
};

const TaskEdit = () => {
    const navigate = useNavigate();

    const {
        projectDisplayId,
        taskDisplayId,
    } = useParams<{
        projectDisplayId: string;
        taskDisplayId: string;
    }>();

    const { user, setUser } = useUser();
    const { accessToken, setAccessToken } =
        useAccessToken();

    const { project, setProject } = useProject();
    const { task, setTask } = useTask();

    const [projectData, setProjectData] =
        useState<Project | null>(null);

    const [taskData, setTaskData] =
        useState<Task | null>(null);

    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");

    const [progress, setProgress] =
        useState<TaskProgress>("TODO");

    const [type, setType] =
        useState<TaskType>("FEATURE");

    const [priority, setPriority] =
        useState<TaskPriority>("MEDIUM");

    const [startDate, setStartDate] =
        useState("");

    const [endDate, setEndDate] =
        useState("");

    const [noStartDate, setNoStartDate] =
        useState(false);

    const [noEndDate, setNoEndDate] =
        useState(false);

    const [loading, setLoading] =
        useState(true);

    const [saving, setSaving] =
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

            if (!taskDisplayId) {
                setError(
                    "タスクが指定されていません。"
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
                        setLoading(false);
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
                        setLoading(false);
                        return;
                    }

                    const userData: UserResponse =
                        await userResponse.json();

                    setUser(userData);
                }

                if (
                    nowAccessToken === null
                ) {
                    nowAccessToken =
                        await getAccessToken(
                            accessToken,
                            setAccessToken
                        );

                    if (nowAccessToken === null) {
                        setError(
                            "ログインしていません。"
                        );
                        setLoading(false);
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
                        setLoading(false);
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
                    task !== null &&
                    task.displayId ===
                    taskDisplayId
                ) {
                    setTaskData(task);

                    setTitle(task.title);
                    setContent(task.content);

                    setType(
                        task.type as TaskType
                    );

                    setProgress(
                        task.progress as TaskProgress
                    );

                    setPriority(
                        task.priority as TaskPriority
                    );

                    if (task.startDate) {
                        const date =
                            new Date(
                                task.startDate
                            );

                        setStartDate(
                            toDateTimeLocalValue(
                                date
                            )
                        );

                        setNoStartDate(
                            false
                        );
                    } else {
                        setStartDate("");
                        setNoStartDate(
                            true
                        );
                    }

                    if (task.endDate) {
                        const date =
                            new Date(
                                task.endDate
                            );

                        setEndDate(
                            toDateTimeLocalValue(
                                date
                            )
                        );

                        setNoEndDate(
                            false
                        );
                    } else {
                        setEndDate("");
                        setNoEndDate(
                            true
                        );
                    }
                } else {
                    const taskResponse =
                        await fetchWithAuth({
                            url: `http://localhost:8080/api/projects/${projectDisplayId}/tasks/${taskDisplayId}`,
                            method: "GET",
                            headers: {
                                "Content-Type":
                                    "application/json",
                            },
                            nowAccessToken,
                            setAccessToken,
                        });

                    if (!taskResponse.ok) {
                        const errorResponse: ErrorResponse =
                            await taskResponse.json();

                        setError(
                            getErrorMessage(
                                errorResponse.code
                            )
                        );
                        setLoading(false);
                        return;
                    }

                    const taskResponseData: ApiTaskResponse =
                        await taskResponse.json();

                    const targetTask: Task = {
                        displayId:
                            taskResponseData.displayId,

                        title:
                            taskResponseData.title,

                        content:
                            taskResponseData.content,

                        creator: {
                            user:
                                taskResponseData
                                    .creator.user,

                            projectPermissions:
                                new Set(
                                    taskResponseData
                                        .creator
                                        .projectPermissions
                                ),
                        },

                        assigneeMembers:
                            taskResponseData.assigneeMembers.members.map(
                                (member) => ({
                                    user:
                                        member.user,

                                    projectPermissions:
                                        new Set(
                                            member.projectPermissions
                                        ),
                                })
                            ),

                        type:
                            taskResponseData.type,

                        progress:
                            taskResponseData.progress,

                        priority:
                            taskResponseData.priority,

                        startDate:
                            taskResponseData.startDate ??
                            "",

                        endDate:
                            taskResponseData.endDate ??
                            "",

                        createdAt:
                            taskResponseData.createdAt,

                        updatedAt:
                            taskResponseData.updatedAt ??
                            "",

                        deletedAt:
                            taskResponseData.deletedAt,
                    };

                    setTask(targetTask);
                    setTaskData(targetTask);

                    setTitle(
                        targetTask.title
                    );

                    setContent(
                        targetTask.content
                    );

                    setType(
                        targetTask.type as TaskType
                    );

                    setProgress(
                        targetTask.progress as TaskProgress
                    );

                    setPriority(
                        targetTask.priority as TaskPriority
                    );

                    if (
                        targetTask.startDate
                    ) {
                        const date =
                            new Date(
                                targetTask.startDate
                            );

                        setStartDate(
                            toDateTimeLocalValue(
                                date
                            )
                        );

                        setNoStartDate(
                            false
                        );
                    } else {
                        setStartDate("");
                        setNoStartDate(
                            true
                        );
                    }

                    if (
                        targetTask.endDate
                    ) {
                        const date =
                            new Date(
                                targetTask.endDate
                            );

                        setEndDate(
                            toDateTimeLocalValue(
                                date
                            )
                        );

                        setNoEndDate(
                            false
                        );
                    } else {
                        setEndDate("");
                        setNoEndDate(
                            true
                        );
                    }
                }
            } catch (error) {
                console.error("TaskEdit loadData error:", error);
                console.error("error type:", typeof error);
                console.error("error instanceof Error:", error instanceof Error);

                if (error instanceof Error) {
                    console.error("message:", error.message);
                    console.error("stack:", error.stack);
                }
                setError(
                    "プロジェクトまたはタスクの取得に失敗しました。"
                );
            } finally {
                setLoading(false);
            }
        };

        loadData();
    }, [
        projectDisplayId,
        taskDisplayId,
        user,
        accessToken,
        project,
        task,
        setAccessToken,
        setProject,
        setTask,
        setUser,
    ]);

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        if (!projectDisplayId) {
            setError(
                "プロジェクトが指定されていません。"
            );
            return;
        }

        if (!taskDisplayId) {
            setError(
                "タスクが指定されていません。"
            );
            return;
        }

        setError(null);
        setSaving(true);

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
                    setSaving(false);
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
                    setSaving(false);
                    return;
                }

                const userData: UserResponse =
                    await userResponse.json();

                setUser(userData);
            }

            if (
                nowAccessToken === null
            ) {
                nowAccessToken =
                    await getAccessToken(
                        accessToken,
                        setAccessToken
                    );

                if (nowAccessToken === null) {
                    setError(
                        "ログインしていません。"
                    );
                    setSaving(false);
                    return;
                }
            }

            const taskRequest: TaskRequest = {
                title,
                content,

                assigneeMembers:
                    taskData?.assigneeMembers ?? [],

                progress,
                type,
                priority,

                startDate:
                    noStartDate ||
                        !startDate
                        ? null
                        : new Date(
                            startDate
                        ).toISOString(),

                endDate:
                    noEndDate ||
                        !endDate
                        ? null
                        : new Date(
                            endDate
                        ).toISOString(),
            };

            const response =
                await fetchWithAuth({
                    url: `http://localhost:8080/api/projects/${projectDisplayId}/tasks/${taskDisplayId}`,
                    method: "PUT",
                    headers: {
                        "Content-Type":
                            "application/json",
                    },
                    body: JSON.stringify(
                        taskRequest
                    ),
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
                setSaving(false);
                return;
            }

            navigate(
                `/projects/${projectDisplayId}/tasks/${taskDisplayId}`
            );
        } catch {
            setError(
                "タスクの更新に失敗しました。"
            );
        } finally {
            setSaving(false);
        }
    };

    const handleCancel = () => {
        if (
            !projectDisplayId ||
            !taskDisplayId
        ) {
            navigate("/projects");
            return;
        }

        navigate(
            `/projects/${projectDisplayId}/tasks/${taskDisplayId}`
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
                    タスクを編集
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
                            type="text"
                            className={styles.input}
                            value={title}
                            onChange={(event) =>
                                setTitle(
                                    event.target
                                        .value
                                )
                            }
                            required
                            disabled={saving}
                        />
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="content"
                        >
                            内容
                        </label>

                        <textarea
                            id="content"
                            className={styles.textarea}
                            value={content}
                            onChange={(event) =>
                                setContent(
                                    event.target
                                        .value
                                )
                            }
                            disabled={saving}
                        />
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="type"
                        >
                            種類
                        </label>

                        <select
                            id="type"
                            className={styles.input}
                            value={type}
                            onChange={(event) =>
                                setType(
                                    event.target
                                        .value as TaskType
                                )
                            }
                            disabled={saving}
                        >
                            <option value="FEATURE">
                                機能
                            </option>

                            <option value="ISSUE">
                                課題
                            </option>
                        </select>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="progress"
                        >
                            進捗
                        </label>

                        <select
                            id="progress"
                            className={styles.input}
                            value={progress}
                            onChange={(event) =>
                                setProgress(
                                    event.target
                                        .value as TaskProgress
                                )
                            }
                            disabled={saving}
                        >
                            <option value="TODO">
                                TODO
                            </option>

                            <option value="IN_PROGRESS">
                                進行中
                            </option>

                            <option value="REVIEW">
                                レビュー
                            </option>

                            <option value="DONE">
                                完了
                            </option>
                        </select>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="priority"
                        >
                            優先度
                        </label>

                        <select
                            id="priority"
                            className={styles.input}
                            value={priority}
                            onChange={(event) =>
                                setPriority(
                                    event.target
                                        .value as TaskPriority
                                )
                            }
                            disabled={saving}
                        >
                            <option value="LOW">
                                低
                            </option>

                            <option value="MEDIUM">
                                中
                            </option>

                            <option value="HIGH">
                                高
                            </option>

                            <option value="URGENT">
                                緊急
                            </option>
                        </select>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="startDate"
                        >
                            開始日時
                        </label>

                        <input
                            id="startDate"
                            type="datetime-local"
                            className={styles.input}
                            value={startDate}
                            onChange={(event) =>
                                setStartDate(
                                    event.target
                                        .value
                                )
                            }
                            disabled={
                                noStartDate ||
                                saving
                            }
                        />

                        <label
                            className={
                                styles.checkboxLabel
                            }
                        >
                            <input
                                type="checkbox"
                                checked={
                                    noStartDate
                                }
                                onChange={(
                                    event
                                ) => {
                                    const checked =
                                        event
                                            .target
                                            .checked;

                                    setNoStartDate(
                                        checked
                                    );

                                    if (
                                        checked
                                    ) {
                                        setStartDate(
                                            ""
                                        );
                                    }
                                }}
                                disabled={
                                    saving
                                }
                            />
                            指定しない
                        </label>
                    </div>

                    <div className={styles.field}>
                        <label
                            className={styles.label}
                            htmlFor="endDate"
                        >
                            終了日時
                        </label>

                        <input
                            id="endDate"
                            type="datetime-local"
                            className={styles.input}
                            value={endDate}
                            onChange={(event) =>
                                setEndDate(
                                    event.target
                                        .value
                                )
                            }
                            disabled={
                                noEndDate ||
                                saving
                            }
                        />

                        <label
                            className={
                                styles.checkboxLabel
                            }
                        >
                            <input
                                type="checkbox"
                                checked={
                                    noEndDate
                                }
                                onChange={(
                                    event
                                ) => {
                                    const checked =
                                        event
                                            .target
                                            .checked;

                                    setNoEndDate(
                                        checked
                                    );

                                    if (
                                        checked
                                    ) {
                                        setEndDate(
                                            ""
                                        );
                                    }
                                }}
                                disabled={
                                    saving
                                }
                            />
                            指定しない
                        </label>
                    </div>

                    <div className={styles.buttons}>
                        <button
                            type="button"
                            className={
                                styles.cancelButton
                            }
                            onClick={
                                handleCancel
                            }
                            disabled={
                                saving
                            }
                        >
                            キャンセル
                        </button>

                        <button
                            type="submit"
                            className={
                                styles.updateButton
                            }
                            disabled={
                                saving
                            }
                        >
                            {saving
                                ? "更新中..."
                                : "更新"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

const toDateTimeLocalValue = (
    date: Date
): string => {
    const year =
        date.getFullYear();

    const month =
        String(
            date.getMonth() + 1
        ).padStart(2, "0");

    const day =
        String(
            date.getDate()
        ).padStart(2, "0");

    const hours =
        String(
            date.getHours()
        ).padStart(2, "0");

    const minutes =
        String(
            date.getMinutes()
        ).padStart(2, "0");

    return `${year}-${month}-${day}T${hours}:${minutes}`;
};

export default TaskEdit;