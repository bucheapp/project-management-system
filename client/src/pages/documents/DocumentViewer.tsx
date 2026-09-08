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

pdfjs.GlobalWorkerOptions.workerSrc = new URL(
    "pdfjs-dist/build/pdf.worker.min.mjs",
    import.meta.url
).toString();

type ErrorResponse = {
    status: number;
    code: string;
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
    | "unknown";

const getFileType = (
    filename: string
): FileType => {
    const extension =
        filename
            .split(".")
            .pop()
            ?.toLowerCase();

    switch (extension) {
        case "txt":
            return "txt";

        case "md":
            return "md";

        case "pdf":
            return "pdf";

        default:
            return "unknown";
    }
};

const DocumentViewer = ({
    documentData,
    accessToken,
    setAccessToken,
    user,
    onClose,
}: DocumentViewerProps) => {
    const [content, setContent] =
        useState("");

    const [pdfUrl, setPdfUrl] =
        useState<string | null>(null);

    const [numPages, setNumPages] =
        useState(0);

    const [pageNumber, setPageNumber] =
        useState(1);

    const [loading, setLoading] =
        useState(true);

    const [error, setError] =
        useState<string | null>(null);

    const fileType = getFileType(
        documentData.filename
    );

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
        const loadDocument = async () => {
            setLoading(true);
            setError(null);
            setContent("");
            setPdfUrl(null);
            setNumPages(0);
            setPageNumber(1);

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

            if (nowAccessToken === null) {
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

            if (fileType === "unknown") {
                setError(
                    "このファイル形式には対応していません。"
                );
                setLoading(false);
                return;
            }

            try {
                const response =
                    await fetchWithAuth({
                        url: toResourceUrl("private/documents/",documentData.url),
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

                    setError(errorMessage);
                    setLoading(false);
                    return;
                }

                if (
                    fileType === "txt" ||
                    fileType === "md"
                ) {
                    const text =
                        await response.text();

                    setContent(text);
                }

                if (fileType === "pdf") {
                    const blob =
                        await response.blob();

                    const url =
                        URL.createObjectURL(
                            blob
                        );

                    setPdfUrl(url);
                }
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
                URL.revokeObjectURL(pdfUrl);
            }
        };
    }, [pdfUrl]);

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
            Math.max(prev - 1, 1)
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

        if (fileType === "txt") {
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

        if (fileType === "md") {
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
                            renderTextLayer={true}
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

        return null;
    };

    return (
        <div
            className={styles.overlay}
            onClick={
                handleBackgroundClick
            }
        >
            <div
                className={styles.viewer}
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
                        onClick={onClose}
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