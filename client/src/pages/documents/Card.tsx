import styles from "./Documents.module.css";
import type { DocumentResponse } from "./Documents";

type CardProps = {
    document: DocumentResponse;
    deleting: boolean;
    onClick: (document: DocumentResponse) => void;
    onDelete?: (document: DocumentResponse) => void;
};

const Card = ({
    document,
    deleting,
    onClick,
    onDelete,
}: CardProps) => {
    const handleCardClick = () => {
        if (deleting) {
            return;
        }

        onClick(document);
    };

    const handleDeleteClick = (
        event: React.MouseEvent<HTMLButtonElement>
    ) => {
        event.stopPropagation();

        if (deleting || !onDelete) {
            return;
        }

        onDelete(document);
    };

    return (
        <div
            className={styles.document}
            onClick={handleCardClick}
            role="button"
            tabIndex={0}
            onKeyDown={(event) => {
                if (
                    event.key === "Enter" ||
                    event.key === " "
                ) {
                    event.preventDefault();
                    handleCardClick();
                }
            }}
        >
            {onDelete && (
                <button
                    type="button"
                    className={styles.deleteButton}
                    onClick={handleDeleteClick}
                    disabled={deleting}
                    aria-label={`${document.filename}を削除`}
                >
                    ×
                </button>
            )}

            <div className={styles.documentIcon}>
                📄
            </div>

            <div className={styles.documentInfo}>
                <span
                    className={styles.documentPath}
                    title={document.filename}
                >
                    {document.filename}
                </span>
            </div>
        </div>
    );
};

export default Card;
