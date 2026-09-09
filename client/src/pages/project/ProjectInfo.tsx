import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import {
    useProject,
    type Project,
} from "../../contexts/ProjectContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./ProjectInfo.module.css";
import SideBar from "./SideBar";
import { toResourceUrl } from "../../utils/resourceUrl";
import UserIcon from "../user/UserIcon";
import Comment from "../comment/Comment";
import { useUser } from "../../contexts/UserContext";
import ProjectRequest from "./ProjectRequest";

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

type ProjectInfoResponse = {
    totalTaskCount: number;
    completedTaskCount: number;
    totalMemberCount: number;
};

type ErrorResponse = {
    status: number;
    code: string;
};

const ProjectInfo = () => {
    const navigate = useNavigate();

    const { projectDisplayId } = useParams<{
        projectDisplayId: string;
    }>();

    const { user, setUser } = useUser();

    const { project, setProject } = useProject();
    const { accessToken, setAccessToken } = useAccessToken();

    const [commentOpen, setCommentOpen] = useState(false);

    const [projectInfo, setProjectInfo] =
        useState<ProjectInfoResponse | null>(null);

    const [currentProject, setCurrentProject] =
        useState<Project | null>(null);

    const [errorCode, setErrorCode] =
        useState("");

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const loadProject = async () => {
            if (!projectDisplayId) {
                setError("プロジェクトが指定されていません。");
                setLoading(false);
                return;
            }

            setLoading(true);
            setError(null);

            let loadedProject: Project | null = null;

            if (
                project &&
                project.displayId === projectDisplayId
            ) {
                loadedProject = project;
            } else {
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
                                getErrorMessage(
                                    errorResponse.code
                                )
                            );

                            setLoading(false);
                            return;
                        }

                        const currentUser: UserResponse =
                            await userResponse.json();

                        setUser(currentUser);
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

                        if (
                            errorResponse.code ===
                            "MEMBER_NOT_FOUND"
                            || "MEMBER_PENDING"
                        ) {
                            setErrorCode(errorResponse.code);
                            setLoading(false);
                            return;
                        }

                        setError(
                            getErrorMessage(
                                errorResponse.code
                            )
                        );

                        setLoading(false);
                        return;
                    }

                    loadedProject = await response.json();

                    setProject(loadedProject);
                } catch {
                    setError(
                        "プロジェクト情報の取得に失敗しました。"
                    );

                    setLoading(false);
                    return;
                }
            }

            setCurrentProject(loadedProject);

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
                    url: `http://localhost:8080/api/projects/${projectDisplayId}/info`,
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
                        getErrorMessage(
                            errorResponse.code
                        )
                    );

                    setLoading(false);
                    return;
                }

                const projectInfoResponse: ProjectInfoResponse =
                    await response.json();

                setProjectInfo(projectInfoResponse);
            } catch {
                setError(
                    "プロジェクト情報の取得に失敗しました。"
                );
            }

            setLoading(false);
        };

        loadProject();
    }, [
        projectDisplayId,
        project,
        accessToken,
        setAccessToken,
        setProject,
    ]);

    const handleEdit = () => {
        if (!projectDisplayId) {
            return;
        }

        navigate(`/projects/${projectDisplayId}/edit`);
    };

    if (errorCode == "MEMBER_NOT_FOUND") {
        return <ProjectRequest />;
    } else if(errorCode == "MEMBER_PENDING") {
        return <ProjectRequest pending={true} />;
    }

    if (loading) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="info"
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

    if (error) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="info"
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

    if (!currentProject) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="info"
                    projectDisplayId={projectDisplayId}
                />

                <main className={styles.content}>
                    <div className={styles.message}>
                        プロジェクト情報がありません。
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
                selected="info"
                projectDisplayId={projectDisplayId}
            />

            <button
                type="button"
                className={styles.commentButton}
                onClick={() => setCommentOpen(true)}
                aria-label="コメント"
            >
                <span className={styles.commentIcon}>
                    💬
                </span>
            </button>

            <Comment
                open={commentOpen}
                onClose={() => setCommentOpen(false)}
                commentLocation={"PROJECT"}
                locationDisplayId={projectDisplayId || ""}
            />

            <main className={styles.content}>
                <h1 className={styles.title}>
                    プロジェクトの情報
                </h1>

                <div className={styles.project}>
                    <div className={styles.projectHeader}>
                        <h2 className={styles.projectTitle}>
                            {currentProject.title}
                        </h2>

                        <p
                            className={
                                styles.projectDisplayId
                            }
                        >
                            @{currentProject.displayId}
                        </p>
                    </div>

                    {currentProject.description && (
                        <div className={styles.description}>
                            <span className={styles.label}>
                                説明
                            </span>

                            <p
                                className={
                                    styles.descriptionText
                                }
                            >
                                {currentProject.description}
                            </p>
                        </div>
                    )}

                    <div className={styles.statistics}>
                        <div className={styles.stat}>
                            <span
                                className={
                                    styles.statLabel
                                }
                            >
                                全タスク数
                            </span>

                            <span
                                className={
                                    styles.statValue
                                }
                            >
                                {projectInfo?.totalTaskCount ??
                                    0}
                            </span>
                        </div>

                        <div className={styles.stat}>
                            <span
                                className={
                                    styles.statLabel
                                }
                            >
                                完了タスク数
                            </span>

                            <span
                                className={
                                    styles.statValue
                                }
                            >
                                {projectInfo?.completedTaskCount ??
                                    0}
                            </span>
                        </div>

                        <div className={styles.stat}>
                            <span
                                className={
                                    styles.statLabel
                                }
                            >
                                参加人数
                            </span>

                            <span
                                className={
                                    styles.statValue
                                }
                            >
                                {projectInfo?.totalMemberCount ??
                                    0}
                            </span>
                        </div>
                    </div>

                    <div className={styles.owner}>
                        <span className={styles.label}>
                            オーナー
                        </span>

                        <div className={styles.ownerUser}>
                            <img
                                className={
                                    styles.ownerIcon
                                }
                                src={toResourceUrl(
                                    "public/icons/",
                                    currentProject.owner
                                        .user.iconUrl
                                )}
                                alt={`${currentProject.owner.user.name}のアイコン`}
                            />

                            <div className={styles.ownerInfo}>
                                <span
                                    className={
                                        styles.ownerName
                                    }
                                >
                                    {
                                        currentProject.owner
                                            .user.name
                                    }
                                </span>

                                <span
                                    className={
                                        styles.ownerDisplayName
                                    }
                                >
                                    @
                                    {
                                        currentProject.owner
                                            .user.displayName
                                    }
                                </span>
                            </div>
                        </div>
                    </div>

                    <div className={styles.editSection}>
                        <button
                            type="button"
                            className={styles.editButton}
                            onClick={handleEdit}
                        >
                            プロジェクトを編集
                        </button>
                    </div>
                </div>
            </main>
        </div>
    );
};

export default ProjectInfo;
