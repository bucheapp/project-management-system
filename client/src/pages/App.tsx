import { BrowserRouter, Route, Routes } from "react-router-dom"
import Callback from "./callback/Callback"
import UserProfile from "./user/UserProfile"
import UserProfileEdit from "./user/UserProfileEdit"

function App() {
  return (
    <>
    <BrowserRouter>
      <Routes>
        <Route path="/oauth/callback" element={<Callback />} />
        <Route path="/users/me/profile" element={<UserProfile />} />
        <Route path="/users/me/profile/edit" element={<UserProfileEdit />} />
        <Route path="/users/:displayId/profile" element={<UserProfile />} />
      </Routes>
    </BrowserRouter>
    </>
  )
}

export default App
