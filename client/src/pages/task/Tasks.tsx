import { useEffect, useState } from "react";
import { useNavigate, useParams, useSearchParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./Tasks.module.css";
import SideBar from "../project/SideBar";
import { toResourceUrl } from "../../utils/resourceUrl";
import UserIcon from "../user/UserIcon";

export type TaskType = "FEATURE" | "ISSUE";

export type TaskProgress =
	| "TODO"
	| "IN_PROGRESS"
	| "REVIEW"
	| "DONE";

export type TaskPriority =
	| "LOW"
	| "MEDIUM"
	| "HIGH"
	| "URGENT";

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
	projectPermissions?: Set<string> | string[];
};

type MemberResponses = {
	members: MemberResponse[];
};

type ProjectPermissionResponses = {
	projectPermissions: string[];
};

export type TaskResponse = {
	displayId: string;
	title: string;
	content: string;
	creator: MemberResponse;
	assigneeMembers: MemberResponses;
	type: TaskType;
	progress: TaskProgress;
	priority: TaskPriority;
	startDate: string;
	endDate: string;
	createdAt: string;
	updatedAt: string;
};

type TaskResponses = {
	tasks: TaskResponse[];
};

type ErrorResponse = {
	status: number;
	code: string;
};

const DEFAULT_PAGE = 0;
const DEFAULT_SIZE = 12;
const DEFAULT_SORT_BY = "priority";
const DEFAULT_DIRECTION = "DESC";

const progressTabs: {
	value: TaskProgress;
	label: string;
}[] = [
	{
		value: "TODO",
		label: "TODO",
	},
	{
		value: "IN_PROGRESS",
		label: "進行中",
	},
	{
		value: "REVIEW",
		label: "レビュー",
	},
	{
		value: "DONE",
		label: "完了",
	},
];

const priorityOrder: Record<TaskPriority, number> = {
	URGENT: 0,
	HIGH: 1,
	MEDIUM: 2,
	LOW: 3,
};

const Tasks = () => {
	const navigate = useNavigate();

	const { projectDisplayId } = useParams<{
		projectDisplayId: string;
	}>();

	const { user, setUser } = useUser();
	const { accessToken, setAccessToken } = useAccessToken();

	const [searchParams, setSearchParams] = useSearchParams();

	const [tasks, setTasks] = useState<TaskResponse[]>([]);

	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<string | null>(null);
	const [hasNext, setHasNext] = useState(true);

	const [hasCreateTaskPermission, setHasCreateTaskPermission] =
		useState(false);

	const pageParam = searchParams.get("page");
	const sizeParam = searchParams.get("size");
	const sortByParam = searchParams.get("sortBy");
	const directionParam = searchParams.get("direction");
	const progressParam = searchParams.get("progress");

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

	const currentProgress: TaskProgress =
		progressParam === "IN_PROGRESS" ||
			progressParam === "REVIEW" ||
			progressParam === "DONE"
			? progressParam
			: "TODO";

	useEffect(() => {
		const hasAllParams =
			pageParam !== null &&
			sizeParam !== null &&
			sortByParam !== null &&
			directionParam !== null &&
			progressParam !== null;

		if (!hasAllParams) {
			setSearchParams({
				page: String(currentPage),
				size: String(pageSize),
				sortBy,
				direction,
				progress: currentProgress,
			});
		}
	}, [
		pageParam,
		sizeParam,
		sortByParam,
		directionParam,
		progressParam,
		currentPage,
		pageSize,
		sortBy,
		direction,
		currentProgress,
		setSearchParams,
	]);

	useEffect(() => {
		const loadTasks = async () => {
			if (!projectDisplayId) {
				setError("プロジェクトが指定されていません。");
				setLoading(false);
				return;
			}

			setLoading(true);
			setError(null);

			let nowAccessToken = accessToken;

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

				const permissionResponse = await fetchWithAuth({
					url:
						`http://localhost:8080/api/projects/${projectDisplayId}/members/me/permissions`,
					method: "GET",
					headers: {
						"Content-Type": "application/json",
					},
					nowAccessToken,
					setAccessToken,
				});

				if (!permissionResponse.ok) {
					const errorResponse: ErrorResponse =
						await permissionResponse.json();

					setError(
						getErrorMessage(errorResponse.code)
					);
					setLoading(false);
					return;
				}

				const permissionResponses: ProjectPermissionResponses =
					await permissionResponse.json();

				const canCreateTask =
					permissionResponses.projectPermissions?.includes(
						"CREATE_TASK"
					) ?? false;

				setHasCreateTaskPermission(canCreateTask);

				const response = await fetchWithAuth({
					url:
						`http://localhost:8080/api/projects/${projectDisplayId}/tasks` +
						`?page=${currentPage}` +
						`&size=${pageSize}` +
						`&sortBy=${encodeURIComponent(sortBy)}` +
						`&direction=${direction}` +
						`&progress=${currentProgress}`,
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

				const taskResponses: TaskResponses =
					await response.json();

				const newTasks =
					taskResponses.tasks ?? [];

				const sortedTasks = [...newTasks].sort(
					(a, b) => {
						const priorityDifference =
							priorityOrder[a.priority] -
							priorityOrder[b.priority];

						if (priorityDifference !== 0) {
							return priorityDifference;
						}

						return (
							new Date(b.createdAt).getTime() -
							new Date(a.createdAt).getTime()
						);
					}
				);

				setTasks(sortedTasks);

				setHasNext(
					newTasks.length === pageSize
				);
			} catch {
				setError(
					"タスク情報の取得に失敗しました。"
				);
			}

			setLoading(false);
		};

		loadTasks();
	}, [
		projectDisplayId,
		currentPage,
		pageSize,
		sortBy,
		direction,
		currentProgress,
		user,
		accessToken,
		setUser,
		setAccessToken,
	]);

	const handleCreateButtonClick = () => {
		navigate(
			`/projects/${projectDisplayId}/tasks/new`
		);
	};

	const handleTaskClick = (taskDisplayId: string) => {
		navigate(
			`/projects/${projectDisplayId}/tasks/${taskDisplayId}`
		);
	};

	const handleProgressChange = (
		progress: TaskProgress
	) => {
		setSearchParams({
			page: "0",
			size: String(pageSize),
			sortBy,
			direction,
			progress,
		});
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
			progress: currentProgress,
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
			progress: currentProgress,
		});
	};

	const getTypeLabel = (type: TaskType) => {
		return type === "FEATURE" ? "機能" : "問題";
	};

	const getPriorityLabel = (
		priority: TaskPriority
	) => {
		switch (priority) {
			case "URGENT":
				return "緊急";
			case "HIGH":
				return "高";
			case "MEDIUM":
				return "中";
			case "LOW":
				return "低";
		}
	};

	if (loading) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="task"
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

	if (error && tasks.length === 0) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="task"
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
				selected="task"
				projectDisplayId={projectDisplayId}
			/>

			<main className={styles.content}>
				<div className={styles.header}>
					<h1 className={styles.title}>
						タスク
					</h1>

					{hasCreateTaskPermission && (
						<div className={styles.createArea}>
							<button
								className={
									styles.createButton
								}
								onClick={
									handleCreateButtonClick
								}
							>
								タスクを作成
							</button>
						</div>
					)}
				</div>

				<div className={styles.tabs}>
					{progressTabs.map((tab) => (
						<button
							key={tab.value}
							type="button"
							className={`${styles.tab} ${
								currentProgress === tab.value
									? styles.activeTab
									: ""
							}`}
							onClick={() =>
								handleProgressChange(
									tab.value
								)
							}
						>
							{tab.label}
						</button>
					))}
				</div>

				{error && (
					<div className={styles.errorMessage}>
						{error}
					</div>
				)}

				{tasks.length === 0 ? (
					<div className={styles.empty}>
						この状態のタスクはありません。
					</div>
				) : (
					<>
						<div className={styles.taskList}>
							{tasks.map((task) => (
								<div
									key={task.displayId}
									className={styles.task}
									onClick={() =>
										handleTaskClick(
											task.displayId
										)
									}
								>
									<div
										className={
											styles.taskHeader
										}
									>
										<span
											className={`${styles.type} ${
												task.type ===
												"FEATURE"
													? styles.feature
													: styles.issue
											}`}
										>
											{getTypeLabel(
												task.type
											)}
										</span>

										<span
											className={`${styles.priority} ${
												styles[
													`priority${task.priority}`
												]
											}`}
										>
											{getPriorityLabel(
												task.priority
											)}
										</span>
									</div>

									<div
										className={
											styles.taskBody
										}
									>
										<h2
											className={
												styles.taskTitle
											}
										>
											{task.title}
										</h2>

										{task.content && (
											<p
												className={
													styles.taskContent
												}
											>
												{task.content}
											</p>
										)}
									</div>

									<div
										className={
											styles.taskFooter
										}
									>
										<span>
											{
												task.creator
													.user
													.displayName
											}
										</span>

										<span>
											{new Date(
												task.createdAt
											).toLocaleString(
												"ja-JP"
											)}
										</span>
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
		</div>
	);
};

export default Tasks;
