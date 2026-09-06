import { createRoot } from 'react-dom/client'
import './index.css'
import App from './pages/App.tsx'
import { AccessTokenProvider } from './contexts/AccessTokenContext.tsx'
import { UserProvider } from './contexts/UserContext.tsx'

createRoot(document.getElementById('root')!).render(
  <AccessTokenProvider>
    <UserProvider>
      <App />
    </UserProvider>
  </AccessTokenProvider>
)
