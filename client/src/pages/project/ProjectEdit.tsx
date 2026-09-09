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

import styles from "./ProjectEdit.module.css";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";

type UpdateProjectRequest = {
	title: string;
	description: string;
	startDate: string | null;
	endDate: string | null;
	isArchive: boolean;
};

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

type ApiMemberResponse = {
	displayId: string;
	user: UserResponse;
	projectPermissions: string[];
	state: string;
	createdAt: string;
	updatedAt: string;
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
};

type ErrorResponse = {
	status: number;
	code: string;
};

const ProjectEdit = () => {
	const navigate = useNavigate();

	const { projectDisplayId } = useParams<{
		projectDisplayId: string;
	}>();

	const { user, setUser } = useUser();
	const { accessToken, setAccessToken } = useAccessToken();
	const { project, setProject } = useProject();

	const [title, setTitle] = useState("");
	const [description, setDescription] = useState("");

	const [startDate, setStartDate] = useState("");
	const [endDate, setEndDate] = useState("");

	const [noStartDate, setNoStartDate] = useState(false);
	const [noEndDate, setNoEndDate] = useState(false);

	const [isArchive, setIsArchive] = useState(false);

	const [loading, setLoading] = useState(true);
	const [saving, setSaving] = useState(false);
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

				let targetProject: Project | null = null;

				if (
					project !== null &&
					project.displayId === projectDisplayId
				) {
					targetProject = project;
				} else {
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

					targetProject = targetProjectData;

					setProject(targetProjectData);
				}

				if (targetProject === null) {
					setError(
						"プロジェクトを取得できませんでした。"
					);
					setLoading(false);
					return;
				}

				setTitle(targetProject.title);

				setDescription(
					targetProject.description ?? ""
				);

				if (targetProject.startDate) {
					const date = new Date(
						targetProject.startDate
					);

					if (!Number.isNaN(date.getTime())) {
						const localDate = new Date(
							date.getTime() -
							date.getTimezoneOffset() *
							60000
						);

						setStartDate(
							localDate
								.toISOString()
								.slice(0, 16)
						);
					}
				} else {
					setNoStartDate(true);
					setStartDate("");
				}

				if (targetProject.endDate) {
					const date = new Date(
						targetProject.endDate
					);

					if (!Number.isNaN(date.getTime())) {
						const localDate = new Date(
							date.getTime() -
							date.getTimezoneOffset() *
							60000
						);

						setEndDate(
							localDate
								.toISOString()
								.slice(0, 16)
						);
					}
				} else {
					setNoEndDate(true);
					setEndDate("");
				}

				setIsArchive(
					Boolean(targetProject.archivedAt)
				);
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

	const handleSubmit = async (
		event: React.FormEvent<HTMLFormElement>
	) => {
		event.preventDefault();

		if (!projectDisplayId) {
			setError("プロジェクトが指定されていません。");
			return;
		}

		setError(null);
		setSaving(true);

		try {
			let nowAccessToken = accessToken;

			if (!user) {
				nowAccessToken = await getAccessToken(
					accessToken,
					setAccessToken
				);

				if (nowAccessToken === null) {
					setError("ログインしていません。");
					setSaving(false);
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
					setSaving(false);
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
					setSaving(false);
					return;
				}
			}

			const projectRequest: UpdateProjectRequest = {
				title,
				description,
				startDate:
					noStartDate || !startDate
						? null
						: new Date(
							startDate
						).toISOString(),
				endDate:
					noEndDate || !endDate
						? null
						: new Date(
							endDate
						).toISOString(),
				isArchive,
			};

			const response = await fetchWithAuth({
				url: `http://localhost:8080/api/projects/${projectDisplayId}`,
				method: "PUT",
				headers: {
					"Content-Type": "application/json",
				},
				body: JSON.stringify(projectRequest),
				nowAccessToken,
				setAccessToken,
			});

			if (!response.ok) {
				const errorResponse: ErrorResponse =
					await response.json();

				setError(
					getErrorMessage(errorResponse.code)
				);
				setSaving(false);
				return;
			}

			navigate(
				`/projects/${projectDisplayId}`
			);
		} catch {
			setError(
				"プロジェクトの更新に失敗しました。"
			);
		} finally {
			setSaving(false);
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

	const handleDelete = () => {
		if (!projectDisplayId) {
			return;
		}

		navigate(
			`/projects/${projectDisplayId}/delete`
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

			<div className={styles.content}>
				<div className={styles.formCard}>
					<h1 className={styles.title}>
						プロジェクトを編集
					</h1>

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
										event.target.value
									)
								}
								required
								disabled={saving}
							/>
						</div>

						<div className={styles.field}>
							<label
								className={styles.label}
								htmlFor="description"
							>
								説明
							</label>

							<textarea
								id="description"
								className={styles.textarea}
								value={description}
								onChange={(event) =>
									setDescription(
										event.target.value
									)
								}
								disabled={saving}
							/>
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
										event.target.value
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
									checked={noStartDate}
									onChange={(event) => {
										const checked =
											event.target
												.checked;

										setNoStartDate(
											checked
										);

										if (checked) {
											setStartDate(
												""
											);
										}
									}}
									disabled={saving}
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
										event.target.value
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
									checked={noEndDate}
									onChange={(event) => {
										const checked =
											event.target
												.checked;

										setNoEndDate(
											checked
										);

										if (checked) {
											setEndDate(
												""
											);
										}
									}}
									disabled={saving}
								/>
								指定しない
							</label>
						</div>

						<div className={styles.field}>
							<label
								className={
									styles.checkboxLabel
								}
							>
								<input
									type="checkbox"
									checked={isArchive}
									onChange={(event) =>
										setIsArchive(
											event.target
												.checked
										)
									}
									disabled={saving}
								/>
								アーカイブする
							</label>
						</div>

						<div className={styles.buttons}>
							<button
								type="button"
								className={
									styles.cancelButton
								}
								onClick={handleCancel}
								disabled={saving}
							>
								キャンセル
							</button>

							<button
								type="submit"
								className={
									styles.updateButton
								}
								disabled={saving}
							>
								{saving
									? "更新中..."
									: "更新"}
							</button>
						</div>
					</form>
				</div>

				<button
					type="button"
					className={styles.deleteButton}
					onClick={handleDelete}
					disabled={saving}
				>
					プロジェクトを削除
				</button>
			</div>
		</div>
	);
};

export default ProjectEdit;