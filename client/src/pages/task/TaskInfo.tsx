import { useEffect, useState } from "react";
import {
	useNavigate,
	useParams,
} from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./TaskInfo.module.css";
import SideBar from "../project/SideBar";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";
import Comment from "../comment/Comment";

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
	state: string;
	createdAt: string;
	updatedAt: string;
};

type MemberResponses = {
	members: MemberResponse[];
};

type ProjectPermissionResponses = {
	projectPermissions: string[];
};

type TaskResponse = {
	displayId: string;
	title: string;
	content: string;
	creator: MemberResponse;
	assigneeMembers: MemberResponses;
	type: TaskType;
	progress: TaskProgress;
	priority: TaskPriority;
	startDate: string | null;
	endDate: string | null;
	createdAt: string;
	updatedAt: string | null;
	deletedAt: string | null;
};

type UpdateTaskProgressRequest = {
	progress: TaskProgress;
};

type ErrorResponse = {
	status: number;
	code: string;
};

const progressColumns: {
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

const TaskInfo = () => {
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

	const [task, setTask] =
		useState<TaskResponse | null>(null);

	const [commentOpen, setCommentOpen] = useState(false);

	const [loading, setLoading] =
		useState(true);

	const [updatingProgress, setUpdatingProgress] =
		useState(false);

	const [error, setError] =
		useState<string | null>(null);

	const [hasEditTaskPermission, setHasEditTaskPermission] =
		useState(false);

	const [hasViewTaskCommentPermission, setHasViewTaskCommentPermission] =
		useState(false);

	const [hasEditTaskProgressPermission, setHasEditTaskProgressPermission] =
		useState(false);

	const loadTask = async () => {
		if (!projectDisplayId || !taskDisplayId) {
			setError("タスクが指定されていません。");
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
				const userResponse =
					await fetchWithAuth({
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

			const permissionResponse = await fetchWithAuth({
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

			if (permissionResponse.ok) {
				const permissionResponses: ProjectPermissionResponses =
					await permissionResponse.json();

				const projectPermissions =
					permissionResponses.projectPermissions ?? [];

				setHasEditTaskPermission(
					projectPermissions.includes("EDIT_TASK")
				);

				setHasViewTaskCommentPermission(
					projectPermissions.includes(
						"VIEW_TASK_COMMENT"
					)
				);

				setHasEditTaskProgressPermission(
					projectPermissions.includes(
						"EDIT_TASK_PROGRESS"
					)
				);
			} else {
				setHasEditTaskPermission(false);
				setHasViewTaskCommentPermission(false);
				setHasEditTaskProgressPermission(false);
			}

			const response = await fetchWithAuth({
				url:
					`http://localhost:8080/api/projects/` +
					`${projectDisplayId}/tasks/${taskDisplayId}`,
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

			const taskResponse: TaskResponse =
				await response.json();

			setTask(taskResponse);
		} catch {
			setError(
				"タスク情報の取得に失敗しました。"
			);
		}

		setLoading(false);
	};

	useEffect(() => {
		loadTask();
	}, [
		projectDisplayId,
		taskDisplayId,
		user,
		accessToken,
		setUser,
		setAccessToken,
	]);

	const handleDragStart = (
		event: React.DragEvent<HTMLDivElement>
	) => {
		if (!hasEditTaskProgressPermission) {
			event.preventDefault();
			return;
		}

		event.dataTransfer.setData(
			"taskProgress",
			task?.progress ?? ""
		);

		event.dataTransfer.effectAllowed = "move";
	};

	const handleDragOver = (
		event: React.DragEvent<HTMLDivElement>
	) => {
		if (!hasEditTaskProgressPermission) {
			return;
		}

		event.preventDefault();

		event.dataTransfer.dropEffect = "move";
	};

	const handleDrop = async (
		event: React.DragEvent<HTMLDivElement>,
		progress: TaskProgress
	) => {
		event.preventDefault();

		if (!hasEditTaskProgressPermission) {
			return;
		}

		if (
			task === null ||
			task.progress === progress ||
			updatingProgress
		) {
			return;
		}

		if (!projectDisplayId || !taskDisplayId) {
			return;
		}

		let nowAccessToken = accessToken;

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

		setUpdatingProgress(true);
		setError(null);

		try {
			const requestBody: UpdateTaskProgressRequest = {
				progress,
			};

			const response = await fetchWithAuth({
				url:
					`http://localhost:8080/api/projects/` +
					`${projectDisplayId}/tasks/` +
					`${taskDisplayId}/progress`,
				method: "PATCH",
				headers: {
					"Content-Type": "application/json",
				},
				body: JSON.stringify(requestBody),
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

				setUpdatingProgress(false);
				return;
			}

			setTask((currentTask) => {
				if (currentTask === null) {
					return currentTask;
				}

				return {
					...currentTask,
					progress,
				};
			});
		} catch {
			setError(
				"タスクの進捗の更新に失敗しました。"
			);
		}

		setUpdatingProgress(false);
	};

	const handleBack = () => {
		navigate(
			`/projects/${projectDisplayId}/tasks`
		);
	};

	const handleTaskEdit = () => {
		if (!projectDisplayId) {
			return;
		}

		if (!taskDisplayId) {
			return;
		}

		navigate(
			`/projects/${projectDisplayId}/tasks/${taskDisplayId}/edit`
		);
	};

	const getTypeLabel = (
		type: TaskType
	) => {
		return type === "FEATURE"
			? "機能"
			: "問題";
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

	const getProgressLabel = (
		progress: TaskProgress
	) => {
		switch (progress) {
			case "TODO":
				return "TODO";
			case "IN_PROGRESS":
				return "進行中";
			case "REVIEW":
				return "レビュー";
			case "DONE":
				return "完了";
		}
	};

	if (loading) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="task"
					projectDisplayId={
						projectDisplayId
					}
				/>

				<main className={styles.content}>
					<div className={styles.message}>
						読み込み中...
					</div>
				</main>
			</div>
		);
	}

	if (error && task === null) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="task"
					projectDisplayId={
						projectDisplayId
					}
				/>

				<main className={styles.content}>
					<div className={styles.error}>
						{error}
					</div>
				</main>
			</div>
		);
	}

	if (task === null) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="task"
					projectDisplayId={
						projectDisplayId
					}
				/>

				<main className={styles.content}>
					<div className={styles.empty}>
						タスクが見つかりません。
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
				projectDisplayId={
					projectDisplayId
				}
			/>

			{hasViewTaskCommentPermission && (
				<>
					<button
						type="button"
						className={
							styles.commentButton
						}
						onClick={() =>
							setCommentOpen(true)
						}
						aria-label="コメント"
					>
						<span
							className={
								styles.commentIcon
							}
						>
							💬
						</span>
					</button>

					<Comment
						open={commentOpen}
						onClose={() =>
							setCommentOpen(false)
						}
						commentLocation={"TASK"}
						locationDisplayId={
							taskDisplayId || ""
						}
					/>
				</>
			)}

			<main className={styles.content}>
				<div className={styles.header}>
					<button
						type="button"
						className={styles.backButton}
						onClick={handleBack}
					>
						← タスク一覧
					</button>

					<h1 className={styles.title}>
						タスク詳細
					</h1>
				</div>

				{error && (
					<div className={styles.errorMessage}>
						{error}
					</div>
				)}

				<div className={styles.taskInfo}>
					<div className={styles.taskHeader}>
						<div
							className={
								styles.taskHeaderLeft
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

						<span
							className={
								styles.displayId
							}
						>
							@{task.displayId}
						</span>
					</div>

					<h2 className={styles.taskTitle}>
						{task.title}
					</h2>

					{task.content && (
						<p className={styles.taskContent}>
							{task.content}
						</p>
					)}

					<div className={styles.details}>
						<div className={styles.detail}>
							<span
								className={
									styles.detailLabel
								}
							>
								作成者
							</span>

							<div
								className={
									styles.member
								}
							>
								<img
									src={toResourceUrl(
										"public/icons/",
										task
											.creator
											.user
											.iconUrl
									)}
									alt=""
									className={
										styles.avatar
									}
								/>

								<span>
									@
									{
										task
											.creator
											.user
											.displayName
									}
								</span>
							</div>
						</div>

						<div className={styles.detail}>
							<span
								className={
									styles.detailLabel
								}
							>
								担当者
							</span>

							{task.assigneeMembers
								.members
								.length === 0 ? (
								<span
									className={
										styles.noAssignee
									}
								>
									担当者なし
								</span>
							) : (
								<div
									className={
										styles.assigneeList
									}
								>
									{task
										.assigneeMembers
										.members
										.map(
											(
												member
											) => (
												<div
													key={
														member
															.user
															.displayId
													}
													className={
														styles.member
													}
												>
													<img
														src={toResourceUrl(
															"public/icons/",
															member
																.user
																.iconUrl
														)}
														alt=""
														className={
															styles.avatar
														}
													/>

													<span>
														{
															member
																.user
																.displayName
														}
													</span>
												</div>
											)
										)}
								</div>
							)}
						</div>

						<div className={styles.dateArea}>
							<div className={styles.date}>
								<span
									className={
										styles.detailLabel
									}
								>
									開始日時
								</span>

								<span>
									{task.startDate
										? new Date(
												task.startDate
											).toLocaleString(
												"ja-JP"
											)
										: "未設定"}
								</span>
							</div>

							<div className={styles.date}>
								<span
									className={
										styles.detailLabel
									}
								>
									終了日時
								</span>

								<span>
									{task.endDate
										? new Date(
												task.endDate
											).toLocaleString(
												"ja-JP"
											)
										: "未設定"}
								</span>
							</div>
						</div>
					</div>

					{hasEditTaskPermission && (
						<div className={styles.editSection}>
							<button
								type="button"
								className={
									styles.editButton
								}
								onClick={
									handleTaskEdit
								}
							>
								タスクを編集
							</button>
						</div>
					)}
				</div>

				<div className={styles.progressTitle}>
					進捗
				</div>

				{updatingProgress && (
					<div className={styles.updating}>
						進捗を更新しています...
					</div>
				)}

				<div className={styles.progressBoard}>
					{progressColumns.map(
						(column) => (
							<div
								key={
									column.value
								}
								className={`${styles.progressColumn} ${
									task.progress ===
									column.value
										? styles.currentColumn
										: ""
								}`}
								onDragOver={
									hasEditTaskProgressPermission
										? handleDragOver
										: undefined
								}
								onDrop={
									hasEditTaskProgressPermission
										? (event) =>
												handleDrop(
													event,
													column.value
												)
										: undefined
								}
							>
								<div
									className={
										styles.columnHeader
									}
								>
									<span>
										{
											column.label
										}
									</span>

									{task.progress ===
										column.value && (
										<span
											className={
												styles.currentLabel
											}
										>
											現在
										</span>
									)}
								</div>

								{task.progress ===
									column.value && (
									<div
										draggable={
											hasEditTaskProgressPermission &&
											!updatingProgress
										}
										onDragStart={
											hasEditTaskProgressPermission
												? handleDragStart
												: undefined
										}
										className={
											styles.dragTask
										}
									>
										<div
											className={
												styles.dragTaskTitle
											}
										>
											{
												task.title
											}
										</div>

										<div
											className={
												styles.dragTaskId
											}
										>
											@
											{
												task.displayId
											}
										</div>

										<div
											className={
												styles.dragTaskProgress
											}
										>
											{
												getProgressLabel(
													task.progress
												)
											}
										</div>
									</div>
								)}
							</div>
						)
					)}
				</div>

				<div className={styles.createdInfo}>
					作成日時：
					{new Date(
						task.createdAt
					).toLocaleString("ja-JP")}
				</div>
			</main>
		</div>
	);
};

export default TaskInfo;
