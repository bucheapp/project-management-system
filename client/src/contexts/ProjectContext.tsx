import {
    createContext,
    useContext,
    useState,
    type ReactNode,
} from "react";

type Member = {
    displayId: string;
    user: User;
    projectPermissions: Set<string>;
    state: string;
    createdAt: string;
    updatedAt: string;
};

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

export type Project = {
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

type ProjectContextType = {
    project: Project | null;
    setProject: (project: Project | null) => void;
};

const ProjectContext = createContext<ProjectContextType | undefined>(
    undefined
);

type ProjectProviderProps = {
    children: ReactNode;
};

export function ProjectProvider({
    children,
}: ProjectProviderProps) {
    const [project, setProject] = useState<Project | null>(null);

    return (
        <ProjectContext.Provider
            value={{
                project,
                setProject,
            }}
        >
            {children}
        </ProjectContext.Provider>
    );
}

export function useProject() {
    const context = useContext(ProjectContext);

    if (context === undefined) {
        throw new Error(
            "useProject must be used within ProjectProvider"
        );
    }

    return context;
}