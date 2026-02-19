import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./AcademicPage.css";

const AcademicsPage = () => {
  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [batches, setBatches] = useState([]);
  const [houses, setHouses] = useState([]);


  const [students, setStudents] = useState([]);
const [selectedStudentId, setSelectedStudentId] = useState("");
const [studentSearch, setStudentSearch] = useState("");

  
  
const [removeSelectedStudentId, setRemoveSelectedStudentId] = useState("");
const [removeBatchId, setRemoveBatchId] = useState("");


  const [className, setClassName] = useState("");

  const [sectionName, setSectionName] = useState("");
  const [selectedClassId, setSelectedClassId] = useState("");

  const [batchName, setBatchName] = useState("");
  const [batchDesc, setBatchDesc] = useState("");

  const [houseName, setHouseName] = useState("");
  const [houseDesc, setHouseDesc] = useState("");

  const [studentId, setStudentId] = useState("");
  const [batchId, setBatchId] = useState("");

  const [showEditBatchModal, setShowEditBatchModal] = useState(false);
  const [editBatchId, setEditBatchId] = useState(null);
  const [editBatchName, setEditBatchName] = useState("");
  const [editBatchDesc, setEditBatchDesc] = useState("");

  const fetchAllData = async () => {
    try {
      const [clsRes, secRes, batchRes, houseRes,studentRes] = await Promise.all([
        axiosInstance.get("/academic/teacher/classes"),
        axiosInstance.get("/academic/teacher/sections"),
        axiosInstance.get("/academic/teacher/batches"),
        axiosInstance.get("/academic/teacher/houses"),
          axiosInstance.get("/users/students"),
      ]);

      setClasses(clsRes.data);
      setSections(secRes.data);
      setBatches(batchRes.data);
      setHouses(houseRes.data);
      setStudents(studentRes.data);

    } catch (err) {
      toast.error("Failed to load academics data");
    }
  };

  useEffect(() => {
    fetchAllData();
  }, []);

  const createClass = async () => {
    if (!className.trim()) {
      toast.error("Class name is required");
      return;
    }

    try {
      const res = await axiosInstance.post("/academic/teacher/class", {
        name: className,
      });

      toast.success("Class created successfully ✅");
      setClasses((prev) => [...prev, res.data]);
      setClassName("");
    } catch (err) {
      toast.error("Failed to create class");
    }
  };

  const createSection = async () => {
    if (!sectionName.trim() || !selectedClassId) {
      toast.error("Section name and class are required");
      return;
    }

    try {
      const res = await axiosInstance.post("/academic/teacher/section", {
        name: sectionName,
        classId: Number(selectedClassId),
      });

      toast.success("Section created successfully ✅");
      setSections((prev) => [...prev, res.data]);
      setSectionName("");
      setSelectedClassId("");
    } catch (err) {
      toast.error("Failed to create section");
    }
  };

  const createHouse = async () => {
    if (!houseName.trim()) {
      toast.error("House name is required");
      return;
    }

    try {
      const res = await axiosInstance.post("/academic/teacher/house", {
        name: houseName,
        description: houseDesc,
      });

      toast.success("House created successfully ✅");
      setHouses((prev) => [...prev, res.data]);
      setHouseName("");
      setHouseDesc("");
    } catch (err) {
      toast.error("Failed to create house");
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
      setBatchName("");
      setBatchDesc("");
    } catch (err) {
      toast.error("Failed to create batch");
    }
  };

  const addStudentToBatch = async () => {
  if (!selectedStudentId || !batchId) {
    toast.error("Student and Batch are required");
    return;
  }

  try {
    await axiosInstance.post("/academic/teacher/batch/student", {
      studentId: Number(selectedStudentId),
      batchId: Number(batchId),
    });

    toast.success("Student added to batch successfully ✅");
    setSelectedStudentId("");
    setBatchId("");
  } catch (err) {
    toast.error("Student is already present in this batch");
  }
};


  const deleteBatch = async (id) => {
    if (!window.confirm("Are you sure you want to delete this batch?")) return;

    try {
      await axiosInstance.delete(`/academic/teacher/batch/${id}`);
      toast.success("Batch deleted successfully ✅");
      setBatches((prev) => prev.filter((b) => b.id !== id));
    } catch (err) {
      toast.error("Failed to delete batch");
    }
  };

  const openEditBatchModal = (batch) => {
    setEditBatchId(batch.id);
    setEditBatchName(batch.name);
    setEditBatchDesc(batch.description || "");
    setShowEditBatchModal(true);
  };

  const updateBatch = async () => {
    if (!editBatchName.trim()) {
      toast.error("Batch name is required");
      return;
    }

    try {
      const res = await axiosInstance.put(`/academic/teacher/batch/${editBatchId}`, {
        name: editBatchName,
        description: editBatchDesc,
      });

      toast.success("Batch updated successfully ✅");

      setBatches((prev) =>
        prev.map((b) => (b.id === editBatchId ? res.data : b))
      );

      setShowEditBatchModal(false);
    } catch (err) {
      toast.error("Failed to update batch");
    }
  };

  const removeStudentFromBatch = async () => {
  if (!removeSelectedStudentId || !removeBatchId) {
    toast.error("Student and Batch are required");
    return;
  }

  try {
    await axiosInstance.delete(
      `/academic/teacher/batch/${removeBatchId}/student/${removeSelectedStudentId}`
    );

    toast.success("Student removed from batch successfully ✅");

    setRemoveSelectedStudentId("");
    setRemoveBatchId("");
  } catch (err) {
    const msg = err?.response?.data;

    if (msg && msg.toLowerCase().includes("not found")) {
      toast.warning("Student not found in this batch ⚠️");
    } else {
      toast.error("Failed to remove student from batch");
    }
  }
};


  return (
    <div className="academics-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Academics</h1>
          <p className="page-subtitle">
            Manage classes, sections, batches and houses for students
          </p>
        </div>
      </div>

      <div className="section-card">
        <h2 className="section-title">Classes</h2>

        <div className="form-row">
          <input
            type="text"
            placeholder="Enter Class Name"
            value={className}
            onChange={(e) => setClassName(e.target.value)}
          />
          <button className="primary-btn" onClick={createClass}>
            + Create Class
          </button>
        </div>

        <div className="list-grid">
          {classes.map((cls) => (
            <div key={cls.id} className="mini-card">
              <h3>{cls.name}</h3>
            </div>
          ))}
        </div>
      </div>

      <div className="section-card">
        <h2 className="section-title">Sections</h2>

        <div className="form-row">
          <input
            type="text"
            placeholder="Enter Section Name"
            value={sectionName}
            onChange={(e) => setSectionName(e.target.value)}
          />

          <select
            value={selectedClassId}
            onChange={(e) => setSelectedClassId(e.target.value)}
          >
            <option value="">Select Class</option>
            {classes.map((cls) => (
              <option key={cls.id} value={cls.id}>
                {cls.name}
              </option>
            ))}
          </select>

          <button className="primary-btn" onClick={createSection}>
            + Create Section
          </button>
        </div>

        <div className="list-grid">
          {sections.map((sec) => (
            <div key={sec.id} className="mini-card">
              <h3>{sec.name}</h3>
            </div>
          ))}
        </div>
      </div>

      <div className="section-card">
        <h2 className="section-title">Houses</h2>

        <div className="form-row">
          <input
            type="text"
            placeholder="Enter House Name"
            value={houseName}
            onChange={(e) => setHouseName(e.target.value)}
          />

          <input
            type="text"
            placeholder="Enter Description"
            value={houseDesc}
            onChange={(e) => setHouseDesc(e.target.value)}
          />

          <button className="primary-btn" onClick={createHouse}>
            + Create House
          </button>
        </div>

        <div className="list-grid">
          {houses.map((h) => (
            <div key={h.id} className="mini-card">
              <h3>{h.name}</h3>
            </div>
          ))}
        </div>
      </div>

      <div className="section-card">
        <h2 className="section-title">Batches</h2>

        <div className="form-row">
          <input
            type="text"
            placeholder="Enter Batch Name"
            value={batchName}
            onChange={(e) => setBatchName(e.target.value)}
          />

          <input
            type="text"
            placeholder="Enter Description"
            value={batchDesc}
            onChange={(e) => setBatchDesc(e.target.value)}
          />

          <button className="primary-btn" onClick={createBatch}>
            + Create Batch
          </button>
        </div>

        <div className="list-grid">
          {batches.map((b) => (
            <div key={b.id} className="mini-card">
              <h3>{b.name}</h3>
              <p>{b.description || "No description"}</p>

              <div className="mini-actions">
                <button className="btn edit-btn" onClick={() => openEditBatchModal(b)}>
                  Edit
                </button>

                <button className="btn delete-btn" onClick={() => deleteBatch(b.id)}>
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>


      <div className="section-card">
  <h2 className="section-title">Add Student to Batch</h2>

  <div className="form-row">
    <select
      value={selectedStudentId}
      onChange={(e) => setSelectedStudentId(e.target.value)}
    >
      <option value="">Select Student</option>
      {students.map((s) => (
        <option key={s.id} value={s.id}>
          {s.name} ({s.email})
        </option>
      ))}
    </select>

    <select value={batchId} onChange={(e) => setBatchId(e.target.value)}>
      <option value="">Select Batch</option>
      {batches.map((b) => (
        <option key={b.id} value={b.id}>
          {b.name}
        </option>
      ))}
    </select>

    <button className="primary-btn" onClick={addStudentToBatch}>
      + Add Student
    </button>
  </div>
</div>


<div className="section-card">
  <h2 className="section-title">Remove Student from Batch</h2>

  <div className="form-row">
    <select
      value={removeSelectedStudentId}
      onChange={(e) => setRemoveSelectedStudentId(e.target.value)}
    >
      <option value="">Select Student</option>
      {students.map((s) => (
        <option key={s.id} value={s.id}>
          {s.name} ({s.email})
        </option>
      ))}
    </select>

    <select
      value={removeBatchId}
      onChange={(e) => setRemoveBatchId(e.target.value)}
    >
      <option value="">Select Batch</option>
      {batches.map((b) => (
        <option key={b.id} value={b.id}>
          {b.name}
        </option>
      ))}
    </select>

    <button className="primary-btn" onClick={removeStudentFromBatch}>
      Remove Student
    </button>
  </div>
</div>

      {showEditBatchModal && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Edit Batch</h2>

            <div className="input-group">
              <label>Batch Name</label>
              <input
                type="text"
                value={editBatchName}
                onChange={(e) => setEditBatchName(e.target.value)}
              />
            </div>

            <div className="input-group">
              <label>Description</label>
              <textarea
                value={editBatchDesc}
                onChange={(e) => setEditBatchDesc(e.target.value)}
              />
            </div>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowEditBatchModal(false)}
              >
                Cancel
              </button>

              <button className="btn save-btn" onClick={updateBatch}>
                Update
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AcademicsPage;
