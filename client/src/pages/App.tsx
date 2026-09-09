import { BrowserRouter, Route, Routes } from "react-router-dom"
import Callback from "./callback/Callback"
import UserProfile from "./user/UserProfile"
import UserProfileEdit from "./user/UserProfileEdit"
import ProjectNew from "./project/ProjectNew"
import UserProjects from "./user/UserProjects"
import ProjectEdit from "./project/ProjectEdit"
import ProjectDelete from "./project/ProjectDelete"
import TaskNew from "./task/TaskNew"
import TaskEdit from "./task/TaskEdit"
import TaskDelete from "./task/TaskDelete"
import EventNew from "./event/EventNew"
import EventEdit from "./event/EventEdit"
import EventDelete from "./event/EventDelete"
import ProjectInfo from "./project/ProjectInfo"
import Documents from "./documents/Documents"
import Tasks from "./task/Tasks"
import TaskInfo from "./task/TaskInfo"
import Calendar from "./calendar/Calendar"
import EventInfo from "./event/EventInfo"
import Members from "./member/Members"
import UserLogin from "./user/UserLogin"
import UserNew from "./user/UserNew"
import PermissionChange from "./permission/PermissionChange"

function App() {
  return (
    <>
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<UserLogin />} />
        <Route path="/oauth/callback" element={<Callback />} />
        <Route path="/users/me/profile" element={<UserProfile />} />
        <Route path="/users/me/profile/edit" element={<UserProfileEdit />} />
        <Route path="/users/me/projects" element={<UserProjects />} />
        <Route path="/users/new" element={<UserNew />} />
        <Route path="/users/:displayId/profile" element={<UserProfile />} />
        <Route path="/projects/new" element={<ProjectNew />} />
        <Route path="/projects/:projectDisplayId" element={<ProjectInfo />} />
        <Route path="/projects/:projectDisplayId/edit" element={<ProjectEdit />} />
        <Route path="/projects/:projectDisplayId/delete" element={<ProjectDelete />} />
        <Route path="/projects/:projectDisplayId/tasks/new" element={<TaskNew />} />
        <Route path="/projects/:projectDisplayId/tasks/:taskDisplayId/edit" element={<TaskEdit />} />
        <Route path="/projects/:projectDisplayId/tasks/:taskDisplayId/delete" element={<TaskDelete />} />
        <Route path="/projects/:projectDisplayId/events/new" element={<EventNew />} />
        <Route path="/projects/:projectDisplayId/events/:eventDisplayId/edit" element={<EventEdit />} />
        <Route path="/projects/:projectDisplayId/events/:eventDisplayId/delete" element={<EventDelete />} />
        <Route path="/projects/:projectDisplayId/documents" element={<Documents />}/>
        <Route path="/projects/:projectDisplayId/tasks" element={<Tasks />}/>
        <Route path="/projects/:projectDisplayId/tasks/:taskDisplayId" element={<TaskInfo />}/>
        <Route path="/projects/:projectDisplayId/calendar" element={<Calendar />}/>
        <Route path="/projects/:projectDisplayId/events/:eventDisplayId" element={<EventInfo />}/>
        <Route path="/projects/:projectDisplayId/members" element={<Members />}/>
        <Route path="/projects/:projectDisplayId/members/:memberDisplayId/permissions" element={<PermissionChange />}/>
      </Routes>
    </BrowserRouter>
    </>
  )
}

export default App
