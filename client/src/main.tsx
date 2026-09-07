import { createRoot } from 'react-dom/client'
import './index.css'
import App from './pages/App.tsx'
import { AccessTokenProvider } from './contexts/AccessTokenContext.tsx'
import { UserProvider } from './contexts/UserContext.tsx'
import { ProjectProvider } from './contexts/ProjectContext.tsx'
import { TaskProvider } from './contexts/TaskContext.tsx'
import { EventProvider } from './contexts/EventContext.tsx'

createRoot(document.getElementById('root')!).render(
  <EventProvider>
    <TaskProvider>
      <ProjectProvider>
        <AccessTokenProvider>
          <UserProvider>
            <App />
          </UserProvider>
        </AccessTokenProvider>
      </ProjectProvider>
    </TaskProvider>
  </EventProvider>
)
