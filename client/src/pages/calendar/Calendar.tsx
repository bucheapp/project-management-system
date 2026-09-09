import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./Calendar.module.css";
import SideBar from "../project/SideBar";
import { toResourceUrl } from "../../utils/resourceUrl";
import UserIcon from "../user/UserIcon";

export type EventPriority =
	| "LOW"
	| "MEDIUM"
	| "HIGH"
	| "URGENT";

export type EventType =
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
};

export type EventResponse = {
	displayId: string;
	title: string;
	content: string;
	creator: MemberResponse;
	progress?: string;
	type: EventType;
	priority: EventPriority;
	startDate: string;
	endDate: string;
	project: ProjectResponse;
	createdAt: string;
	updatedAt: string;
};

type EventResponses = {
	events: EventResponse[];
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

const Calendar = () => {
	const navigate = useNavigate();

	const { projectDisplayId } = useParams<{
		projectDisplayId: string;
	}>();

	const { user, setUser } = useUser();
	const { accessToken, setAccessToken } = useAccessToken();

	const [currentDate, setCurrentDate] = useState<Date | null>(
		null
	);

	const [events, setEvents] = useState<EventResponse[]>([]);

	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<string | null>(null);

	const [currentTime, setCurrentTime] =
		useState<string | null>(null);

	const [projectPermissions, setProjectPermissions] =
		useState<string[]>([]);

	useEffect(() => {
		const loadCurrentTime = async () => {
			if (!projectDisplayId) {
				setError("プロジェクトが指定されていません。");
				setLoading(false);
				return;
			}

			setLoading(true);
			setError(null);

			let nowAccessToken = accessToken;

			if (
				user === null ||
				nowAccessToken === null
			) {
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

				const response = await fetchWithAuth({
					url: "http://localhost:8080/api/time/current",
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

				const timeResponse: TimeResponse =
					await response.json();

				const date = new Date(
					timeResponse.time
				);

				if (isNaN(date.getTime())) {
					setError(
						"現在時刻の取得に失敗しました。"
					);
					setLoading(false);
					return;
				}

				setCurrentTime(timeResponse.time);

				setCurrentDate(
					new Date(
						date.getFullYear(),
						date.getMonth(),
						1
					)
				);
			} catch {
				setError(
					"現在時刻の取得に失敗しました。"
				);
			}

			setLoading(false);
		};

		loadCurrentTime();
	}, [
		projectDisplayId,
		user,
		accessToken,
		setAccessToken,
		setUser,
	]);

	useEffect(() => {
		const loadEvents = async () => {
			if (
				!projectDisplayId ||
				currentDate === null
			) {
				return;
			}

			setError(null);

			let nowAccessToken = accessToken;

			if (
				user === null ||
				nowAccessToken === null
			) {
				nowAccessToken = await getAccessToken(
					accessToken,
					setAccessToken
				);

				if (nowAccessToken === null) {
					setError("ログインしていません。");
					return;
				}
			}

			const year = currentDate.getFullYear();

			const month =
				currentDate.getMonth() + 1;

			try {
				const response = await fetchWithAuth({
					url:
						`http://localhost:8080/api/projects/${projectDisplayId}/events` +
						`?year=${year}` +
						`&month=${month}`,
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
					return;
				}

				const eventResponses: EventResponses =
					await response.json();

				setEvents(
					eventResponses.events ?? []
				);
			} catch {
				setError(
					"イベント情報の取得に失敗しました。"
				);
			}
		};

		loadEvents();
	}, [
		projectDisplayId,
		currentDate,
		user,
		accessToken,
		setAccessToken,
	]);

	const calendarDays = useMemo(() => {
		if (currentDate === null) {
			return [];
		}

		const year = currentDate.getFullYear();
		const month = currentDate.getMonth();

		const firstDay = new Date(
			year,
			month,
			1
		);

		const lastDay = new Date(
			year,
			month + 1,
			0
		);

		const firstWeekday = firstDay.getDay();
		const daysInMonth = lastDay.getDate();

		const days: Array<{
			date: Date;
			day: number;
			isCurrentMonth: boolean;
		}> = [];

		for (
			let i = firstWeekday - 1;
			i >= 0;
			i--
		) {
			const date = new Date(
				year,
				month,
				-i
			);

			days.push({
				date,
				day: date.getDate(),
				isCurrentMonth: false,
			});
		}

		for (
			let day = 1;
			day <= daysInMonth;
			day++
		) {
			const date = new Date(
				year,
				month,
				day
			);

			days.push({
				date,
				day,
				isCurrentMonth: true,
			});
		}

		const remainingDays =
			7 - (days.length % 7);

		if (remainingDays < 7) {
			for (
				let i = 1;
				i <= remainingDays;
				i++
			) {
				const date = new Date(
					year,
					month + 1,
					i
				);

				days.push({
					date,
					day: date.getDate(),
					isCurrentMonth: false,
				});
			}
		}

		return days;
	}, [currentDate]);

	const goToPreviousMonth = () => {
		if (currentDate === null) {
			return;
		}

		setCurrentDate(
			new Date(
				currentDate.getFullYear(),
				currentDate.getMonth() - 1,
				1
			)
		);
	};

	const goToNextMonth = () => {
		if (currentDate === null) {
			return;
		}

		setCurrentDate(
			new Date(
				currentDate.getFullYear(),
				currentDate.getMonth() + 1,
				1
			)
		);
	};

	const goToCurrentMonth = () => {
		if (currentTime === null) {
			return;
		}

		const date = new Date(currentTime);

		if (isNaN(date.getTime())) {
			return;
		}

		setCurrentDate(
			new Date(
				date.getFullYear(),
				date.getMonth(),
				1
			)
		);
	};

	const handleCreateButtonClick = () => {
		if (!projectDisplayId) {
			return;
		}

		if (!projectPermissions.includes("CREATE_EVENT")) {
			return;
		}

		navigate(
			`/projects/${projectDisplayId}/events/new`
		);
	};

	const handleEventClick = (
		event: EventResponse
	) => {
		if (!projectDisplayId) {
			return;
		}

		navigate(
			`/projects/${projectDisplayId}/events/${event.displayId}`
		);
	};

	const getDateKey = (date: Date) => {
		const year = date.getFullYear();

		const month = String(
			date.getMonth() + 1
		).padStart(2, "0");

		const day = String(
			date.getDate()
		).padStart(2, "0");

		return `${year}-${month}-${day}`;
	};

	const getEventsForDate = (date: Date) => {
		const dateStart = new Date(
			date.getFullYear(),
			date.getMonth(),
			date.getDate(),
			0,
			0,
			0,
			0
		);

		const dateEnd = new Date(
			date.getFullYear(),
			date.getMonth(),
			date.getDate(),
			23,
			59,
			59,
			999
		);

		return events
			.filter((event) => {
				const startDate = new Date(
					event.startDate
				);

				const endDate = new Date(
					event.endDate
				);

				if (
					isNaN(startDate.getTime()) ||
					isNaN(endDate.getTime())
				) {
					return false;
				}

				return (
					startDate <= dateEnd &&
					endDate >= dateStart
				);
			})
			.sort((a, b) => {
				return (
					new Date(
						a.startDate
					).getTime() -
					new Date(
						b.startDate
					).getTime()
				);
			});
	};

	const formatEventTime = (
		event: EventResponse
	) => {
		const startDate = new Date(
			event.startDate
		);

		const endDate = new Date(
			event.endDate
		);

		if (
			isNaN(startDate.getTime()) ||
			isNaN(endDate.getTime())
		) {
			return "";
		}

		const startTime =
			startDate.toLocaleTimeString(
				"ja-JP",
				{
					hour: "2-digit",
					minute: "2-digit",
					hour12: false,
				}
			);

		const endTime =
			endDate.toLocaleTimeString(
				"ja-JP",
				{
					hour: "2-digit",
					minute: "2-digit",
					hour12: false,
				}
			);

		return `${startTime} - ${endTime}`;
	};

	const isToday = (date: Date) => {
		if (currentTime === null) {
			return false;
		}

		const today = new Date(
			currentTime
		);

		return (
			date.getFullYear() ===
			today.getFullYear() &&
			date.getMonth() ===
			today.getMonth() &&
			date.getDate() ===
			today.getDate()
		);
	};

	const getEventTypeClass = (
		type: EventType
	) => {
		return styles[
			`eventType${type}`
		];
	};

	const getPriorityClass = (
		priority: EventPriority
	) => {
		return styles[
			`priority${priority}`
		];
	};

	const canCreateEvent =
		projectPermissions.includes("CREATE_EVENT");

	if (loading || currentDate === null) {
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

	if (error) {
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

			<main className={styles.content}>
				<div className={styles.header}>
					{canCreateEvent && (
						<button
							type="button"
							className={
								styles.createButton
							}
							onClick={
								handleCreateButtonClick
							}
						>
							イベントを作成
						</button>
					)}

					<div
						className={
							styles.calendarHeader
						}
					>
						<button
							type="button"
							className={
								styles.navigationButton
							}
							onClick={
								goToPreviousMonth
							}
							aria-label="前の月"
						>
							‹
						</button>

						<div
							className={
								styles.monthArea
							}
						>
							<h1
								className={
									styles.monthTitle
								}
							>
								{
									currentDate.getFullYear()
								}
								年{" "}
								{
									currentDate.getMonth() +
									1
								}
								月
							</h1>

							<button
								type="button"
								className={
									styles.todayButton
								}
								onClick={
									goToCurrentMonth
								}
							>
								今月
							</button>
						</div>

						<button
							type="button"
							className={
								styles.navigationButton
							}
							onClick={
								goToNextMonth
							}
							aria-label="次の月"
						>
							›
						</button>
					</div>
				</div>

				<div className={styles.calendar}>
					<div
						className={
							styles.weekHeader
						}
					>
						<div
							className={
								styles.sunday
							}
						>
							日
						</div>

						<div>月</div>
						<div>火</div>
						<div>水</div>
						<div>木</div>
						<div>金</div>

						<div
							className={
								styles.saturday
							}
						>
							土
						</div>
					</div>

					<div className={styles.calendarGrid}>
						{calendarDays.map(
							(calendarDay) => {
								const dateKey =
									getDateKey(
										calendarDay.date
									);

								const dayEvents =
									getEventsForDate(
										calendarDay.date
									);

								const weekday =
									calendarDay.date.getDay();

								return (
									<div
										key={dateKey}
										className={`${styles.dayCell} ${!calendarDay.isCurrentMonth
												? styles.otherMonth
												: ""
											} ${isToday(
												calendarDay.date
											)
												? styles.today
												: ""
											}`}
									>
										<div
											className={`${styles.dayNumber} ${weekday ===
													0
													? styles.sundayText
													: ""
												} ${weekday ===
													6
													? styles.saturdayText
													: ""
												}`}
										>
											{
												calendarDay.day
											}
										</div>

										<div
											className={
												styles.eventList
											}
										>
											{dayEvents.map(
												(
													event
												) => (
													<button
														key={
															event.displayId
														}
														type="button"
														className={`${styles.event} ${getPriorityClass(
															event.priority
														)}`}
														onClick={() =>
															handleEventClick(
																event
															)
														}
													>
														<div
															className={
																styles.eventTop
															}
														>
															<span
																className={`${styles.eventType} ${getEventTypeClass(
																	event.type
																)}`}
															>
																{
																	eventTypeLabels[
																	event
																		.type
																	]
																}
															</span>
														</div>

														<div
															className={
																styles.eventTitle
															}
														>
															{
																event.title
															}
														</div>

														<div
															className={
																styles.eventTime
															}
														>
															{
																formatEventTime(
																	event
																)
															}
														</div>
													</button>
												)
											)}
										</div>
									</div>
								);
							}
						)}
					</div>
				</div>

				<div className={styles.legend}>
					<div className={styles.legendTitle}>
						イベント種別
					</div>

					<div className={styles.legendItems}>
						{(
							Object.entries(
								eventTypeLabels
							) as [
								EventType,
								string
							][]
						).map(
							([
								type,
								label,
							]) => (
								<div
									key={type}
									className={
										styles.legendItem
									}
								>
									<span
										className={`${styles.legendMark} ${getEventTypeClass(
											type
										)}`}
									/>

									<span>
										{label}
									</span>
								</div>
							)
						)}
					</div>
				</div>
			</main>
		</div>
	);
};

export default Calendar;
