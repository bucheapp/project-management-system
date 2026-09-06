import { createRoot } from 'react-dom/client'
import './index.css'
import App from './pages/App.tsx'
import { AccessTokenProvider } from './contexts/AccessTokenContext.tsx'
import { UserProvider } from './contexts/UserContext.tsx'
import { ProjectProvider } from './contexts/ProjectContext.tsx'

createRoot(document.getElementById('root')!).render(
  <ProjectProvider>
    <AccessTokenProvider>
      <UserProvider>
        <App />
      </UserProvider>
    </AccessTokenProvider>
  </ProjectProvider>
)
