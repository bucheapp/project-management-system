import {
    createContext,
    useContext,
    useState,
    type ReactNode,
} from "react";

type Member = {
    user: User;
    projectPermissions: Set<string>;
};

type User = {
    name: string;
    displayId: string;
    displayName: string;
    iconUrl: string;
    createAt: string;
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
    deletedAt: string | null;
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