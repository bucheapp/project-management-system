import {
    createContext,
    useContext,
    useState,
    type ReactNode,
} from "react";

type AccessTokenContextType = {
    accessToken: string | null;
    setAccessToken: (accessToken: string | null) => void;
};

const AccessTokenContext = createContext<
    AccessTokenContextType | undefined
>(undefined);

type AccessTokenProviderProps = {
    children: ReactNode;
};

export function AccessTokenProvider({
    children,
}: AccessTokenProviderProps) {
    const [accessToken, setAccessToken] = useState<string | null>(null);

    return (
        <AccessTokenContext.Provider
            value={{
                accessToken,
                setAccessToken,
            }}
        >
            {children}
        </AccessTokenContext.Provider>
    );
}

export function useAccessToken() {
    const context = useContext(AccessTokenContext);

    if (context === undefined) {
        throw new Error(
            "useAccessToken must be used within AccessTokenProvider"
        );
    }

    return context;
}
