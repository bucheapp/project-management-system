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

type Member = {
    displayId: string;
    user: User;
    projectPermissions: Set<string>;
    state: string;
    createdAt: string;
    updatedAt: string;
};

type Project = {
    displayId: string;
    title: string;
    description: string;
    creator: Member;
    owner: Member;
    startDate: string;
    endDate: string;
    createdAt: string;
    archivedAt: string | null;
    updatedAt: string;
};

export type Event = {
    displayId: string;
    title: string;
    content: string;
    creator: Member;
    progress: string;
    type: string;
    priority: string;
    startDate: string;
    endDate: string;
    project: Project;
    createdAt: string;
    updatedAt: string;
    deletedAt: string | null;
};

type EventContextType = {
    event: Event | null;
    setEvent: (event: Event | null) => void;
};

const EventContext = createContext<EventContextType | undefined>(
    undefined
);

type EventProviderProps = {
    children: ReactNode;
};

export function EventProvider({
    children,
}: EventProviderProps) {
    const [event, setEvent] = useState<Event | null>(null);

    return (
        <EventContext.Provider
            value={{
                event,
                setEvent,
            }}
        >
            {children}
        </EventContext.Provider>
    );
}

export function useEvent() {
    const context = useContext(EventContext);

    if (context === undefined) {
        throw new Error(
            "useEvent must be used within EventProvider"
        );
    }

    return context;
}
