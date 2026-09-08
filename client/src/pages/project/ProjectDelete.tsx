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
	const { accessToken, setAccessToken } =
		useAccessToken();

	const { project, setProject } = useProject();

	const [projectData, setProjectData] =
		useState<Project | null>(null);

	const [loading, setLoading] =
		useState(true);

	const [deleting, setDeleting] =
		useState(false);

	const [error, setError] =
		useState<string | null>(null);

	useEffect(() => {
		const loadProject = async () => {
			if (!projectDisplayId) {
				setError(
					"プロジェクトが指定されていません。"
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

				/*
				 * ProjectContext に対象プロジェクトが
				 * 存在する場合はAPIから再取得しない
				 */
				if (
					project !== null &&
					project.displayId ===
						projectDisplayId
				) {
					setProjectData(project);
					return;
				}

				/*
				 * プロジェクト取得
				 */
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

				setProject(targetProject);
				setProjectData(targetProject);
			} catch (error) {
				console.error(
					"ProjectDelete loadProject error:",
					error
				);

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
			setError(
				"プロジェクトが指定されていません。"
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
					url: `http://localhost:8080/api/projects/${projectDisplayId}`,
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

			setProject(null);

			navigate("/users/me/projects");
		} catch (error) {
			console.error(
				"ProjectDelete error:",
				error
			);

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
					プロジェクトを削除
				</h1>

				{error && (
					<div className={styles.error}>
						{error}
					</div>
				)}

				{projectData && (
					<div className={styles.confirmArea}>
						<div className={styles.projectInfo}>
							<div className={styles.infoRow}>
								<div
									className={
										styles.infoLabel
									}
								>
									プロジェクト名
								</div>

								<div
									className={
										styles.infoValue
									}
								>
									{projectData.title}
								</div>
							</div>

							<div className={styles.infoRow}>
								<div
									className={
										styles.infoLabel
									}
								>
									プロジェクトdisplayId
								</div>

								<div
									className={
										styles.infoValue
									}
								>
									{projectData.displayId}
								</div>
							</div>
						</div>

						<p className={styles.warning}>
							この操作は取り消すことができません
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
							projectData === null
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

export default ProjectDelete;
