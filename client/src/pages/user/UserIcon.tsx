import { useNavigate } from "react-router-dom";

import styles from "./UserIcon.module.css";

type UserIconProps = {
	iconUrl: string;
};

const UserIcon = ({ iconUrl }: UserIconProps) => {
	const navigate = useNavigate();

	const handleClick = () => {
		navigate("/users/me/profile");
	};

	return (
		<button
			type="button"
			className={styles.userIconButton}
			onClick={handleClick}
			aria-label="プロフィール"
		>
			<img
				className={styles.userIcon}
				src={iconUrl}
				alt="ユーザーアイコン"
			/>
		</button>
	);
};

export default UserIcon;