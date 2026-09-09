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

import styles from "./EventInfo.module.css";
import SideBar from "../project/SideBar";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";
import Comment from "../comment/Comment";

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

export type EventPriority =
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
	projectId: string;
	user: UserResponse;
	projectPermissions?: Set<string> | string[];
	state: string;
	createdAt: string;
	updatedAt: string;
};

type ProjectResponse = {
	displayId: string;
	name?: string;
};

type EventResponse = {
	displayId: string;
	title: string;
	content: string;
	creator: MemberResponse;
	type: EventType;
	priority: EventPriority;
	startDate: string | null;
	endDate: string | null;
	project: ProjectResponse;
	createdAt: string;
	updatedAt: string | null;
	deletedAt: string | null;
};

type ProjectPermissionResponses = {
	projectPermissions: string[];
};

type TimeResponse = {
	time: string;
};

type ErrorResponse = {
	status: number;
	code: string;
};

const eventTypeLabels: Record<EventType, string> = {
	TOURNAMENT: "トーナメント",
	COMPETITION: "競技",
	MATCH: "試合",
	CONFERENCE: "カンファレンス",
	SEMINAR: "セミナー",
	WORKSHOP: "ワークショップ",
	MEETING: "ミーティング",
	FESTIVAL: "フェスティバル",
	EXHIBITION: "展示会",
	CONCERT: "コンサート",
	CEREMONY: "式典",
	CAMPAIGN: "キャンペーン",
	OTHER: "その他",
};

const EventInfo = () => {
	const navigate = useNavigate();

	const {
		projectDisplayId,
		eventDisplayId,
	} = useParams<{
		projectDisplayId: string;
		eventDisplayId: string;
	}>();

	const { user, setUser } = useUser();
	const { accessToken, setAccessToken } =
		useAccessToken();

	const [event, setEvent] =
		useState<EventResponse | null>(null);

	const [currentTime, setCurrentTime] =
		useState<Date | null>(null);

	const [loading, setLoading] =
		useState(true);

	const [error, setError] =
		useState<string | null>(null);

	const [commentOpen, setCommentOpen] =
		useState(false);

	const [projectPermissions, setProjectPermissions] =
		useState<string[]>([]);

	const hasEditEventPermission =
		projectPermissions.includes("EDIT_EVENT");

	const hasViewEventCommentPermission =
		projectPermissions.includes(
			"VIEW_EVENT_COMMENT"
		);

	const loadEvent = async () => {
		if (!projectDisplayId || !eventDisplayId) {
			setError("イベントが指定されていません。");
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

			const permissionResponse =
				await fetchWithAuth({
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

			if (!permissionResponse.ok) {
				const errorResponse: ErrorResponse =
					await permissionResponse.json();

				setError(
					getErrorMessage(
						errorResponse.code
					)
				);

				setLoading(false);
				return;
			}

			const permissionData: ProjectPermissionResponses =
				await permissionResponse.json();

			setProjectPermissions(
				permissionData.projectPermissions ?? []
			);

			const eventResponse =
				await fetchWithAuth({
					url:
						`http://localhost:8080/api/projects/` +
						`${projectDisplayId}/events/${eventDisplayId}`,
					method: "GET",
					headers: {
						"Content-Type": "application/json",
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

			const eventData: EventResponse =
				await eventResponse.json();

			setEvent(eventData);

			const timeResponse =
				await fetchWithAuth({
					url: "http://localhost:8080/api/time/current",
					method: "GET",
					headers: {
						"Content-Type": "application/json",
					},
					nowAccessToken,
					setAccessToken,
				});

			if (timeResponse.ok) {
				const timeData: TimeResponse =
					await timeResponse.json();

				setCurrentTime(
					new Date(timeData.time)
				);
			}
		} catch {
			setError(
				"イベント情報の取得に失敗しました。"
			);
		}

		setLoading(false);
	};

	useEffect(() => {
		loadEvent();
	}, [
		projectDisplayId,
		eventDisplayId,
		user,
		accessToken,
		setUser,
		setAccessToken,
	]);

	const isEventEnded = () => {
		if (
			event === null ||
			event.endDate === null ||
			currentTime === null
		) {
			return false;
		}

		return (
			currentTime.getTime() >=
			new Date(event.endDate).getTime()
		);
	};

	const handleBack = () => {
		navigate(
			`/projects/${projectDisplayId}/calendar`
		);
	};

	const handleEventEdit = () => {
		if (
			!projectDisplayId ||
			!eventDisplayId
		) {
			return;
		}

		navigate(
			`/projects/${projectDisplayId}/events/${eventDisplayId}/edit`
		);
	};

	const getTypeLabel = (
		type: EventType
	): string => {
		return eventTypeLabels[type];
	};

	const getPriorityLabel = (
		priority: EventPriority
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
					selected="calendar"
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

	if (error && event === null) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="calendar"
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

	if (event === null) {
		return (
			<div className={styles.page}>
				<SideBar
					selected="calendar"
					projectDisplayId={
						projectDisplayId
					}
				/>

				<main className={styles.content}>
					<div className={styles.empty}>
						イベントが見つかりません。
					</div>
				</main>
			</div>
		);
	}

	const ended = isEventEnded();

	return (
		<div className={styles.page}>
			<UserIcon
				iconUrl={toResourceUrl(
					"public/icons/",
					user?.iconUrl || ""
				)}
			/>

			<SideBar
				selected="calendar"
				projectDisplayId={
					projectDisplayId
				}
			/>

			{hasViewEventCommentPermission && (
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
						commentLocation={"EVENT"}
						locationDisplayId={
							eventDisplayId || ""
						}
					/>
				</>
			)}

			<main className={styles.content}>
				<div className={styles.header}>
					<button
						type="button"
						className={
							styles.backButton
						}
						onClick={handleBack}
					>
						← カレンダー
					</button>

					<h1 className={styles.title}>
						イベント詳細
					</h1>
				</div>

				{error && (
					<div
						className={
							styles.errorMessage
						}
					>
						{error}
					</div>
				)}

				<div className={styles.eventInfo}>
					<div
						className={
							styles.eventHeader
						}
					>
						<div
							className={
								styles.eventHeaderLeft
							}
						>
							<span
								className={`${styles.type} ${
									event.type ===
									"MEETING"
										? styles.meeting
										: styles.other
								}`}
							>
								{getTypeLabel(
									event.type
								)}
							</span>

							<span
								className={`${styles.priority} ${
									styles[
										`priority${event.priority}`
									]
								}`}
							>
								{getPriorityLabel(
									event.priority
								)}
							</span>

							{ended && (
								<span
									className={
										styles.ended
									}
								>
									終了
								</span>
							)}
						</div>

						<span
							className={
								styles.displayId
							}
						>
							@{event.displayId}
						</span>
					</div>

					<h2
						className={
							styles.eventTitle
						}
					>
						{event.title}
					</h2>

					{event.content && (
						<p
							className={
								styles.eventContent
							}
						>
							{event.content}
						</p>
					)}

					<div
						className={
							styles.details
						}
					>
						<div
							className={
								styles.detail
							}
						>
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
										event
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
										event
											.creator
											.user
											.displayName
									}
								</span>
							</div>
						</div>

						<div
							className={
								styles.dateArea
							}
						>
							<div
								className={
									styles.date
								}
							>
								<span
									className={
										styles.detailLabel
									}
								>
									開始日時
								</span>

								<span>
									{event.startDate
										? new Date(
												event.startDate
											).toLocaleString(
												"ja-JP"
											)
										: "未設定"}
								</span>
							</div>

							<div
								className={
									styles.date
								}
							>
								<span
									className={
										styles.detailLabel
									}
								>
									終了日時
								</span>

								<span>
									{event.endDate
										? new Date(
												event.endDate
											).toLocaleString(
												"ja-JP"
											)
										: "未設定"}
								</span>
							</div>
						</div>

						<div
							className={
								styles.detail
							}
						>
							<span
								className={
									styles.detailLabel
								}
							>
								イベント状態
							</span>

							<span
								className={
									ended
										? styles.endedStatus
										: styles.activeStatus
								}
							>
								{ended
									? "終了"
									: "開催予定"}
							</span>
						</div>
					</div>

					{hasEditEventPermission && (
						<div
							className={
								styles.editSection
							}
						>
							<button
								type="button"
								className={
									styles.editButton
								}
								onClick={
									handleEventEdit
								}
							>
								イベントを編集
							</button>
						</div>
					)}
				</div>

				<div
					className={
						styles.createdInfo
					}
				>
					作成日時：
					{new Date(
						event.createdAt
					).toLocaleString("ja-JP")}
				</div>
			</main>
		</div>
	);
};

export default EventInfo;
