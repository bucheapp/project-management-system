import {
    createContext,
    useContext,
    useState,
    type ReactNode,
} from "react";

type Permission = {
    name: string;
};

type User = {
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

type UserContextType = {
    user: User | null;
    setUser: (user: User | null) => void;
};

const UserContext = createContext<UserContextType | undefined>(
    undefined
);

type UserProviderProps = {
    children: ReactNode;
};

export function UserProvider({
    children,
}: UserProviderProps) {
    const [user, setUser] = useState<User | null>(null);

    return (
        <UserContext.Provider
            value={{
                user,
                setUser,
            }}
        >
            {children}
        </UserContext.Provider>
    );
}

export function useUser() {
    const context = useContext(UserContext);

    if (context === undefined) {
        throw new Error(
            "useUser must be used within UserProvider"
        );
    }

    return context;
}
