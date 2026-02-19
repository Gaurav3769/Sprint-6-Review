import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./TeacherPendingStudentsPage.css";

const TeacherPendingStudentsPage = () => {
  const [pendingStudents, setPendingStudents] = useState([]);
  const [loading, setLoading] = useState(true);

  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [houses, setHouses] = useState([]);
  const [batches, setBatches] = useState([]);

  const [showModal, setShowModal] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState(null);

  const [classId, setClassId] = useState("");
  const [sectionId, setSectionId] = useState("");
  const [houseId, setHouseId] = useState("");
  const [batchIds, setBatchIds] = useState([]);

  const fetchPendingStudents = async () => {
    try {
      setLoading(true);

      const res = await axiosInstance.get("/academic/admin/pending-students");
      setPendingStudents(res.data);
    } catch (err) {
      toast.error("Failed to fetch pending students");
    } finally {
      setLoading(false);
    }
  };

  const fetchDropdownData = async () => {
    try {
      const [classRes, sectionRes, houseRes, batchRes] = await Promise.all([
        axiosInstance.get("/academic/teacher/classes"),
        axiosInstance.get("/academic/teacher/sections"),
        axiosInstance.get("/academic/teacher/houses"),
        axiosInstance.get("/academic/teacher/batches"),
      ]);

      setClasses(classRes.data);
      setSections(sectionRes.data);
      setHouses(houseRes.data);
      setBatches(batchRes.data);
    } catch (err) {
      console.log(err);
      toast.error("Failed to load dropdown data");
    }
  };

  useEffect(() => {
    fetchPendingStudents();
    fetchDropdownData();
  }, []);

  const openAssignModal = (student) => {
    setSelectedStudent(student);

    setClassId("");
    setSectionId("");
    setHouseId("");
    setBatchIds([]);

    setShowModal(true);
  };

  const handleBatchSelection = (batchId) => {
    if (batchIds.includes(batchId)) {
      setBatchIds(batchIds.filter((id) => id !== batchId));
    } else {
      setBatchIds([...batchIds, batchId]);
    }
  };

  const assignProfile = async () => {
    if (!classId || !sectionId || !houseId) {
      toast.error("Please select Class, Section, and House");
      return;
    }

    try {
      await axiosInstance.post("/academic/teacher/profile", {
        studentId: selectedStudent.id,
        classId: Number(classId),
        sectionId: Number(sectionId),
        houseId: Number(houseId),
        batchIds: batchIds.map(Number),
      });

      toast.success("Student assigned successfully ✅");

      setShowModal(false);
      setSelectedStudent(null);

      fetchPendingStudents();
    } catch (err) {
      console.log(err);
      toast.error("Failed to assign student profile");
    }
  };

  return (
    <div className="pending-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Pending Students</h1>
          <p className="page-subtitle">
            Assign class, section, house and batch to new students
          </p>
        </div>
      </div>

      <div className="section-card">
        <h2 className="section-title">Unassigned Students</h2>

        {loading ? (
          <p className="loading-text">Loading pending students...</p>
        ) : pendingStudents.length === 0 ? (
          <p className="loading-text">No pending students 🎉</p>
        ) : (
          <div className="pending-grid">
            {pendingStudents.map((student) => (
              <div className="pending-card" key={student.id}>
                <h3>{student.name}</h3>
                <p className="meta">Email: {student.email}</p>
                <p className="meta">Student ID: {student.id}</p>

                <button
                  className="btn assign-btn"
                  onClick={() => openAssignModal(student)}
                >
                  Assign Profile
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {showModal && selectedStudent && (
        <div className="pending-modal-overlay">
          <div className="pending-modal-box">
            <h2>Assign Profile</h2>

            <p className="modal-subtitle">
              Assigning for: <b>{selectedStudent.name}</b> (ID:{" "}
              {selectedStudent.id})
            </p>

            <div className="input-group">
              <label>Select Class</label>
              <select value={classId} onChange={(e) => setClassId(e.target.value)}>
                <option value="">-- Select Class --</option>
                {classes.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="input-group">
              <label>Select Section</label>
              <select
                value={sectionId}
                onChange={(e) => setSectionId(e.target.value)}
              >
                <option value="">-- Select Section --</option>
                {sections.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="input-group">
              <label>Select House</label>
              <select value={houseId} onChange={(e) => setHouseId(e.target.value)}>
                <option value="">-- Select House --</option>
                {houses.map((h) => (
                  <option key={h.id} value={h.id}>
                    {h.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="input-group">
              <label>Select Batches</label>

              <div className="batch-box">
                {batches.map((b) => (
                  <div key={b.id} className="batch-item">
                    <input
                      type="checkbox"
                      checked={batchIds.includes(b.id)}
                      onChange={() => handleBatchSelection(b.id)}
                    />
                    <span>{b.name}</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="modal-actions">
              <button className="btn cancel-btn" onClick={() => setShowModal(false)}>
                Cancel
              </button>

              <button className="btn save-btn" onClick={assignProfile}>
                Assign Student
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TeacherPendingStudentsPage;
