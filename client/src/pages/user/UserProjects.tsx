import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./UserProjects.module.css";
import SideBar from "./SideBar";
import { toResourceUrl } from "../../utils/resourceUrl";

type UserResponse = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createAt: string;
    permissions: Set<string>;
};

type MemberResponse = {
    user: UserResponse;
    projectPermissions: Set<string>;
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

type ProjectResponses = {
    projects: ProjectResponse[];
};

type ErrorResponse = {
    status: number;
    code: string;
};

const DEFAULT_PAGE = 0;
const DEFAULT_SIZE = 5;
const DEFAULT_SORT_BY = "createdAt";
const DEFAULT_DIRECTION = "DESC";

const UserProject = () => {
    const { user } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();

    const [searchParams, setSearchParams] = useSearchParams();
    const navigate = useNavigate();

    const [projects, setProjects] = useState<ProjectResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [hasNext, setHasNext] = useState(true);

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
        const loadProjects = async () => {
            setLoading(true);
            setError(null);

            let nowAccessToken = accessToken;

            if (user === null) {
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

            try {
                const response = await fetchWithAuth({
                    url:
                        `http://localhost:8080/api/users/me/projects` +
                        `?page=${currentPage}` +
                        `&size=${pageSize}` +
                        `&sortBy=${encodeURIComponent(sortBy)}` +
                        `&direction=${direction}`,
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

                const projectResponses: ProjectResponses =
                    await response.json();

                const newProjects =
                    projectResponses.projects ?? [];

                setProjects(newProjects);

                setHasNext(
                    newProjects.length === pageSize
                );
            } catch {
                setError(
                    "プロジェクト情報の取得に失敗しました。"
                );
            }

            setLoading(false);
        };

        loadProjects();
    }, [
        currentPage,
        pageSize,
        sortBy,
        direction,
        user,
        accessToken,
        setAccessToken,
    ]);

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

    const handleProjectClick = (projectDisplayId: string) => {
        navigate(`/projects/${projectDisplayId}`);
    };

    const handleCreateProject = () => {
        navigate("/projects/new");
    };

    if (loading) {
        return (
            <div className={styles.page}>
                <SideBar selected="project" />

                <div className={styles.container}>
                    <div className={styles.content}>
                        <div className={styles.message}>
                            読み込み中...
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className={styles.page}>
                <SideBar selected="project" />

                <div className={styles.container}>
                    <div className={styles.content}>
                        <div className={styles.error}>
                            {error}
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className={styles.page}>
            <SideBar selected="project" displayCreateUser={
                    user?.permissions.permissions.some(
                        (permission) => permission.name === "CREATE_USER"
                    )
                    || false} />

            <div className={styles.container}>
                <div className={styles.content}>
                    <div className={styles.header}>
                        <button
                            className={styles.createButton}
                            onClick={handleCreateProject}
                        >
                            プロジェクトを作成
                        </button>

                        <h1 className={styles.title}>
                            プロジェクト
                        </h1>
                    </div>


                    {projects.length === 0 ? (
                        <div className={styles.empty}>
                            参加したプロジェクトがありません
                        </div>
                    ) : (
                        <>
                            <div className={styles.projectList}>
                                {projects.map((project) => (
                                    <div
                                        className={styles.project}
                                        key={project.displayId}
                                        onClick={() =>
                                            handleProjectClick(
                                                project.displayId
                                            )
                                        }
                                    >
                                        <h2
                                            className={
                                                styles.projectTitle
                                            }
                                        >
                                            {project.title}
                                        </h2>

                                        <p
                                            className={
                                                styles.description
                                            }
                                        >
                                            {project.description}
                                        </p>

                                        <div
                                            className={
                                                styles.projectInfo
                                            }
                                        >
                                            <span
                                                className={
                                                    styles.label
                                                }
                                            >
                                                所有者
                                            </span>

                                            <div
                                                className={
                                                    styles.ownerUser
                                                }
                                            >
                                                <img
                                                    src={
                                                        toResourceUrl("public/icons/",project
                                                            .owner
                                                            .user
                                                            .iconUrl)
                                                    }
                                                    alt={
                                                        project
                                                            .owner
                                                            .user
                                                            .displayName
                                                    }
                                                    className={
                                                        styles.ownerIcon
                                                    }
                                                />

                                                <span
                                                    className={
                                                        styles.ownerName
                                                    }
                                                >
                                                    @
                                                    {
                                                        project
                                                            .owner
                                                            .user
                                                            .displayName
                                                    }
                                                </span>
                                            </div>
                                        </div>
                                    </div>
                                ))}
                            </div>

                            <div
                                className={
                                    styles.pagination
                                }
                            >
                                <button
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
                </div>
            </div>
        </div>
    );
};

export default UserProject;
