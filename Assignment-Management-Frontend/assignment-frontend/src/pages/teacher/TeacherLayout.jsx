import { NavLink, Outlet, useNavigate } from "react-router-dom";
import "./TeacherLayout.css";
import { toast } from "react-toastify";
import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";

const TeacherLayout = () => {
  const navigate = useNavigate();

  const userId = localStorage.getItem("userId");

  const [user, setUser] = useState({
    name: "Teacher",
    email: localStorage.getItem("email") || "teacher@test.com",
    role: localStorage.getItem("role") || "TEACHER",
  });

  const [showModal, setShowModal] = useState(false);

  const [editName, setEditName] = useState("");
  const [editEmail, setEditEmail] = useState("");

  const fetchUserProfile = async () => {
    try {
      const res = await axiosInstance.get(`/users/${userId}`);

      setUser({
        name: res.data.name,
        email: res.data.email,
        role: res.data.role,
      });

      localStorage.setItem("email", res.data.email);
      localStorage.setItem("role", res.data.role);
      localStorage.setItem("name", res.data.name);

    } catch (err) {
      toast.error("Failed to load profile");
    }
  };

  useEffect(() => {
    if (userId) fetchUserProfile();
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    toast.success("Logged out successfully");
    navigate("/login");
  };

  const openProfileModal = () => {
    setEditName(user.name);
    setEditEmail(user.email);
    setShowModal(true);
  };

  const updateProfile = async () => {
    if (!editName.trim() || !editEmail.trim()) {
      toast.error("Name and Email are required");
      return;
    }

    try {
      const res = await axiosInstance.put(`/users/${userId}`, {
        name: editName,
        email: editEmail,
      });

      toast.success("Profile updated successfully ✅");

      setUser({
        name: res.data.name,
        email: res.data.email,
        role: res.data.role,
      });

      localStorage.setItem("email", res.data.email);
      localStorage.setItem("name", res.data.name);

      setShowModal(false);

    } catch (err) {
      toast.error("Failed to update profile");
    }
  };

  return (
    <div className="teacher-layout">
      <div className="sidebar">
        <div className="profile-box">
          <h3 className="profile-name">{user.name}</h3>
          <p className="profile-email">{user.email}</p>

          <span className="role-badge">{user.role}</span>

          <button className="manage-btn" onClick={openProfileModal}>
            Manage Profile
          </button>
        </div>

        <div className="sidebar-links">
          <NavLink to="/teacher/dashboard" className="link">
            Dashboard
          </NavLink>

          <NavLink to="/teacher/pending-students" className="link">
            Pending Students
          </NavLink>

          <NavLink to="/teacher/assignments" className="link">
            Assignments
          </NavLink>

          <NavLink to="/teacher/academics" className="link">
            Academics
          </NavLink>

          <NavLink to="/teacher/submissions" className="link">
            Submissions
          </NavLink>

          <NavLink to="/teacher/student-submissions" className="link">
           Student Report
           </NavLink>


          <button className="logout-btn" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>

      <div className="main-content">
        <Outlet />
      </div>

      {showModal && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Manage Profile</h2>

            <div className="input-group">
              <label>Name</label>
              <input
                type="text"
                value={editName}
                placeholder="Enter your name"
                onChange={(e) => setEditName(e.target.value)}
              />
            </div>

            <div className="input-group">
              <label>Email</label>
              <input
                type="email"
                value={editEmail}
                placeholder="Enter your email"
                onChange={(e) => setEditEmail(e.target.value)}
              />
            </div>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowModal(false)}
              >
                Cancel
              </button>

              <button className="btn save-btn" onClick={updateProfile}>
                Update
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TeacherLayout;
