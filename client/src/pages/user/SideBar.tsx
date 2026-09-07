import { useNavigate } from "react-router-dom";

import styles from "./SideBar.module.css";

type SideBarProps = {
    selected: "profile" | "project";
    isMe?: boolean;
};

const SideBar = ({ selected, isMe = true }: SideBarProps) => {
    const navigate = useNavigate();

    const handleProfile = () => {
        navigate("/users/me/profile");
    };

    const handleProject = () => {
        navigate("/users/me/projects");
    };

    return (
        <aside className={styles.sidebar}>
            <nav className={styles.nav}>
                <button
                    className={`${styles.menuItem} ${
                        selected === "profile" ? styles.active : ""
                    }`}
                    onClick={handleProfile}
                >
                    プロフィール
                </button>

                {isMe && (
                    <button
                        className={`${styles.menuItem} ${
                            selected === "project" ? styles.active : ""
                        }`}
                        onClick={handleProject}
                    >
                        プロジェクト
                    </button>
                )}
            </nav>
        </aside>
    );
};

export default SideBar;
