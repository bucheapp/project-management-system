import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";
import {
	useProject,
	type Project,
} from "../../contexts/ProjectContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./ProjectDelete.module.css";
import { toResourceUrl } from "../../utils/resourceUrl";
import UserIcon from "../user/UserIcon";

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

type ErrorResponse = {
	status: number;
	code: string;
};

const ProjectDelete = () => {
	const navigate = useNavigate();

	const { projectDisplayId } = useParams<{
		projectDisplayId: string;
	}>();

	const { user, setUser } = useUser();
	const { accessToken, setAccessToken } = useAccessToken();
	const { project, setProject } = useProject();

	const [targetProject, setTargetProject] =
		useState<Project | null>(null);

	const [loading, setLoading] = useState(true);
	const [deleting, setDeleting] = useState(false);
	const [error, setError] = useState<string | null>(null);

	useEffect(() => {
		const loadProject = async () => {
			if (!projectDisplayId) {
				setError("プロジェクトが指定されていません。");
				setLoading(false);
				return;
			}

			setError(null);
			setLoading(true);

			try {
				let nowAccessToken = accessToken;

				if (!user) {
					nowAccessToken = await getAccessToken(
						accessToken,
						setAccessToken
					);

					if (nowAccessToken === null) {
						setError("ログインしていません。");
						setLoading(false);
						return;
					}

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

					const userData: UserResponse =
						await userResponse.json();

					setUser(userData);
				}

				if (!nowAccessToken) {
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

				if (
					project !== null &&
					project.displayId === projectDisplayId
				) {
					setTargetProject(project);
					setLoading(false);
					return;
				}

				const projectResponse = await fetchWithAuth({
					url: `http://localhost:8080/api/projects/${projectDisplayId}`,
					method: "GET",
					headers: {
						"Content-Type": "application/json",
					},
					nowAccessToken,
					setAccessToken,
				});

				if (!projectResponse.ok) {
					const errorResponse: ErrorResponse =
						await projectResponse.json();

					setError(
						getErrorMessage(errorResponse.code)
					);
					setLoading(false);
					return;
				}

				const projectData: ApiProjectResponse =
					await projectResponse.json();

				const targetProjectData: Project = {
					...projectData,
					startDate:
						projectData.startDate ?? "",
					endDate:
						projectData.endDate ?? "",
					createdAt:
						projectData.createdAt,
					updatedAt:
						projectData.updatedAt ?? "",
					archivedAt:
						projectData.archivedAt ?? "",
					deletedAt:
						projectData.deletedAt ?? "",
					creator: {
						...projectData.creator,
						projectPermissions:
							new Set(
								projectData.creator
									.projectPermissions
							),
					},
					owner: {
						...projectData.owner,
						projectPermissions:
							new Set(
								projectData.owner
									.projectPermissions
							),
					},
				};

				setProject(targetProjectData);
				setTargetProject(targetProjectData);
			} catch {
				setError(
					"プロジェクトの取得に失敗しました。"
				);
			} finally {
				setLoading(false);
			}
		};

		loadProject();
	}, [
		projectDisplayId,
		project,
		user,
		accessToken,
		setAccessToken,
		setProject,
		setUser,
	]);

	const handleDelete = async () => {
		if (!projectDisplayId) {
			setError("プロジェクトが指定されていません。");
			return;
		}

		setError(null);
		setDeleting(true);

		try {
			let nowAccessToken = accessToken;

			if (!user) {
				nowAccessToken = await getAccessToken(
					accessToken,
					setAccessToken
				);

				if (nowAccessToken === null) {
					setError("ログインしていません。");
					setDeleting(false);
					return;
				}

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
					setDeleting(false);
					return;
				}

				const userData: UserResponse =
					await userResponse.json();

				setUser(userData);
			}

			if (!nowAccessToken) {
				nowAccessToken = await getAccessToken(
					accessToken,
					setAccessToken
				);

				if (nowAccessToken === null) {
					setError("ログインしていません。");
					setDeleting(false);
					return;
				}
			}

			const response = await fetchWithAuth({
				url: `http://localhost:8080/api/projects/${projectDisplayId}`,
				method: "DELETE",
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
				setDeleting(false);
				return;
			}

			setProject(null);

			navigate("/users/me/projects");
		} catch {
			setError(
				"プロジェクトの削除に失敗しました。"
			);
		} finally {
			setDeleting(false);
		}
	};

	const handleCancel = () => {
		if (!projectDisplayId) {
			navigate("/projects");
			return;
		}

		navigate(
			`/projects/${projectDisplayId}`
		);
	};

	if (loading) {
		return (
			<div className={styles.container}>
				<div className={styles.deleteCard}>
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
			<div className={styles.deleteCard}>
				<h1 className={styles.title}>
					プロジェクトを削除
				</h1>

				{error && (
					<div className={styles.error}>
						{error}
					</div>
				)}

				{targetProject && (
					<div className={styles.projectInfo}>
						<p className={styles.projectTitle}>
							{targetProject.title}
						</p>

						<p className={styles.message}>
							このプロジェクトを削除しますか？
						</p>

						<p className={styles.warning}>
							この操作は取り消すことができません。
						</p>
					</div>
				)}

				<div className={styles.buttons}>
					<button
						type="button"
						className={styles.cancelButton}
						onClick={handleCancel}
						disabled={deleting}
					>
						キャンセル
					</button>

					<button
						type="button"
						className={styles.deleteButton}
						onClick={handleDelete}
						disabled={
							deleting ||
							targetProject === null
						}
					>
						{deleting
							? "削除中..."
							: "削除する"}
					</button>
				</div>
			</div>
		</div>
	);
};

export default ProjectDelete;