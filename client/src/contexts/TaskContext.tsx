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

export type Task = {
    displayId: string;
    title: string;
    content: string;
    creator: Member;
    assigneeMembers: Member[];
    type: string;
    progress: string;
    priority: string;
    startDate: string;
    endDate: string;
    createdAt: string;
    updatedAt: string;
};

type TaskContextType = {
    task: Task | null;
    setTask: (task: Task | null) => void;
};

const TaskContext = createContext<TaskContextType | undefined>(
    undefined
);

type TaskProviderProps = {
    children: ReactNode;
};

export function TaskProvider({
    children,
}: TaskProviderProps) {
    const [task, setTask] = useState<Task | null>(null);

    return (
        <TaskContext.Provider
            value={{
                task,
                setTask,
            }}
        >
            {children}
        </TaskContext.Provider>
    );
}

export function useTask() {
    const context = useContext(TaskContext);

    if (context === undefined) {
        throw new Error(
            "useTask must be used within TaskProvider"
        );
    }

    return context;
}
