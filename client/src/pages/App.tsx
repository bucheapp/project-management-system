import { BrowserRouter, Route, Routes } from "react-router-dom"
import Callback from "./callback/Callback"
import UserProfile from "./user/UserProfile"
import UserProfileEdit from "./user/UserProfileEdit"
import ProjectNew from "./project/ProjectNew"
import UserProjects from "./user/UserProjects"
import ProjectEdit from "./project/ProjectEdit"
import ProjectDelete from "./project/ProjectDelete"

function App() {
  return (
    <>
    <BrowserRouter>
      <Routes>
        <Route path="/oauth/callback" element={<Callback />} />
        <Route path="/users/me/profile" element={<UserProfile />} />
        <Route path="/users/me/projects" element={<UserProjects />} />
        <Route path="/users/me/profile/edit" element={<UserProfileEdit />} />
        <Route path="/users/:displayId/profile" element={<UserProfile />} />
        <Route path="/projects/new" element={<ProjectNew />} />
        <Route path="/projects/:projectDisplayId/edit" element={<ProjectEdit />} />
        <Route path="/projects/:projectDisplayId/delete" element={<ProjectDelete />} />
      </Routes>
    </BrowserRouter>
    </>
  )
}

export default App
