import { useEffect, useRef, useState } from "react";
import { useParams, useSearchParams } from "react-router-dom";

import { useUser } from "../../contexts/UserContext";
import { useAccessToken } from "../../contexts/AccessTokenContext";

import { getAccessToken } from "../../utils/auth";
import { fetchWithAuth } from "../../utils/fetchWithAuth";
import { getErrorMessage } from "../../utils/errorMessage";

import styles from "./Documents.module.css";
import SideBar from "../project/SideBar";
import Card from "./Card";
import DocumentViewer from "./DocumentViewer";
import UserIcon from "../user/UserIcon";
import { toResourceUrl } from "../../utils/resourceUrl";

export type DocumentResponse = {
    url: string;
    filename: string;
};

type DocumentResponses = {
    documentResponses: DocumentResponse[];
};

type ErrorResponse = {
    status: number;
    code: string;
};

const DEFAULT_PAGE = 0;
const DEFAULT_SIZE = 10;
const DEFAULT_SORT_BY = "createdAt";
const DEFAULT_DIRECTION = "DESC";

const Documents = () => {
    const { projectDisplayId } = useParams<{
        projectDisplayId: string;
    }>();

    const { user } = useUser();
    const { accessToken, setAccessToken } = useAccessToken();

    const [searchParams, setSearchParams] = useSearchParams();

    const [documents, setDocuments] = useState<DocumentResponse[]>(
        []
    );
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [hasNext, setHasNext] = useState(true);
    const [uploading, setUploading] = useState(false);
    const [deletingUrl, setDeletingUrl] = useState<string | null>(
        null
    );

    const [selectedDocument, setSelectedDocument] =
        useState<DocumentResponse | null>(null);

    const fileInputRef = useRef<HTMLInputElement | null>(null);

    const pageParam = searchParams.get("page");
    const sizeParam = searchParams.get("size");
    const sortByParam = searchParams.get("sortBy");
    const directionParam = searchParams.get("direction");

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

    useEffect(() => {
        const hasAllParams =
            pageParam !== null &&
            sizeParam !== null &&
            sortByParam !== null &&
            directionParam !== null;

        if (!hasAllParams) {
            setSearchParams({
                page: String(currentPage),
                size: String(pageSize),
                sortBy,
                direction,
            });
        }
    }, [
        pageParam,
        sizeParam,
        sortByParam,
        directionParam,
        currentPage,
        pageSize,
        sortBy,
        direction,
        setSearchParams,
    ]);

    useEffect(() => {
        const loadDocuments = async () => {
            if (!projectDisplayId) {
                setError("プロジェクトが指定されていません。");
                setLoading(false);
                return;
            }

            setLoading(true);
            setError(null);

            let nowAccessToken = accessToken;

            if (user === null) {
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
                const response = await fetchWithAuth({
                    url:
                        `http://localhost:8080/api/projects/${projectDisplayId}/documents` +
                        `?page=${currentPage}` +
                        `&size=${pageSize}` +
                        `&sortBy=${encodeURIComponent(sortBy)}` +
                        `&direction=${direction}`,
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

                const documentResponses: DocumentResponses =
                    await response.json();

                const newDocuments =
                    documentResponses.documentResponses ?? [];

                setDocuments(newDocuments);

                setHasNext(
                    newDocuments.length === pageSize
                );
            } catch {
                setError(
                    "ドキュメント情報の取得に失敗しました。"
                );
            }

            setLoading(false);
        };

        loadDocuments();
    }, [
        projectDisplayId,
        currentPage,
        pageSize,
        sortBy,
        direction,
        user,
        accessToken,
        setAccessToken,
    ]);

    const handleUploadButtonClick = () => {
        fileInputRef.current?.click();
    };

    const handleFileChange = async (
        event: React.ChangeEvent<HTMLInputElement>
    ) => {
        const file = event.target.files?.[0];

        if (!file || !projectDisplayId) {
            return;
        }

        setUploading(true);
        setError(null);

        let nowAccessToken = accessToken;

        if (user === null) {
            nowAccessToken = await getAccessToken(
                accessToken,
                setAccessToken
            );

            if (nowAccessToken === null) {
                setError("ログインしていません。");
                setUploading(false);
                return;
            }
        }

        if (nowAccessToken === null) {
            nowAccessToken = await getAccessToken(
                accessToken,
                setAccessToken
            );

            if (nowAccessToken === null) {
                setError("ログインしていません。");
                setUploading(false);
                return;
            }
        }

        try {
            const formData = new FormData();
            formData.append("documentFile", file);

            const response = await fetchWithAuth({
                url: `http://localhost:8080/api/projects/${projectDisplayId}/documents`,
                method: "POST",
                headers: {},
                body: formData,
                nowAccessToken,
                setAccessToken,
            });

            if (!response.ok) {
                const errorResponse: ErrorResponse =
                    await response.json();

                setError(
                    getErrorMessage(errorResponse.code)
                );

                setUploading(false);
                return;
            }

            const uploadedDocument: DocumentResponse =
                await response.json();

            setDocuments((prevDocuments) => [
                uploadedDocument,
                ...prevDocuments,
            ]);

            setHasNext(
                documents.length + 1 >= pageSize
            );
        } catch {
            setError(
                "ドキュメントのアップロードに失敗しました。"
            );
        }

        setUploading(false);

        if (fileInputRef.current) {
            fileInputRef.current.value = "";
        }
    };

    const handleDelete = async (
        document: DocumentResponse
    ) => {
        if (!projectDisplayId) {
            return;
        }

        const confirmed = window.confirm(
            `「${document.filename}」を削除しますか？`
        );

        if (!confirmed) {
            return;
        }

        setDeletingUrl(document.url);
        setError(null);

        let nowAccessToken = accessToken;

        if (user === null) {
            nowAccessToken = await getAccessToken(
                accessToken,
                setAccessToken
            );

            if (nowAccessToken === null) {
                setError("ログインしていません。");
                setDeletingUrl(null);
                return;
            }
        }

        if (nowAccessToken === null) {
            nowAccessToken = await getAccessToken(
                accessToken,
                setAccessToken
            );

            if (nowAccessToken === null) {
                setError("ログインしていません。");
                setDeletingUrl(null);
                return;
            }
        }

        try {
            const response = await fetchWithAuth({
                url:
                    `http://localhost:8080/api/projects/${projectDisplayId}/documents` +
                    `?url=${encodeURIComponent(document.url)}`,
                method: "DELETE",
                headers: {},
                nowAccessToken,
                setAccessToken,
            });

            if (!response.ok) {
                const errorResponse: ErrorResponse =
                    await response.json();

                setError(
                    getErrorMessage(errorResponse.code)
                );

                setDeletingUrl(null);
                return;
            }

            setDocuments((prevDocuments) =>
                prevDocuments.filter(
                    (item) => item.url !== document.url
                )
            );

            if (
                selectedDocument &&
                selectedDocument.url === document.url
            ) {
                setSelectedDocument(null);
            }
        } catch {
            setError(
                "ドキュメントの削除に失敗しました。"
            );
        }

        setDeletingUrl(null);
    };

    const handleDocumentClick = (
        document: DocumentResponse
    ) => {
        setSelectedDocument(document);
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
        });
    };

    if (loading) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="document"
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

    if (error && documents.length === 0) {
        return (
            <div className={styles.page}>
                <SideBar
                    selected="document"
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
                selected="document"
                projectDisplayId={projectDisplayId}
            />

            <main className={styles.content}>
                <div className={styles.header}>
                    <h1 className={styles.title}>
                        ドキュメント
                    </h1>

                    <div className={styles.uploadArea}>
                        <input
                            ref={fileInputRef}
                            type="file"
                            className={styles.fileInput}
                            onChange={handleFileChange}
                        />

                        <button
                            className={styles.uploadButton}
                            onClick={handleUploadButtonClick}
                            disabled={uploading}
                        >
                            {uploading
                                ? "アップロード中..."
                                : "ドキュメントをアップロード"}
                        </button>
                    </div>
                </div>

                {error && (
                    <div className={styles.errorMessage}>
                        {error}
                    </div>
                )}

                {documents.length === 0 ? (
                    <div className={styles.empty}>
                        ドキュメントがありません。
                    </div>
                ) : (
                    <>
                        <div className={styles.documentList}>
                            {documents.map((document) => (
                                <Card
                                    key={document.url}
                                    document={document}
                                    deleting={
                                        deletingUrl ===
                                        document.url
                                    }
                                    onClick={
                                        handleDocumentClick
                                    }
                                    onDelete={handleDelete}
                                />
                            ))}
                        </div>

                        <div className={styles.pagination}>
                            <button
                                className={styles.pageButton}
                                onClick={handlePrevious}
                                disabled={currentPage <= 0}
                            >
                                Previous
                            </button>

                            <span className={styles.pageNumber}>
                                {currentPage + 1}
                            </span>

                            <button
                                className={styles.pageButton}
                                onClick={handleNext}
                                disabled={!hasNext}
                            >
                                Next
                            </button>
                        </div>
                    </>
                )}
            </main>

            {selectedDocument && (
                <DocumentViewer
                    documentData={selectedDocument}
                    projectDisplayId={projectDisplayId}
                    accessToken={accessToken}
                    setAccessToken={setAccessToken}
                    user={user}
                    onClose={() => setSelectedDocument(null)}
                />
            )}
        </div>
    );
};

export default Documents;