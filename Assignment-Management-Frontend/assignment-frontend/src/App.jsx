import { BrowserRouter, Routes, Route } from "react-router-dom";

import Login from "./pages/login/Login";
import Register from "./pages/register/Register";
import ProtectedRoute from "./components/ProtectedRoute";

// Student Pages
import StudentLayout from "./pages/student/StudentLayout";
import StudentHome from "./pages/student/StudentHome";
import StudentAssignmentsPage from "./pages/student/StudentAssignmentsPage";
import StudentSubmissionsPage from "./pages/student/StudentSubmissionsPage";
import AttemptMcqPage from "./pages/student/AttemptMcqPage";


import TeacherLayout from "./pages/teacher/TeacherLayout";
import TeacherHome from "./pages/teacher/TeacherHome";
import AssignmentsPage from "./pages/teacher/AssignmentsPage";
import AcademicsPage from "./pages/teacher/AcademicsPage";
import TeacherSubmissionsPage from "./pages/teacher/TeacherSubmissionsPage";
import TeacherPendingStudentsPage from "./pages/teacher/TeacherPendingStudentsPage";
import ForgotPassword from "./pages/login/ForgotPassword";
import TeacherStudentSubmissionsPage from "./pages/teacher/TeacherStudentSubmissionsPage";


function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Login />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />

        <Route
          path="/student"
          element={
            <ProtectedRoute role="STUDENT">
              <StudentLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<StudentHome />} />
          <Route path="dashboard" element={<StudentHome />} />
          <Route path="assignments" element={<StudentAssignmentsPage />} />
          <Route path="submissions" element={<StudentSubmissionsPage />} />
          <Route path="/student/attempt-mcq/:assignmentId" element={<AttemptMcqPage />} />

        </Route>

        <Route
          path="/teacher"
          element={
            <ProtectedRoute role="TEACHER">
              <TeacherLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<TeacherHome />} />
          <Route path="dashboard" element={<TeacherHome />} />
          <Route path="assignments" element={<AssignmentsPage />} />
          <Route path="academics" element={<AcademicsPage />} />
          <Route path="submissions" element={<TeacherSubmissionsPage />} />
         <Route path="/teacher/pending-students" element={<TeacherPendingStudentsPage />} />
         <Route path="/teacher/student-submissions" element={<TeacherStudentSubmissionsPage />} />


        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
