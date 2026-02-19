import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import "./TeacherHome.css";

const TeacherHome = () => {
  const navigate = useNavigate();

  const [showBatchModal, setShowBatchModal] = useState(false);
  const [batchName, setBatchName] = useState("");
  const [batchDesc, setBatchDesc] = useState("");

  const [batches, setBatches] = useState([]); 

  const [stats, setStats] = useState({
    totalAssignments: 0,
    totalSubmissions: 0,
    pendingEvaluations: 0,
    activeBatches: 0,
  });

  const fetchDashboardStats = async () => {
    try {
      const res = await axiosInstance.get("/dashboard/teacher/stats");
      setStats(res.data);
    } catch (err) {
      toast.error("Failed to load dashboard stats");
    }
  };

  const createBatch = async () => {
    if (!batchName.trim()) {
      toast.error("Batch name is required");
      return;
    }

    try {
      const res = await axiosInstance.post("/academic/teacher/batch", {
        name: batchName,
        description: batchDesc,
      });

      toast.success("Batch created successfully ✅");

      setBatches((prev) => [...prev, res.data]);

      setStats((prev) => ({
        ...prev,
        activeBatches: prev.activeBatches + 1,
      }));

      setBatchName("");
      setBatchDesc("");
      setShowBatchModal(false); 
    } catch (err) {
      toast.error("Failed to create batch");
    }
  };

  useEffect(() => {
    fetchDashboardStats();
  }, []);

  return (
    <div>
      <div className="top-banner">
        <div>
          <h1>Teacher Dashboard</h1>
          <p>Manage your assignments, batches & evaluations</p>
        </div>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <h4>Total Assignments</h4>
          <h2>{stats.totalAssignments}</h2>
        </div>

        <div className="stat-card">
          <h4>Total Submissions</h4>
          <h2>{stats.totalSubmissions}</h2>
        </div>

   
      </div>

      
<div className="quick-actions-card">
  <h2 className="quick-actions-title">Quick Actions</h2>

  <div className="quick-actions-grid">
    <button
      className="quick-action-btn"
      onClick={() => setShowBatchModal(true)}
    >
      <span className="qa-icon">➕</span>
      <span>Create Batch</span>
    </button>

  </div>
</div>


      {showBatchModal && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Create Batch</h2>
            <p className="modal-subtitle">
              Create a batch to assign students and manage academic progress
            </p>

            <div className="input-group">
              <label>Batch Name</label>
              <input
                type="text"
                value={batchName}
                onChange={(e) => setBatchName(e.target.value)}
                placeholder="Enter batch name"
              />
            </div>

            <div className="input-group">
              <label>Description</label>
              <textarea
                value={batchDesc}
                onChange={(e) => setBatchDesc(e.target.value)}
                placeholder="Enter batch description"
              />
            </div>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowBatchModal(false)}
              >
                Cancel
              </button>

              <button className="btn save-btn" onClick={createBatch}>
                Create
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TeacherHome;
