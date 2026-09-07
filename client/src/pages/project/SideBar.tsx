import { useNavigate } from "react-router-dom";

import styles from "./SideBar.module.css";

type SideBarProps = {
    selected:
        | "info"
        | "task"
        | "calendar"
        | "comment"
        | "document";
    projectDisplayId?: string;
};

const SideBar = ({
    selected,
    projectDisplayId,
}: SideBarProps) => {
    const navigate = useNavigate();

    const handleInfo = () => {
        if (!projectDisplayId) return;

        navigate(
            `/projects/${projectDisplayId}/info`
        );
    };

    const handleTask = () => {
        if (!projectDisplayId) return;

        navigate(
            `/projects/${projectDisplayId}/tasks`
        );
    };

    const handleCalendar = () => {
        if (!projectDisplayId) return;

        navigate(
            `/projects/${projectDisplayId}/calendar`
        );
    };

    const handleComment = () => {
        if (!projectDisplayId) return;

        navigate(
            `/projects/${projectDisplayId}/comments`
        );
    };

    const handleDocument = () => {
        if (!projectDisplayId) return;

        navigate(
            `/projects/${projectDisplayId}/documents`
        );
    };

    return (
        <aside className={styles.sidebar}>
            <nav className={styles.nav}>
                <button
                    className={`${styles.menuItem} ${
                        selected === "info"
                            ? styles.active
                            : ""
                    }`}
                    onClick={handleInfo}
                >
                    情報
                </button>

                <button
                    className={`${styles.menuItem} ${
                        selected === "task"
                            ? styles.active
                            : ""
                    }`}
                    onClick={handleTask}
                >
                    タスク
                </button>

                <button
                    className={`${styles.menuItem} ${
                        selected === "calendar"
                            ? styles.active
                            : ""
                    }`}
                    onClick={handleCalendar}
                >
                    カレンダー
                </button>

                <button
                    className={`${styles.menuItem} ${
                        selected === "comment"
                            ? styles.active
                            : ""
                    }`}
                    onClick={handleComment}
                >
                    コメント
                </button>

                <button
                    className={`${styles.menuItem} ${
                        selected === "document"
                            ? styles.active
                            : ""
                    }`}
                    onClick={handleDocument}
                >
                    ドキュメント
                </button>
            </nav>
        </aside>
    );
};

export default SideBar;
