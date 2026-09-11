import {
	useCallback,
	useEffect,
	useRef,
	useState,
} from "react";
import { useParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";
import { toResourceUrl } from "../../utils/resourceUrl";

import styles from "./Comment.module.css";

type Permission = {
	name: string;
};

type CommentUser = {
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

type CommentMember = {
	displayId: string;
	user: CommentUser;
	projectPermissions: string[];
	state: string;
	createdAt: string;
	updatedAt: string;
};

type CommentResponse = {
	displayId: string;
	location: string;
	creator: CommentMember | null;
	content: string;
	filePaths: string[];
	createdAt: string;
	updatedAt: string | null;
};

type CommentResponses = {
	comments: CommentResponse[];
};

type ProjectPermissionResponses = {
	projectPermissions: string[];
};

type ErrorResponse = {
	status: number;
	code: string;
};

type CommentProps = {
	open: boolean;
	onClose: () => void;
	commentLocation: string;
	locationDisplayId: string;
};

const PAGE_SIZE = 10;

const Comment = ({
	open,
	onClose,
	commentLocation,
	locationDisplayId,
}: CommentProps) => {
	const { projectDisplayId } = useParams<{
		projectDisplayId: string;
	}>();

	const { user } = useUser();

	const { accessToken, setAccessToken } =
		useAccessToken();

	const [comments, setComments] = useState<
		CommentResponse[]
	>([]);

	const [__, setPage] = useState(0);
	const [_, setHasMore] = useState(true);

	const [loading, setLoading] = useState(false);
	const [loadingMore, setLoadingMore] = useState(false);

	const [error, setError] = useState<string | null>(
		null
	);

	const [content, setContent] = useState("");
	const [files, setFiles] = useState<File[]>([]);

	const [editingCommentId, setEditingCommentId] =
		useState<string | null>(null);

	const [editingContent, setEditingContent] =
		useState("");

	const [deletingCommentId, setDeletingCommentId] =
		useState<string | null>(null);

	const [imageUrls, setImageUrls] = useState<
		Map<string, string>
	>(new Map());

	const [loadingFilePaths, setLoadingFilePaths] =
		useState<Set<string>>(new Set());

	const [projectPermissions, setProjectPermissions] =
		useState<string[]>([]);

	const scrollRef = useRef<HTMLDivElement | null>(
		null
	);

	const fileInputRef =
		useRef<HTMLInputElement | null>(null);

	const loadingMoreRef = useRef(false);

	const hasMoreRef = useRef(true);

	const nextPageRef = useRef(0);

	const loadedPagesRef =
		useRef<Set<number>>(new Set());

	const loadedCommentIdsRef =
		useRef<Set<string>>(new Set());

	const commentsRef =
		useRef<CommentResponse[]>([]);

	const currentCommentIdRef =
		useRef<string | null>(null);

	const imageUrlsRef =
		useRef<Map<string, string>>(
			new Map()
		);

	const loadingImagePathsRef =
		useRef<Set<string>>(
			new Set()
		);

	const sortComments = (
		items: CommentResponse[]
	) => {
		return [...items].sort(
			(a, b) =>
				new Date(a.createdAt).getTime() -
				new Date(b.createdAt).getTime()
		);
	};

	const setHasMoreValue = (
		value: boolean
	) => {
		hasMoreRef.current = value;
		setHasMore(value);
	};

	const mergeComments = (
		newComments: CommentResponse[]
	) => {
		const merged = new Map<
			string,
			CommentResponse
		>();

		commentsRef.current.forEach(
			(comment) => {
				merged.set(
					comment.displayId,
					comment
				);
			}
		);

		newComments.forEach((comment) => {
			merged.set(
				comment.displayId,
				comment
			);
		});

		const result = sortComments(
			Array.from(merged.values())
		);

		commentsRef.current = result;
		setComments(result);

		return result;
	};

	const getComments = useCallback(
		async (
			targetPage: number,
			append: boolean
		) => {
			if (!projectDisplayId) {
				return false;
			}

			if (
				append &&
				!hasMoreRef.current
			) {
				return false;
			}

			if (
				loadedPagesRef.current.has(
					targetPage
				)
			) {
				return false;
			}

			if (append) {
				setLoadingMore(true);
			} else {
				setLoading(true);
			}

			setError(null);

			const nowAccessToken =
				await getAccessToken(
					accessToken,
					setAccessToken
				);

			if (nowAccessToken === null) {
				setError(
					"ログインしていません。"
				);
				setLoading(false);
				setLoadingMore(false);
				return false;
			}

			try {
				const response =
					await fetchWithAuth({
						url:
							`http://localhost:8080/api/projects/` +
							`${projectDisplayId}/comments` +
							`?location=${commentLocation}` +
							`&locationDisplayId=${locationDisplayId}` +
							`&page=${targetPage}` +
							`&size=${PAGE_SIZE}` +
							`&sortBy=createdAt` +
							`&direction=DESC`,
						method: "GET",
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

					return false;
				}

				const responseData: CommentResponses =
					await response.json();

				const newComments =
					responseData.comments ?? [];

				loadedPagesRef.current.add(
					targetPage
				);

				if (!append) {
					const uniqueComments =
						Array.from(
							new Map(
								newComments.map(
									(comment) => [
										comment.displayId,
										comment,
									]
								)
							).values()
						);

					const sortedComments =
						sortComments(
							uniqueComments
						);

					commentsRef.current =
						sortedComments;

					setComments(
						sortedComments
					);

					loadedCommentIdsRef.current =
						new Set(
							sortedComments.map(
								(comment) =>
									comment.displayId
							)
						);
				} else {
					const uniqueNewComments =
						newComments.filter(
							(comment) =>
								!loadedCommentIdsRef.current.has(
									comment.displayId
								)
						);

					uniqueNewComments.forEach(
						(comment) => {
							loadedCommentIdsRef.current.add(
								comment.displayId
							);
						}
					);

					mergeComments(
						uniqueNewComments
					);
				}

				setPage(targetPage);

				nextPageRef.current =
					targetPage + 1;

				const more =
					newComments.length >=
					PAGE_SIZE;

				setHasMoreValue(more);

				return true;
			} catch {
				setError(
					append
						? "古いコメントの取得に失敗しました。"
						: "コメントの取得に失敗しました。"
				);

				return false;
			} finally {
				setLoading(false);
				setLoadingMore(false);
			}
		},
		[
			projectDisplayId,
			accessToken,
			setAccessToken,
			commentLocation,
			locationDisplayId,
		]
	);

	const getMyProjectPermissions =
		useCallback(async () => {
			if (!projectDisplayId) {
				return false;
			}

			const nowAccessToken =
				await getAccessToken(
					accessToken,
					setAccessToken
				);

			if (nowAccessToken === null) {
				setError(
					"ログインしていません。"
				);
				return false;
			}

			try {
				const response =
					await fetchWithAuth({
						url:
							`http://localhost:8080/api/projects/` +
							`${projectDisplayId}/members/me/permissions`,
						method: "GET",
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

					return false;
				}

				const responseData: ProjectPermissionResponses =
					await response.json();

				const permissions =
					responseData.projectPermissions ??
					[];

				setProjectPermissions(
					permissions
				);

				return true;
			} catch {
				setError(
					"プロジェクト権限の取得に失敗しました。"
				);

				return false;
			}
		}, [
			projectDisplayId,
			accessToken,
			setAccessToken,
		]);

	const createCommentPermission =
		`CREATE_${commentLocation}_COMMENT`;

	const deleteCommentPermission =
		`DELETE_${commentLocation}_COMMENT`;

	const canCreateComment =
		projectPermissions.includes(
			createCommentPermission
		);

	const canDeleteComment =
		projectPermissions.includes(
			deleteCommentPermission
		);

	const isImageFile = (
		filePath: string
	) => {
		const fileName =
			filePath
				.split("/")
				.pop() ?? filePath;

		const extension =
			fileName
				.split(".")
				.pop()
				?.toLowerCase();

		return [
			"jpg",
			"jpeg",
			"png",
			"gif",
			"webp",
			"bmp",
			"svg",
			"avif",
			"ico",
		].includes(extension ?? "");
	};

	const getFileName = (
		filePath: string
	) => {
		return (
			filePath
				.split("/")
				.pop() ?? filePath
		);
	};

	const loadImage = useCallback(
		async (filePath: string) => {
			if (
				imageUrlsRef.current.has(
					filePath
				) ||
				loadingImagePathsRef.current.has(
					filePath
				)
			) {
				return;
			}

			loadingImagePathsRef.current.add(
				filePath
			);

			setLoadingFilePaths(
				(previous) => {
					const next = new Set(
						previous
					);
					next.add(filePath);
					return next;
				}
			);

			const nowAccessToken =
				await getAccessToken(
					accessToken,
					setAccessToken
				);

			if (nowAccessToken === null) {
				loadingImagePathsRef.current.delete(
					filePath
				);

				setLoadingFilePaths(
					(previous) => {
						const next = new Set(
							previous
						);

						next.delete(filePath);

						return next;
					}
				);

				setError(
					"ログインしていません。"
				);

				return;
			}

			try {
				const response =
					await fetchWithAuth({
						url: toResourceUrl(
							"private/files/",
							filePath
						),
						method: "GET",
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

				const blob =
					await response.blob();

				const blobUrl =
					URL.createObjectURL(blob);

				imageUrlsRef.current.set(
					filePath,
					blobUrl
				);

				setImageUrls(
					new Map(
						imageUrlsRef.current
					)
				);
			} catch {
				setError(
					"画像の取得に失敗しました。"
				);
			} finally {
				loadingImagePathsRef.current.delete(
					filePath
				);

				setLoadingFilePaths(
					(previous) => {
						const next = new Set(
							previous
						);

						next.delete(filePath);

						return next;
					}
				);
			}
		},
		[
			accessToken,
			setAccessToken,
		]
	);

	const handleFileDownload = async (
		filePath: string
	) => {
		const nowAccessToken =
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

		setLoadingFilePaths(
			(previous) => {
				const next = new Set(
					previous
				);

				next.add(filePath);

				return next;
			}
		);

		try {
			const response =
				await fetchWithAuth({
					url: toResourceUrl(
						"private/files/",
						filePath
					),
					method: "GET",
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

			const blob =
				await response.blob();

			const blobUrl =
				URL.createObjectURL(blob);

			const anchor =
				document.createElement("a");

			anchor.href = blobUrl;
			anchor.download =
				getFileName(filePath);

			document.body.appendChild(
				anchor
			);

			anchor.click();

			anchor.remove();

			URL.revokeObjectURL(
				blobUrl
			);
		} catch {
			setError(
				"ファイルのダウンロードに失敗しました。"
			);
		} finally {
			setLoadingFilePaths(
				(previous) => {
					const next = new Set(
						previous
					);

					next.delete(filePath);

					return next;
				}
			);
		}
	};

	useEffect(() => {
		if (
			!open ||
			!projectDisplayId
		) {
			return;
		}

		let cancelled = false;

		commentsRef.current = [];
		loadedPagesRef.current.clear();
		loadedCommentIdsRef.current.clear();

		nextPageRef.current = 0;
		currentCommentIdRef.current =
			null;

		loadingMoreRef.current = false;

		hasMoreRef.current = true;

		setProjectPermissions([]);
		setComments([]);
		setPage(0);
		setHasMore(true);
		setError(null);
		setLoading(true);
		setLoadingMore(false);

		const loadInitialData =
			async () => {
				await Promise.all([
					getMyProjectPermissions(),
					getComments(0, false),
				]);

				if (cancelled) {
					return;
				}

				requestAnimationFrame(
					() => {
						if (
							cancelled
						) {
							return;
						}

						const element =
							scrollRef.current;

						if (!element) {
							return;
						}

						element.scrollTop =
							element.scrollHeight;
					}
				);
			};

		void loadInitialData();

		return () => {
			cancelled = true;
			loadingMoreRef.current =
				false;
		};
	}, [
		open,
		projectDisplayId,
		getComments,
		getMyProjectPermissions,
	]);

	useEffect(() => {
		if (!open) {
			return;
		}

		const imagePaths =
			comments.flatMap(
				(comment) =>
					(comment.filePaths ?? []).filter(
						isImageFile
					)
			);

		imagePaths.forEach(
			(filePath) => {
				void loadImage(filePath);
			}
		);
	}, [
		open,
		comments,
		loadImage,
	]);

	useEffect(() => {
		return () => {
			imageUrlsRef.current.forEach(
				(url) => {
					URL.revokeObjectURL(url);
				}
			);

			imageUrlsRef.current.clear();
		};
	}, []);

	const loadMoreComments =
		async () => {
			const element =
				scrollRef.current;

			if (!element) {
				return;
			}

			if (
				loadingMoreRef.current ||
				loadingMore ||
				!hasMoreRef.current
			) {
				return;
			}

			loadingMoreRef.current = true;

			const targetPage =
				nextPageRef.current;

			if (
				loadedPagesRef.current.has(
					targetPage
				)
			) {
				nextPageRef.current =
					targetPage + 1;

				loadingMoreRef.current =
					false;

				return;
			}

			const firstVisibleComment =
				commentsRef.current.find(
					(comment) => {
						const commentElement =
							element.querySelector<HTMLElement>(
								`[data-comment-id="${comment.displayId}"]`
							);

						if (!commentElement) {
							return false;
						}

						const elementRect =
							element.getBoundingClientRect();

						const commentRect =
							commentElement.getBoundingClientRect();

						return (
							commentRect.bottom >
							elementRect.top
						);
					}
				);

			const anchorId =
				firstVisibleComment?.displayId ??
				null;

			const anchorElement =
				anchorId
					? element.querySelector<HTMLElement>(
						`[data-comment-id="${anchorId}"]`
					)
					: null;

			const beforeTop =
				anchorElement
					? anchorElement.getBoundingClientRect()
						.top
					: null;

			const result =
				await getComments(
					targetPage,
					true
				);

			if (!result) {
				loadingMoreRef.current =
					false;
				return;
			}

			requestAnimationFrame(
				() => {
					const currentElement =
						scrollRef.current;

					if (!currentElement) {
						loadingMoreRef.current =
							false;
						return;
					}

					if (
						anchorId !== null &&
						beforeTop !== null
					) {
						const newAnchorElement =
							currentElement.querySelector<HTMLElement>(
								`[data-comment-id="${anchorId}"]`
							);

						if (
							newAnchorElement
						) {
							const afterTop =
								newAnchorElement.getBoundingClientRect()
									.top;

							const difference =
								afterTop -
								beforeTop;

							currentElement.scrollTop +=
								difference;
						}
					}

					loadingMoreRef.current =
						false;
				}
			);
		};

	const handleScroll = () => {
		const element =
			scrollRef.current;

		if (!element) {
			return;
		}

		if (
			element.scrollTop <= 40 &&
			!loadingMoreRef.current &&
			!loadingMore &&
			hasMoreRef.current
		) {
			void loadMoreComments();
		}
	};

	const handleFileChange = (
		event: React.ChangeEvent<HTMLInputElement>
	) => {
		const selectedFiles =
			event.target.files
				? Array.from(
					event.target.files
				)
				: [];

		setFiles(selectedFiles);
	};

	const handleCreate =
		async () => {
			if (!projectDisplayId) {
				return;
			}

			if (!canCreateComment) {
				setError(
					"コメントを投稿する権限がありません。"
				);
				return;
			}

			if (
				!content.trim() &&
				files.length === 0
			) {
				return;
			}

			const nowAccessToken =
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

			const formData =
				new FormData();

			formData.append(
				"location",
				commentLocation
			);

			formData.append(
				"locationDisplayId",
				locationDisplayId
			);

			formData.append(
				"content",
				content
			);

			files.forEach((file) => {
				formData.append(
					"commentFiles",
					file
				);
			});

			try {
				const response =
					await fetchWithAuth({
						url:
							`http://localhost:8080/api/projects/` +
							`${projectDisplayId}/comments`,
						method: "POST",
						body: formData,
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

				const newComment: CommentResponse =
					await response.json();

				mergeComments([
					newComment,
				]);

				loadedCommentIdsRef.current.add(
					newComment.displayId
				);

				currentCommentIdRef.current =
					newComment.displayId;

				setContent("");
				setFiles([]);

				if (
					fileInputRef.current
				) {
					fileInputRef.current.value =
						"";
				}

				requestAnimationFrame(
					() => {
						const element =
							scrollRef.current;

						if (element) {
							element.scrollTop =
								element.scrollHeight;
						}
					}
				);
			} catch {
				setError(
					"コメントの投稿に失敗しました。"
				);
			}
		};

	const handleUpdate = async (
		commentDisplayId: string
	) => {
		if (!projectDisplayId) {
			return;
		}

		const comment =
			commentsRef.current.find(
				(item) =>
					item.displayId ===
					commentDisplayId
			);

		if (!comment) {
			return;
		}

		if (!isMyComment(comment)) {
			setError(
				"自分のコメントのみ編集できます。"
			);
			return;
		}

		const nowAccessToken =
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

		try {
			const response =
				await fetchWithAuth({
					url:
						`http://localhost:8080/api/projects/` +
						`${projectDisplayId}/comments/` +
						`${commentDisplayId}`,
					method: "PUT",
					headers: {
						"Content-Type":
							"application/json",
					},
					body: JSON.stringify({
						content:
							editingContent,
					}),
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

			setComments(
				(previous) => {
					const updated =
						previous.map(
							(comment) =>
								comment.displayId ===
									commentDisplayId
									? {
										...comment,
										content:
											editingContent,
										updatedAt:
											new Date().toISOString(),
									}
									: comment
						);

					commentsRef.current =
						updated;

					return updated;
				}
			);

			setEditingCommentId(null);
			setEditingContent("");
		} catch {
			setError(
				"コメントの更新に失敗しました。"
			);
		}
	};

	const handleDelete = async (
		commentDisplayId: string
	) => {
		if (!projectDisplayId) {
			return;
		}

		if (
			deletingCommentId !== null
		) {
			return;
		}

		const comment =
			commentsRef.current.find(
				(item) =>
					item.displayId ===
					commentDisplayId
			);

		if (!comment) {
			return;
		}

		const mine =
			isMyComment(comment);

		if (
			!mine &&
			!canDeleteComment
		) {
			setError(
				"コメントを削除する権限がありません。"
			);
			return;
		}

		setDeletingCommentId(
			commentDisplayId
		);

		const nowAccessToken =
			await getAccessToken(
				accessToken,
				setAccessToken
			);

		if (nowAccessToken === null) {
			setError(
				"ログインしていません。"
			);
			setDeletingCommentId(null);
			return;
		}

		try {
			const response =
				await fetchWithAuth({
					url:
						`http://localhost:8080/api/projects/` +
						`${projectDisplayId}/comments/` +
						`${commentDisplayId}`,
					method: "DELETE",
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

			setComments(
				(previous) => {
					const updated =
						previous.filter(
							(comment) =>
								comment.displayId !==
								commentDisplayId
						);

					commentsRef.current =
						updated;

					if (
						currentCommentIdRef.current ===
						commentDisplayId
					) {
						const deletedIndex =
							previous.findIndex(
								(comment) =>
									comment.displayId ===
									commentDisplayId
							);

						const previousComment =
							previous[
							deletedIndex -
							1
							];

						currentCommentIdRef.current =
							previousComment?.displayId ??
							null;
					}

					return updated;
				}
			);

			loadedCommentIdsRef.current.delete(
				commentDisplayId
			);
		} catch {
			setError(
				"コメントの削除に失敗しました。"
			);
		} finally {
			setDeletingCommentId(null);
		}
	};

	const isMyComment = (
		comment: CommentResponse
	) => {
		if (!user) {
			return false;
		}

		return (
			comment.creator?.user
				?.displayId ===
			user.displayId
		);
	};

	const formatDate = (
		dateString: string
	) => {
		const date = new Date(
			dateString
		);

		return date.toLocaleString(
			"ja-JP",
			{
				year: "numeric",
				month: "2-digit",
				day: "2-digit",
				hour: "2-digit",
				minute: "2-digit",
			}
		);
	};

	if (!open) {
		return null;
	}

	return (
		<div className={styles.overlay}>
			<div className={styles.panel}>
				<div className={styles.header}>
					<h2 className={styles.title}>
						コメント
					</h2>

					<button
						type="button"
						className={
							styles.closeButton
						}
						onClick={onClose}
						aria-label="コメントを閉じる"
					>
						×
					</button>
				</div>

				<div
					ref={scrollRef}
					className={
						styles.commentList
					}
					onScroll={handleScroll}
				>
					{loadingMore && (
						<div
							className={
								styles.loadingMore
							}
						>
							古いコメントを読み込み中...
						</div>
					)}

					{loading && (
						<div
							className={
								styles.message
							}
						>
							読み込み中...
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

					{!loading &&
						comments.length ===
						0 && (
							<div
								className={
									styles.message
								}
							>
								コメントはありません。
							</div>
						)}

					{comments.map(
						(comment) => {
							const mine =
								isMyComment(
									comment
								);

							const creatorUser =
								comment.creator
									?.user;

							return (
								<div
									key={
										comment.displayId
									}
									data-comment-id={
										comment.displayId
									}
									className={
										styles.commentCard
									}
								>
									<div
										className={
											styles.commentHeader
										}
									>
										<img
											className={
												styles.icon
											}
											src={toResourceUrl(
												"public/icons/",
												creatorUser?.iconUrl || ""
											)}
											alt={
												creatorUser?.name
													? `${creatorUser.name}のアイコン`
													: "ユーザーアイコン"
											}
										/>

										<div
											className={
												styles.userInfo
											}
										>
											<span
												className={
													styles.userName
												}
											>
												{creatorUser
													?.name ??
													"名前未設定"}
											</span>

											<span
												className={
													styles.displayName
												}
											>
												@
												{creatorUser
													?.displayName ??
													"displayName未設定"}
											</span>
										</div>

										<span
											className={
												styles.date
											}
										>
											{formatDate(
												comment.createdAt
											)}
										</span>

										{comment.updatedAt !==
											null && (
											<span
												className={
													styles.edited
												}
											>
												編集済み
											</span>
										)}
									</div>

									{editingCommentId ===
										comment.displayId ? (
										<div
											className={
												styles.editArea
											}
										>
											<textarea
												className={
													styles.textarea
												}
												value={
													editingContent
												}
												onChange={(
													event
												) =>
													setEditingContent(
														event
															.target
															.value
													)
												}
											/>

											<div
												className={
													styles.editActions
												}
											>
												<button
													type="button"
													className={
														styles.cancelButton
													}
													onClick={() => {
														setEditingCommentId(
															null
														);
														setEditingContent(
															""
														);
													}}
												>
													キャンセル
												</button>

												<button
													type="button"
													className={
														styles.saveButton
													}
													onClick={() =>
														handleUpdate(
															comment.displayId
														)
													}
												>
													保存
												</button>
											</div>
										</div>
									) : (
										<p
											className={
												styles.commentContent
											}
										>
											{
												comment.content
											}
										</p>
									)}

									{comment.filePaths
										?.length >
										0 && (
											<div
												className={
													styles.files
												}
											>
												{comment.filePaths.map(
													(
														filePath
													) => {
														const fileName =
															getFileName(
																filePath
															);

														const imageUrl =
															imageUrls.get(
																filePath
															);

														const isImage =
															isImageFile(
																filePath
															);

														const isLoading =
															loadingFilePaths.has(
																filePath
															);

														if (
															isImage
														) {
															return (
																<div
																	key={
																		filePath
																	}
																	className={
																		styles.imageFile
																	}
																>
																	{isLoading &&
																		!imageUrl && (
																			<div
																				className={
																					styles.imageLoading
																				}
																			>
																				画像を読み込み中...
																			</div>
																		)}

																	{imageUrl && (
																		<button
																			type="button"
																			className={
																				styles.imageButton
																			}
																			onClick={() =>
																				handleFileDownload(
																					filePath
																				)
																			}
																			disabled={
																				isLoading
																			}
																		>
																			<img
																				src={
																					imageUrl
																				}
																				alt={
																					fileName
																				}
																				className={
																					styles.commentImage
																				}
																			/>
																		</button>
																	)}

																	<button
																		type="button"
																		className={
																			styles.fileName
																		}
																		onClick={() =>
																			handleFileDownload(
																				filePath
																			)
																		}
																		disabled={
																			isLoading
																		}
																	>
																		{isLoading
																			? "ダウンロード中..."
																			: fileName}
																	</button>
																</div>
															);
														}

														return (
															<button
																key={
																	filePath
																}
																type="button"
																className={
																	styles.file
																}
																onClick={() =>
																	handleFileDownload(
																		filePath
																	)
																}
																disabled={
																	isLoading
																}
															>
																{isLoading
																	? "ダウンロード中..."
																	: fileName}
															</button>
														);
													}
												)}
											</div>
										)}

									{(mine ||
										canDeleteComment) &&
										editingCommentId !==
										comment.displayId && (
											<div
												className={
													styles.actions
												}
											>
												{mine && (
													<button
														type="button"
														onClick={() => {
															setEditingCommentId(
																comment.displayId
															);

															setEditingContent(
																comment.content
															);
														}}
													>
														編集
													</button>
												)}

												{(mine ||
													canDeleteComment) && (
													<button
														type="button"
														onClick={() =>
															handleDelete(
																comment.displayId
															)
														}
														disabled={
															deletingCommentId ===
															comment.displayId
														}
													>
														{deletingCommentId ===
														comment.displayId
															? "削除中..."
															: "削除"}
													</button>
												)}
											</div>
										)}
								</div>
							);
						}
					)}
				</div>

				{canCreateComment && (
					<div className={styles.form}>
						<textarea
							className={
								styles.textarea
							}
							value={content}
							onChange={(event) =>
								setContent(
									event.target.value
								)
							}
							placeholder="コメントを入力..."
						/>

						{files.length > 0 && (
							<div
								className={
									styles.selectedFiles
								}
							>
								{files.map(
									(file) => (
										<span
											key={`${file.name}-${file.size}`}
											className={
												styles.selectedFile
											}
										>
											{
												file.name
											}
										</span>
									)
								)}
							</div>
						)}

						<div
							className={
								styles.formBottom
							}
						>
							<input
								ref={
									fileInputRef
								}
								type="file"
								multiple
								className={
									styles.fileInput
								}
								onChange={
									handleFileChange
								}
							/>

							<button
								type="button"
								className={
									styles.fileButton
								}
								onClick={() =>
									fileInputRef.current?.click()
								}
							>
								ファイル
							</button>

							<button
								type="button"
								className={
									styles.postButton
								}
								onClick={
									handleCreate
								}
								disabled={
									!content.trim() &&
									files.length ===
									0
								}
							>
								投稿
							</button>
						</div>
					</div>
				)}
			</div>
		</div>
	);
};

export default Comment;
