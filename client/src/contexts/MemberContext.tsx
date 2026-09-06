import {
    createContext,
    useContext,
    useState,
    type ReactNode,
} from "react";

type User = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createAt: string;
};

export type Member = {
    user: User;
    projectPermissions: Set<string>;
};

type MemberContextType = {
    member: Member | null;
    setMember: (member: Member | null) => void;
};

const MemberContext = createContext<MemberContextType | undefined>(
    undefined
);

type MemberProviderProps = {
    children: ReactNode;
};

export function MemberProvider({
    children,
}: MemberProviderProps) {
    const [member, setMember] = useState<Member | null>(null);

    return (
        <MemberContext.Provider
            value={{
                member,
                setMember,
            }}
        >
            {children}
        </MemberContext.Provider>
    );
}

export function useMember() {
    const context = useContext(MemberContext);

    if (context === undefined) {
        throw new Error(
            "useMember must be used within MemberProvider"
        );
    }

    return context;
}
