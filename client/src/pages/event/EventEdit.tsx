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

import styles from "./EventEdit.module.css";

type EventPriority =
	| "LOW"
	| "MEDIUM"
	| "HIGH"
	| "URGENT";

type EventProgress =
	| "PREPARING"
	| "STARTED"
	| "FINISHED";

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
	startDate: string | null;
	endDate: string | null;
	project: ApiProjectResponse;
	createdAt: string;
	updatedAt: string | null;
	deletedAt: string | null;
};

type ErrorResponse = {
	status: number;
	code: string;
};

type EventRequest = {
	title: string;
	content: string;
	progress: EventProgress;
	type: EventType;
	priority: EventPriority;
	startDate: string | null;
	endDate: string | null;
};

const toProject = (
	data: ApiProjectResponse
): Project => {
	return {
		...data,

		startDate:
			data.startDate ?? "",

		endDate:
			data.endDate ?? "",

		createdAt:
			data.createdAt,

		updatedAt:
			data.updatedAt ?? "",

		archivedAt:
			data.archivedAt ?? "",

		deletedAt:
			data.deletedAt ?? "",

		creator: {
			...data.creator,

			projectPermissions:
				new Set(
					data.creator.projectPermissions
				),
		},

		owner: {
			...data.owner,

			projectPermissions:
				new Set(
					data.owner.projectPermissions
				),
		},
	};
};

const EventEdit = () => {
	const navigate = useNavigate();

	const {
		projectDisplayId,
		eventDisplayId,
	} = useParams<{
		projectDisplayId: string;
		eventDisplayId: string;
	}>();

	const { user, setUser } = useUser();

	const {
		accessToken,
		setAccessToken,
	} = useAccessToken();

	const {
		project,
		setProject,
	} = useProject();

	const {
		event,
		setEvent,
	} = useEvent();

	const [projectData, setProjectData] =
		useState<Project | null>(null);

	const [title, setTitle] =
		useState("");

	const [content, setContent] =
		useState("");

	const [progress, setProgress] =
		useState<EventProgress>("PREPARING");

	const [type, setType] =
		useState<EventType>("OTHER");

	const [priority, setPriority] =
		useState<EventPriority>("MEDIUM");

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

					const targetProject =
						toProject(
							projectResponseData
						);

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
					setTitle(event.title);
					setContent(event.content);

					setType(
						event.type as EventType
					);

					setProgress(
						event.progress as EventProgress
					);

					setPriority(
						event.priority as EventPriority
					);

					if (event.startDate) {
						const date =
							new Date(
								event.startDate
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

					if (event.endDate) {
						const date =
							new Date(
								event.endDate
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

						setLoading(false);
						return;
					}

					const eventResponseData: ApiEventResponse =
						await eventResponse.json();

					const targetProject =
						toProject(
							eventResponseData.project
						);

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

						startDate:
							eventResponseData.startDate ??
							"",

						endDate:
							eventResponseData.endDate ??
							"",

						project:
							targetProject,

						createdAt:
							eventResponseData.createdAt,

						updatedAt:
							eventResponseData.updatedAt ??
							"",

						deletedAt:
							eventResponseData.deletedAt ??
							"",
					};

					setEvent(
						targetEvent
					);

					setTitle(
						targetEvent.title
					);

					setContent(
						targetEvent.content
					);

					setType(
						targetEvent.type as EventType
					);

					setProgress(
						targetEvent.progress as EventProgress
					);

					setPriority(
						targetEvent.priority as EventPriority
					);

					if (
						targetEvent.startDate
					) {
						const date =
							new Date(
								targetEvent.startDate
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
						targetEvent.endDate
					) {
						const date =
							new Date(
								targetEvent.endDate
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
				console.error(
					"EventEdit loadData error:",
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

		if (!eventDisplayId) {
			setError(
				"イベントが指定されていません。"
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

			const eventRequest: EventRequest = {
				title,
				content,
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
					url: `http://localhost:8080/api/projects/${projectDisplayId}/events/${eventDisplayId}`,
					method: "PUT",
					headers: {
						"Content-Type":
							"application/json",
					},
					body: JSON.stringify(
						eventRequest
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
				`/projects/${projectDisplayId}/events/${eventDisplayId}`
			);
		} catch (error) {
			console.error(
				"EventEdit handleSubmit error:",
				error
			);

			setError(
				"イベントの更新に失敗しました。"
			);
		} finally {
			setSaving(false);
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
			<div className={styles.formCard}>
				<h1 className={styles.title}>
					イベントを編集
				</h1>

				{projectData && (
					<div
						className={
							styles.projectName
						}
					>
						プロジェクト：
						{projectData.title}
					</div>
				)}

				{error && (
					<div
						className={
							styles.error
						}
					>
						{error}
					</div>
				)}

				<form
					className={styles.form}
					onSubmit={handleSubmit}
				>
					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="title"
						>
							タイトル
						</label>

						<input
							id="title"
							type="text"
							className={
								styles.input
							}
							value={title}
							onChange={(
								event
							) =>
								setTitle(
									event
										.target
										.value
								)
							}
							required
							disabled={
								saving
							}
						/>
					</div>

					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="content"
						>
							内容
						</label>

						<textarea
							id="content"
							className={
								styles.textarea
							}
							value={content}
							onChange={(
								event
							) =>
								setContent(
									event
										.target
										.value
								)
							}
							disabled={
								saving
							}
						/>
					</div>

					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="type"
						>
							種類
						</label>

						<select
							id="type"
							className={
								styles.input
							}
							value={type}
							onChange={(
								event
							) =>
								setType(
									event
										.target
										.value as EventType
								)
							}
							disabled={
								saving
							}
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

					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="progress"
						>
							進捗
						</label>

						<select
							id="progress"
							className={
								styles.input
							}
							value={
								progress
							}
							onChange={(
								event
							) =>
								setProgress(
									event
										.target
										.value as EventProgress
								)
							}
							disabled={
								saving
							}
						>
							<option value="PREPARING">
								準備中
							</option>

							<option value="STARTED">
								開始
							</option>

							<option value="FINISHED">
								終了
							</option>
						</select>
					</div>

					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="priority"
						>
							優先度
						</label>

						<select
							id="priority"
							className={
								styles.input
							}
							value={
								priority
							}
							onChange={(
								event
							) =>
								setPriority(
									event
										.target
										.value as EventPriority
								)
							}
							disabled={
								saving
							}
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

					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="startDate"
						>
							開始日時
						</label>

						<input
							id="startDate"
							type="datetime-local"
							className={
								styles.input
							}
							value={
								startDate
							}
							onChange={(
								event
							) =>
								setStartDate(
									event
										.target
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

					<div
						className={
							styles.field
						}
					>
						<label
							className={
								styles.label
							}
							htmlFor="endDate"
						>
							終了日時
						</label>

						<input
							id="endDate"
							type="datetime-local"
							className={
								styles.input
							}
							value={endDate}
							onChange={(
								event
							) =>
								setEndDate(
									event
										.target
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

					<div
						className={
							styles.buttons
						}
					>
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

export default EventEdit;
