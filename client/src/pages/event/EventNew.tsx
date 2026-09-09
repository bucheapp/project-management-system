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
	type Event as AppEvent,
} from "../../contexts/EventContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./EventNew.module.css";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";

type EventPriority =
	| "LOW"
	| "MEDIUM"
	| "HIGH"
	| "URGENT";

type EventType =
	| "TOURNAMENT"
	| "COMPETITION"
	| "MATCH"
	| "CONFERENCE"
	| "SEMINAR"
	| "WORKSHOP"
	| "MEETING"
	| "FESTIVAL"
	| "EXHIBITION"
	| "CONCERT"
	| "CEREMONY"
	| "CAMPAIGN"
	| "OTHER";

type EventRequest = {
	title: string;
	content: string;
	type: EventType;
	priority: EventPriority;
	startDate: string | null;
	endDate: string | null;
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
	deletedAt: string | null;
};

type ErrorResponse = {
	status: number;
	code: string;
};

const EventNew = () => {
	const navigate = useNavigate();

	const { projectDisplayId } = useParams<{
		projectDisplayId: string;
	}>();

	const { user, setUser } = useUser();
	const { accessToken, setAccessToken } = useAccessToken();
	const { project, setProject } = useProject();
	const { setEvent } = useEvent();

	const [projectData, setProjectData] =
		useState<Project | null>(null);

	const [title, setTitle] = useState("");
	const [content, setContent] = useState("");

	const [type, setType] =
		useState<EventType>("OTHER");

	const [priority, setPriority] =
		useState<EventPriority>("MEDIUM");

	const [startDate, setStartDate] = useState("");
	const [endDate, setEndDate] = useState("");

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
					setProjectData(project);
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
						getErrorMessage(
							errorResponse.code
						)
					);
					setLoading(false);
					return;
				}

				const projectResponseData: ApiProjectResponse =
					await projectResponse.json();

				const projectData: Project = {
					...projectResponseData,
					startDate:
						projectResponseData.startDate ?? "",
					endDate:
						projectResponseData.endDate ?? "",
					createdAt:
						projectResponseData.createdAt,
					updatedAt:
						projectResponseData.updatedAt ?? "",
					archivedAt:
						projectResponseData.archivedAt ?? "",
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

				setProject(projectData);
				setProjectData(projectData);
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

			const eventRequest: EventRequest = {
				title,
				content,
				type,
				priority,
				startDate: startDate
					? new Date(
						startDate
					).toISOString()
					: null,
				endDate: endDate
					? new Date(
						endDate
					).toISOString()
					: null,
			};

			const response = await fetchWithAuth({
				url: `http://localhost:8080/api/projects/${projectDisplayId}/events`,
				method: "POST",
				headers: {
					"Content-Type": "application/json",
				},
				body: JSON.stringify(eventRequest),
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

			const createdEvent: AppEvent =
				await response.json();

			setEvent(createdEvent);

			navigate(
				`/projects/${projectDisplayId}/events/${createdEvent.displayId}`
			);
		} catch {
			setError(
				"イベントの作成に失敗しました。"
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
			`/projects/${projectDisplayId}/calendar`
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
					イベントを作成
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
									event.target.value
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
									event.target.value as EventType
								)
							}
							disabled={saving}
						>
							<option value="TOURNAMENT">
								トーナメント
							</option>
							<option value="COMPETITION">
								競技
							</option>
							<option value="MATCH">
								試合
							</option>
							<option value="CONFERENCE">
								カンファレンス
							</option>
							<option value="SEMINAR">
								セミナー
							</option>
							<option value="WORKSHOP">
								ワークショップ
							</option>
							<option value="MEETING">
								ミーティング
							</option>
							<option value="FESTIVAL">
								フェスティバル
							</option>
							<option value="EXHIBITION">
								展示会
							</option>
							<option value="CONCERT">
								コンサート
							</option>
							<option value="CEREMONY">
								式典
							</option>
							<option value="CAMPAIGN">
								キャンペーン
							</option>
							<option value="OTHER">
								その他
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
										.value as EventPriority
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
									event.target.value
								)
							}
							disabled={saving}
						/>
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
							disabled={saving}
						/>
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
								styles.createButton
							}
							disabled={saving}
						>
							{saving
								? "作成中..."
								: "作成"}
						</button>
					</div>
				</form>
			</div>
		</div>
	);
};

export default EventNew;