import {
    useEffect,
    useState,
} from "react";

import {
    Document as PdfDocument,
    Page,
    pdfjs,
} from "react-pdf";

import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";

import {
    getAccessToken,
} from "../../utils/auth";

import {
    fetchWithAuth,
} from "../../utils/fetchWithAuth";

import {
    getErrorMessage,
} from "../../utils/errorMessage";

import type {
    DocumentResponse,
} from "./Documents";

import styles from "./DocumentViewer.module.css";
import { toResourceUrl } from "../../utils/resourceUrl";
import Comment from "../comment/Comment";

pdfjs.GlobalWorkerOptions.workerSrc = new URL(
    "pdfjs-dist/build/pdf.worker.min.mjs",
    import.meta.url
).toString();

type ErrorResponse = {
    status: number;
    code: string;
};

type ProjectPermissionResponses = {
    projectPermissions: string[];
};

type DocumentViewerProps = {
    documentData: DocumentResponse;
    projectDisplayId: string | undefined;
    accessToken: string | null;
    setAccessToken: (
        accessToken: string | null
    ) => void;
    user: unknown;
    onClose: () => void;
};

type FileType =
    | "txt"
    | "md"
    | "pdf"
    | "json"
    | "csv"
    | "xml"
    | "html"
    | "code"
    | "image"
    | "unknown";

const codeExtensions = [
    "js",
    "jsx",
    "ts",
    "tsx",
    "java",
    "py",
    "rb",
    "go",
    "rs",
    "c",
    "h",
    "cpp",
    "hpp",
    "cs",
    "php",
    "swift",
    "kt",
    "kts",
    "scala",
    "sh",
    "bash",
    "zsh",
    "sql",
    "css",
    "scss",
    "sass",
    "less",
    "vue",
    "svelte",
    "yaml",
    "yml",
    "toml",
    "ini",
    "properties",
    "gradle",
    "dockerfile",
];

const imageExtensions = [
    "png",
    "jpg",
    "jpeg",
    "gif",
    "webp",
    "svg",
    "bmp",
    "ico",
];

const getExtension = (
    filename: string
): string => {
    const lastDotIndex =
        filename.lastIndexOf(".");

    if (
        lastDotIndex === -1 ||
        lastDotIndex === filename.length - 1
    ) {
        return "";
    }

    return filename
        .substring(lastDotIndex + 1)
        .toLowerCase();
};

const getFileType = (
    filename: string
): FileType => {
    const extension =
        getExtension(filename);

    switch (extension) {
        case "txt":
            return "txt";

        case "md":
        case "markdown":
            return "md";

        case "pdf":
            return "pdf";

        case "json":
            return "json";

        case "csv":
            return "csv";

        case "xml":
            return "xml";

        case "html":
        case "htm":
            return "html";

        default:
            if (
                codeExtensions.includes(
                    extension
                )
            ) {
                return "code";
            }

            if (
                imageExtensions.includes(
                    extension
                )
            ) {
                return "image";
            }

            return "unknown";
    }
};

const isTextContentType = (
    contentType: string
) => {
    return (
        contentType.startsWith("text/") ||
        contentType.includes("json") ||
        contentType.includes("javascript") ||
        contentType.includes("xml")
    );
};

const DocumentViewer = ({
    documentData,
    projectDisplayId,
    accessToken,
    setAccessToken,
    user,
    onClose,
}: DocumentViewerProps) => {
    const [content, setContent] =
        useState("");

    const [pdfUrl, setPdfUrl] =
        useState<string | null>(null);

    const [imageUrl, setImageUrl] =
        useState<string | null>(null);

    const [numPages, setNumPages] =
        useState(0);

    const [pageNumber, setPageNumber] =
        useState(1);

    const [loading, setLoading] =
        useState(true);

    const [error, setError] =
        useState<string | null>(null);

    const [_, setContentType] =
        useState("");

    const [canCreateDocumentComment, setCanCreateDocumentComment] =
        useState(false);

    const fileType = getFileType(
        documentData.filename
    );

    const [commentOpen, setCommentOpen] =
        useState(false);

    useEffect(() => {
        const handleKeyDown = (
            event: KeyboardEvent
        ) => {
            if (event.key === "Escape") {
                onClose();
            }
        };

        window.document.addEventListener(
            "keydown",
            handleKeyDown
        );

        return () => {
            window.document.removeEventListener(
                "keydown",
                handleKeyDown
            );
        };
    }, [onClose]);

    useEffect(() => {
        const loadPermissions = async () => {
            if (!projectDisplayId) {
                setCanCreateDocumentComment(false);
                return;
            }

            let nowAccessToken =
                accessToken;

            if (nowAccessToken === null) {
                nowAccessToken =
                    await getAccessToken(
                        accessToken,
                        setAccessToken
                    );

                if (
                    nowAccessToken === null
                ) {
                    setCanCreateDocumentComment(false);
                    return;
                }
            }

            try {
                const response =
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

                if (!response.ok) {
                    setCanCreateDocumentComment(false);
                    return;
                }

                const permissionResponse: ProjectPermissionResponses =
                    await response.json();

                const projectPermissions =
                    permissionResponse.projectPermissions ??
                    [];

                setCanCreateDocumentComment(
                    projectPermissions.includes(
                        "CREATE_DOCUMENT_COMMENT"
                    )
                );
            } catch {
                setCanCreateDocumentComment(false);
            }
        };

        loadPermissions();
    }, [
        projectDisplayId,
        accessToken,
        setAccessToken,
    ]);

    useEffect(() => {
        const loadDocument = async () => {
            setLoading(true);
            setError(null);
            setContent("");
            setPdfUrl(null);
            setImageUrl(null);
            setNumPages(0);
            setPageNumber(1);
            setContentType("");

            let nowAccessToken =
                accessToken;

            if (user === null) {
                nowAccessToken =
                    await getAccessToken(
                        accessToken,
                        setAccessToken
                    );

                if (
                    nowAccessToken === null
                ) {
                    setError(
                        "ログインしていません。"
                    );
                    setLoading(false);
                    return;
                }
            }

            if (
                nowAccessToken === null
            ) {
                nowAccessToken =
                    await getAccessToken(
                        accessToken,
                        setAccessToken
                    );

                if (
                    nowAccessToken === null
                ) {
                    setError(
                        "ログインしていません。"
                    );
                    setLoading(false);
                    return;
                }
            }

            try {
                const response =
                    await fetchWithAuth({
                        url: toResourceUrl(
                            "private/documents/",
                            documentData.url
                        ),
                        method: "GET",
                        headers: {},
                        nowAccessToken,
                        setAccessToken,
                    });

                if (!response.ok) {
                    let errorMessage =
                        "ドキュメントの取得に失敗しました。";

                    try {
                        const errorResponse: ErrorResponse =
                            await response.json();

                        errorMessage =
                            getErrorMessage(
                                errorResponse.code
                            );
                    } catch {
                    }

                    setError(
                        errorMessage
                    );
                    setLoading(false);
                    return;
                }

                const responseContentType =
                    response.headers.get(
                        "Content-Type"
                    ) ?? "";

                setContentType(
                    responseContentType
                );

                if (
                    fileType === "pdf"
                ) {
                    const blob =
                        await response.blob();

                    const url =
                        URL.createObjectURL(
                            blob
                        );

                    setPdfUrl(url);
                    setLoading(false);
                    return;
                }

                if (
                    fileType === "image"
                ) {
                    const blob =
                        await response.blob();

                    const url =
                        URL.createObjectURL(
                            blob
                        );

                    setImageUrl(url);
                    setLoading(false);
                    return;
                }

                if (
                    fileType === "html"
                ) {
                    const text =
                        await response.text();

                    setContent(text);
                    setLoading(false);
                    return;
                }

                if (
                    fileType === "txt" ||
                    fileType === "md" ||
                    fileType === "json" ||
                    fileType === "csv" ||
                    fileType === "xml" ||
                    fileType === "code"
                ) {
                    const text =
                        await response.text();

                    if (
                        fileType === "json"
                    ) {
                        try {
                            const json =
                                JSON.parse(
                                    text
                                );

                            setContent(
                                JSON.stringify(
                                    json,
                                    null,
                                    4
                                )
                            );
                        } catch {
                            setContent(
                                text
                            );
                        }
                    } else {
                        setContent(
                            text
                        );
                    }

                    setLoading(false);
                    return;
                }

                if (
                    isTextContentType(
                        responseContentType
                    )
                ) {
                    const text =
                        await response.text();

                    setContent(text);
                    setLoading(false);
                    return;
                }

                setError(
                    "このファイル形式はブラウザ内で表示できません。"
                );
            } catch {
                setError(
                    "ドキュメントの取得に失敗しました。"
                );
            }

            setLoading(false);
        };

        loadDocument();
    }, [
        documentData,
        fileType,
        accessToken,
        setAccessToken,
        user,
    ]);

    useEffect(() => {
        return () => {
            if (pdfUrl) {
                URL.revokeObjectURL(
                    pdfUrl
                );
            }

            if (imageUrl) {
                URL.revokeObjectURL(
                    imageUrl
                );
            }
        };
    }, [
        pdfUrl,
        imageUrl,
    ]);

    const handleBackgroundClick = (
        event: React.MouseEvent<HTMLDivElement>
    ) => {
        if (
            event.target ===
            event.currentTarget
        ) {
            onClose();
        }
    };

    const handlePdfLoadSuccess = ({
        numPages,
    }: {
        numPages: number;
    }) => {
        setNumPages(numPages);
        setPageNumber(1);
    };

    const handlePreviousPage = () => {
        setPageNumber((prev) =>
            Math.max(
                prev - 1,
                1
            )
        );
    };

    const handleNextPage = () => {
        setPageNumber((prev) =>
            Math.min(
                prev + 1,
                numPages
            )
        );
    };

    const renderContent = () => {
        if (loading) {
            return (
                <div
                    className={
                        styles.loading
                    }
                >
                    読み込み中...
                </div>
            );
        }

        if (error) {
            return (
                <div
                    className={
                        styles.error
                    }
                >
                    {error}
                </div>
            );
        }

        if (
            fileType === "txt"
        ) {
            return (
                <pre
                    className={
                        styles.textContent
                    }
                >
                    {content}
                </pre>
            );
        }

        if (
            fileType === "md"
        ) {
            return (
                <article
                    className={
                        styles.markdownContent
                    }
                >
                    <ReactMarkdown
                        remarkPlugins={[
                            remarkGfm,
                        ]}
                    >
                        {content}
                    </ReactMarkdown>
                </article>
            );
        }

        if (
            fileType === "json"
        ) {
            return (
                <pre
                    className={
                        styles.codeContent
                    }
                >
                    {content}
                </pre>
            );
        }

        if (
            fileType === "csv"
        ) {
            return (
                <pre
                    className={
                        styles.textContent
                    }
                >
                    {content}
                </pre>
            );
        }

        if (
            fileType === "xml"
        ) {
            return (
                <pre
                    className={
                        styles.codeContent
                    }
                >
                    {content}
                </pre>
            );
        }

        if (
            fileType === "html"
        ) {
            return (
                <pre
                    className={
                        styles.codeContent
                    }
                >
                    {content}
                </pre>
            );
        }

        if (
            fileType === "code"
        ) {
            return (
                <pre
                    className={
                        styles.codeContent
                    }
                >
                    {content}
                </pre>
            );
        }

        if (
            fileType === "image" &&
            imageUrl
        ) {
            return (
                <div
                    className={
                        styles.imageContainer
                    }
                >
                    <img
                        src={imageUrl}
                        alt={
                            documentData.filename
                        }
                        className={
                            styles.image
                        }
                    />
                </div>
            );
        }

        if (
            fileType === "pdf" &&
            pdfUrl
        ) {
            return (
                <div
                    className={
                        styles.pdfContainer
                    }
                >
                    <PdfDocument
                        file={pdfUrl}
                        onLoadSuccess={
                            handlePdfLoadSuccess
                        }
                        loading={
                            <div
                                className={
                                    styles.loading
                                }
                            >
                                PDFを読み込み中...
                            </div>
                        }
                        error={
                            <div
                                className={
                                    styles.error
                                }
                            >
                                PDFの表示に失敗しました。
                            </div>
                        }
                    >
                        <Page
                            pageNumber={
                                pageNumber
                            }
                            renderTextLayer={
                                false
                            }
                            renderAnnotationLayer={
                                true
                            }
                            width={Math.min(
                                800,
                                window.innerWidth *
                                    0.7
                            )}
                        />
                    </PdfDocument>

                    {numPages > 0 && (
                        <div
                            className={
                                styles.pdfPagination
                            }
                        >
                            <button
                                type="button"
                                className={
                                    styles.pdfPageButton
                                }
                                onClick={
                                    handlePreviousPage
                                }
                                disabled={
                                    pageNumber <=
                                    1
                                }
                            >
                                Previous
                            </button>

                            <span
                                className={
                                    styles.pdfPageNumber
                                }
                            >
                                {pageNumber} /{" "}
                                {numPages}
                            </span>

                            <button
                                type="button"
                                className={
                                    styles.pdfPageButton
                                }
                                onClick={
                                    handleNextPage
                                }
                                disabled={
                                    pageNumber >=
                                    numPages
                                }
                            >
                                Next
                            </button>
                        </div>
                    )}
                </div>
            );
        }

        return (
            <div
                className={
                    styles.error
                }
            >
                このファイル形式は
                ブラウザ内で表示できません。
            </div>
        );
    };

    return (
        <div
            className={styles.overlay}
            onClick={
                handleBackgroundClick
            }
        >
            {canCreateDocumentComment && (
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
                        open={
                            commentOpen
                        }
                        onClose={() =>
                            setCommentOpen(
                                false
                            )
                        }
                        commentLocation={
                            "DOCUMENT"
                        }
                        locationDisplayId={
                            documentData.url
                        }
                    />
                </>
            )}

            <div
                className={
                    styles.viewer
                }
            >
                <div
                    className={
                        styles.viewerHeader
                    }
                >
                    <h2
                        className={
                            styles.viewerTitle
                        }
                        title={
                            documentData.filename
                        }
                    >
                        {
                            documentData.filename
                        }
                    </h2>

                    <button
                        type="button"
                        className={
                            styles.closeButton
                        }
                        onClick={
                            onClose
                        }
                        aria-label="閉じる"
                    >
                        ×
                    </button>
                </div>

                <div
                    className={
                        styles.viewerContent
                    }
                >
                    {renderContent()}
                </div>
            </div>
        </div>
    );
};

export default DocumentViewer;
