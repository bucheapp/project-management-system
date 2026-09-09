import { useNavigate } from "react-router-dom";

import styles from "./SideBar.module.css";

type SideBarProps = {
    selected: "profile" | "project" | "create_user";
    isMe?: boolean;
    displayCreateUser?: boolean;
    displayEditUser?: boolean;
    displayEditUserPermission?: boolean;
    displayDeleteUser?: boolean;
};

const SideBar = ({
    selected,
    isMe = true,
    displayCreateUser = false,
    displayEditUser = false,
    displayEditUserPermission = false,
    displayDeleteUser = false,
}: SideBarProps) => {
    const navigate = useNavigate();

    const handleProfile = () => {
        navigate("/users/me/profile");
    };

    const handleProject = () => {
        navigate("/users/me/projects");
    };

    const handleCreateUser = () => {
        navigate("/users/new");
    };

    const handleEditUser = () => {
        navigate("/users/edit");
    };

    const handleEditUserPermission = () => {
        navigate("/users/edit-permission");
    };

    const handleDeleteUser = () => {
        navigate("/users/delete");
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

                {displayCreateUser && isMe && (
                    <button
                        className={`${styles.menuItem} ${
                            selected === "create_user" ? styles.active : ""
                        }`}
                        onClick={handleCreateUser}
                    >
                        ユーザー作成
                    </button>
                )}

                {displayEditUser && !isMe && (
                    <button
                        className={styles.menuItem}
                        onClick={handleEditUser}
                    >
                        編集
                    </button>
                )}

                {displayEditUserPermission && !isMe && (
                    <button
                        className={styles.menuItem}
                        onClick={handleEditUserPermission}
                    >
                        権限編集
                    </button>
                )}

                {displayDeleteUser && !isMe && (
                    <button
                        className={styles.menuItem}
                        onClick={handleDeleteUser}
                    >
                        削除
                    </button>
                )}
            </nav>
        </aside>
    );
};

export default SideBar;
