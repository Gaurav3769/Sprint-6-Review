import { NavLink, Outlet, useNavigate } from "react-router-dom";
import "./StudentLayout.css";
import { toast } from "react-toastify";
import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";

const StudentLayout = () => {
  const navigate = useNavigate();

  const [showProfileModal, setShowProfileModal] = useState(false);

  const userId = localStorage.getItem("userId");

  const [name, setName] = useState(localStorage.getItem("name") || "Student");
  const [email, setEmail] = useState(localStorage.getItem("email") || "student@test.com");
  const role = localStorage.getItem("role") || "STUDENT";

  const [editName, setEditName] = useState("");
  const [editEmail, setEditEmail] = useState("");

  useEffect(() => {
    setEditName(name);
    setEditEmail(email);
  }, [showProfileModal]);

  const handleLogout = () => {
    localStorage.clear();
    toast.success("Logged out successfully");
    navigate("/login");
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

      localStorage.setItem("name", res.data.name);
      localStorage.setItem("email", res.data.email);

      setName(res.data.name);
      setEmail(res.data.email);

      setShowProfileModal(false);
    } catch (err) {
      toast.error("Failed to update profile");
    }
  };

  useEffect(() => {
  const fetchUser = async () => {
    try {
      const res = await axiosInstance.get(`/users/${userId}`);

      setName(res.data.name);
      setEmail(res.data.email);

      localStorage.setItem("name", res.data.name);
      localStorage.setItem("email", res.data.email);
    } catch (err) {
      console.log(err);
    }
  };

  if (userId) fetchUser();
}, [userId]);


  return (
    <div className="student-layout">
      <div className="sidebar">
        <div className="profile-box">
          <h3 className="profile-name">{name}</h3>
          <p className="profile-email">{email}</p>

          <span className="role-badge">{role}</span>

          <button
            className="manage-btn"
            onClick={() => setShowProfileModal(true)}
          >
            Manage Profile
          </button>
        </div>

        <div className="sidebar-links">
          <NavLink to="/student/dashboard" className="link">
            Dashboard
          </NavLink>

          <NavLink to="/student/assignments" className="link">
            Assignments
          </NavLink>

          <NavLink to="/student/submissions" className="link">
            My Submissions
          </NavLink>

          <button className="logout-btn" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>

      <div className="main-content">
        <Outlet />
      </div>

      {showProfileModal && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Manage Profile</h2>
            <p className="modal-subtitle">
              Update your personal details
            </p>

            <div className="input-group">
              <label>Name</label>
              <input
                type="text"
                value={editName}
                onChange={(e) => setEditName(e.target.value)}
                placeholder="Enter your name"
              />
            </div>

            <div className="input-group">
              <label>Email</label>
              <input
                type="email"
                value={editEmail}
                onChange={(e) => setEditEmail(e.target.value)}
                placeholder="Enter your email"
              />
            </div>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowProfileModal(false)}
              >
                Cancel
              </button>

              <button className="btn save-btn" onClick={updateProfile}>
                Save Changes
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default StudentLayout;
