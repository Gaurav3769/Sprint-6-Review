import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./AssignmentsPage.css";
import FilterBar from "../../components/FilterBar";

const AssignmentsPage = () => {
  const [assignments, setAssignments] = useState([]);
  const [loading, setLoading] = useState(true);

  const [search, setSearch] = useState("");
  const [filterType, setFilterType] = useState("ALL");
  const [sort, setSort] = useState("NEWEST");

  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 6;

  const [showModal, setShowModal] = useState(false);

  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [type, setType] = useState("TEXT");
  const [dueDate, setDueDate] = useState("");

  const [pdfFile, setPdfFile] = useState(null);

  const [targetType, setTargetType] = useState("CLASS");
  const [targetId, setTargetId] = useState("");
  const [targets, setTargets] = useState([]);

  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [batches, setBatches] = useState([]);
  const [houses, setHouses] = useState([]);

  const [showEditModal, setShowEditModal] = useState(false);
  const [selectedAssignment, setSelectedAssignment] = useState(null);

  const [editTitle, setEditTitle] = useState("");
  const [editDescription, setEditDescription] = useState("");
  const [editType, setEditType] = useState("TEXT");
  const [editDueDate, setEditDueDate] = useState("");

  const [questions, setQuestions] = useState([]);

  const [qText, setQText] = useState("");
  const [optA, setOptA] = useState("");
  const [optB, setOptB] = useState("");
  const [optC, setOptC] = useState("");
  const [optD, setOptD] = useState("");
  const [correctOpt, setCorrectOpt] = useState("A");

  const [editQuestions, setEditQuestions] = useState([]);

  const [editQText, setEditQText] = useState("");
  const [editOptA, setEditOptA] = useState("");
  const [editOptB, setEditOptB] = useState("");
  const [editOptC, setEditOptC] = useState("");
  const [editOptD, setEditOptD] = useState("");
  const [editCorrectOpt, setEditCorrectOpt] = useState("A");

  const [editPdfFile, setEditPdfFile] = useState(null);

  const fetchAssignments = async () => {
    try {
      setLoading(true);
      const res = await axiosInstance.get("/assignments/teacher/my");
      setAssignments(res.data);
    } catch (err) {
      toast.error("Failed to fetch assignments");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAssignments();
  }, []);

  useEffect(() => {
    setCurrentPage(1);
  }, [search, filterType, sort]);

  const fetchClasses = async () => {
    try {
      const res = await axiosInstance.get("/academic/teacher/classes");
      setClasses(res.data);
    } catch (err) {
      toast.error("Failed to load classes");
    }
  };

  const fetchSections = async () => {
    try {
      const res = await axiosInstance.get("/academic/teacher/sections");
      setSections(res.data);
    } catch (err) {
      toast.error("Failed to load sections");
    }
  };

  const fetchBatches = async () => {
    try {
      const res = await axiosInstance.get("/academic/teacher/batches");
      setBatches(res.data);
    } catch (err) {
      toast.error("Failed to load batches");
    }
  };

  const fetchHouses = async () => {
    try {
      const res = await axiosInstance.get("/academic/teacher/houses");
      setHouses(res.data);
    } catch (err) {
      toast.error("Failed to load houses");
    }
  };

  const openCreateModal = () => {
    setShowModal(true);

    fetchClasses();
    fetchSections();
    fetchBatches();
    fetchHouses();

    setTitle("");
    setDescription("");
    setType("TEXT");
    setDueDate("");
    setTargets([]);
    setTargetType("CLASS");
    setTargetId("");

    setPdfFile(null);

    setQuestions([]);
    setQText("");
    setOptA("");
    setOptB("");
    setOptC("");
    setOptD("");
    setCorrectOpt("A");
  };

  const handleAddTarget = () => {
    if (!targetType || !targetId) {
      toast.error("Please select target type and target value");
      return;
    }

    const exists = targets.some(
      (t) => t.targetType === targetType && t.targetId === Number(targetId)
    );

    if (exists) {
      toast.warning("Target already added");
      return;
    }

    setTargets([
      ...targets,
      {
        targetType: targetType,
        targetId: Number(targetId),
      },
    ]);

    toast.success("Target added ✅");
    setTargetId("");
  };

  const removeTarget = (index) => {
    const updated = [...targets];
    updated.splice(index, 1);
    setTargets(updated);
  };

  const getTargetLabel = (target) => {
    if (target.targetType === "CLASS") {
      const cls = classes.find((c) => c.id === target.targetId);
      return cls ? `CLASS: ${cls.name}` : `CLASS ID: ${target.targetId}`;
    }

    if (target.targetType === "SECTION") {
      const sec = sections.find((s) => s.id === target.targetId);
      return sec ? `SECTION: ${sec.name}` : `SECTION ID: ${target.targetId}`;
    }

    if (target.targetType === "BATCH") {
      const batch = batches.find((b) => b.id === target.targetId);
      return batch ? `BATCH: ${batch.name}` : `BATCH ID: ${target.targetId}`;
    }

    if (target.targetType === "HOUSE") {
      const house = houses.find((h) => h.id === target.targetId);
      return house ? `HOUSE: ${house.name}` : `HOUSE ID: ${target.targetId}`;
    }

    return `${target.targetType}: ${target.targetId}`;
  };

  const renderTargetDropdown = () => {
    if (targetType === "CLASS") {
      return (
        <select value={targetId} onChange={(e) => setTargetId(e.target.value)}>
          <option value="">Select Class</option>
          {classes.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      );
    }

    if (targetType === "SECTION") {
      return (
        <select value={targetId} onChange={(e) => setTargetId(e.target.value)}>
          <option value="">Select Section</option>
          {sections.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name}
            </option>
          ))}
        </select>
      );
    }

    if (targetType === "BATCH") {
      return (
        <select value={targetId} onChange={(e) => setTargetId(e.target.value)}>
          <option value="">Select Batch</option>
          {batches.map((b) => (
            <option key={b.id} value={b.id}>
              {b.name}
            </option>
          ))}
        </select>
      );
    }

    if (targetType === "HOUSE") {
      return (
        <select value={targetId} onChange={(e) => setTargetId(e.target.value)}>
          <option value="">Select House</option>
          {houses.map((h) => (
            <option key={h.id} value={h.id}>
              {h.name}
            </option>
          ))}
        </select>
      );
    }

    return null;
  };

  const addMcqQuestion = () => {
    if (!qText || !optA || !optB || !optC || !optD || !correctOpt) {
      toast.error("Please fill all question fields");
      return;
    }

    const newQ = {
      question: qText,
      optionA: optA,
      optionB: optB,
      optionC: optC,
      optionD: optD,
      correctOption: correctOpt,
    };

    setQuestions([...questions, newQ]);

    setQText("");
    setOptA("");
    setOptB("");
    setOptC("");
    setOptD("");
    setCorrectOpt("A");

    toast.success("Question added ✅");
  };

  const removeQuestion = (index) => {
    const updated = [...questions];
    updated.splice(index, 1);
    setQuestions(updated);
  };

  const addEditMcqQuestion = () => {
    if (
      !editQText ||
      !editOptA ||
      !editOptB ||
      !editOptC ||
      !editOptD ||
      !editCorrectOpt
    ) {
      toast.error("Please fill all MCQ fields");
      return;
    }

    const newQ = {
      question: editQText,
      optionA: editOptA,
      optionB: editOptB,
      optionC: editOptC,
      optionD: editOptD,
      correctOption: editCorrectOpt,
    };

    setEditQuestions([...editQuestions, newQ]);

    setEditQText("");
    setEditOptA("");
    setEditOptB("");
    setEditOptC("");
    setEditOptD("");
    setEditCorrectOpt("A");

    toast.success("Question added ✅");
  };

  const removeEditQuestion = (index) => {
    const updated = [...editQuestions];
    updated.splice(index, 1);
    setEditQuestions(updated);
  };

  const updateEditQuestionField = (index, field, value) => {
    const updated = [...editQuestions];
    updated[index][field] = value;
    setEditQuestions(updated);
  };

  const handleCreateAssignment = async (e) => {
    e.preventDefault();

    if (!title.trim() || !description.trim() || !dueDate || !type) {
      toast.error("All fields are required");
      return;
    }

    if (targets.length === 0) {
      toast.error("Please add at least one target");
      return;
    }

    const selectedDate = new Date(dueDate);
    const today = new Date();

    selectedDate.setHours(0, 0, 0, 0);
    today.setHours(0, 0, 0, 0);

    if (selectedDate < today) {
      toast.error("Due date cannot be before today's date");
      return;
    }

    try {
      if (type === "TEXT") {
        await axiosInstance.post("/assignments/teacher/create", {
          title,
          description,
          type,
          dueDate: new Date(dueDate).toISOString(),
          targets,
        });

        toast.success("Text Assignment created successfully 🎉");
      }

      if (type === "PDF") {
        if (!pdfFile) {
          toast.error("Please upload a PDF file");
          return;
        }

        const requestData = {
          title,
          description,
          type,
          dueDate: new Date(dueDate).toISOString(),
          targets,
        };

        const formData = new FormData();
        formData.append("data", JSON.stringify(requestData));
        formData.append("file", pdfFile);

        await axiosInstance.post("/assignments/teacher/create/pdf", formData, {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        });

        toast.success("PDF Assignment created successfully 🎉");
      }

      if (type === "MCQ") {
        if (questions.length === 0) {
          toast.error("Please add at least one MCQ question");
          return;
        }

        await axiosInstance.post("/assignments/teacher/create/mcq", {
          title,
          description,
          dueDate: new Date(dueDate).toISOString(),
          targets,
          questions,
        });

        toast.success("MCQ Assignment created successfully 🎉");
      }

      setShowModal(false);
      fetchAssignments();
    } catch (err) {
      console.log(err.response?.data);
      toast.error("Failed to create assignment");
    }
  };

  const handleDelete = async (assignmentId) => {
    if (!window.confirm("Are you sure you want to delete this assignment?")) {
      return;
    }

    try {
      await axiosInstance.delete(`/assignments/teacher/${assignmentId}`);
      toast.success("Assignment deleted successfully");
      fetchAssignments();
    } catch (err) {
      toast.error("Failed to delete assignment");
    }
  };

  const openEditModal = async (assignment) => {
    setSelectedAssignment(assignment);

    setEditTitle(assignment.title);
    setEditDescription(assignment.description);
    setEditType(assignment.type);

    const formattedDate = assignment.dueDate
      ? new Date(assignment.dueDate).toISOString().slice(0, 16)
      : "";

    setEditDueDate(formattedDate);

    setEditPdfFile(null);

    setEditQuestions([]);
    setEditQText("");
    setEditOptA("");
    setEditOptB("");
    setEditOptC("");
    setEditOptD("");
    setEditCorrectOpt("A");

    if (assignment.type === "MCQ") {
      try {
        const res = await axiosInstance.get(
          `/assignments/internal/${assignment.id}/mcqs`
        );
        setEditQuestions(res.data || []);
      } catch (err) {
        console.log(err);
        toast.error("Failed to load MCQ questions");
      }
    }

    setShowEditModal(true);
  };

  const handleUpdateAssignment = async (e) => {
    e.preventDefault();

    if (!editTitle.trim() || !editDescription.trim() || !editDueDate) {
      toast.error("All fields are required");
      return;
    }

    const selectedDate = new Date(editDueDate);
    const today = new Date();

    selectedDate.setHours(0, 0, 0, 0);
    today.setHours(0, 0, 0, 0);

    if (selectedDate < today) {
      toast.error("Due date cannot be before today's date");
      return;
    }

    try {
      const oldDueDate = selectedAssignment.dueDate;

      if (editType === "TEXT") {
        await axiosInstance.put(`/assignments/teacher/${selectedAssignment.id}`, {
          title: editTitle,
          description: editDescription,
          type: editType,
          dueDate: new Date(editDueDate).toISOString(),
        });

        toast.success("Text Assignment updated successfully ✅");
      }

      if (editType === "PDF") {
        if (!editPdfFile) {
          toast.error("Please upload PDF file");
          return;
        }

        const requestData = {
          title: editTitle,
          description: editDescription,
          type: editType,
          dueDate: new Date(editDueDate).toISOString(),
        };

        const formData = new FormData();
        formData.append("data", JSON.stringify(requestData));
        formData.append("file", editPdfFile);

        await axiosInstance.put(
          `/assignments/teacher/update/pdf/${selectedAssignment.id}`,
          formData,
          {
            headers: {
              "Content-Type": "multipart/form-data",
            },
          }
        );

        toast.success("PDF Assignment updated successfully ✅");
      }

      if (editType === "MCQ") {
        if (editQuestions.length === 0) {
          toast.error("Please add at least one MCQ question");
          return;
        }

        await axiosInstance.put(
          `/assignments/teacher/update/mcq/${selectedAssignment.id}`,
          {
            title: editTitle,
            description: editDescription,
            dueDate: new Date(editDueDate).toISOString(),
            questions: editQuestions,
          }
        );

        toast.success("MCQ Assignment updated successfully ✅");
      }

      const newDueDate = new Date(editDueDate);
      const oldDate = new Date(oldDueDate);

      if (newDueDate > oldDate) {
        toast.success("Due Date extended successfully ✅");
      }

      setShowEditModal(false);
      setSelectedAssignment(null);
      fetchAssignments();
    } catch (err) {
      console.log(err.response?.data);
      toast.error("Failed to update assignment");
    }
  };

  const filteredAssignments = assignments
    .filter((a) => {
      const matchesSearch = a.title.toLowerCase().includes(search.toLowerCase());
      const matchesType = filterType === "ALL" || a.type === filterType;
      return matchesSearch && matchesType;
    })
    .sort((a, b) => {
      return sort === "NEWEST" ? b.id - a.id : a.id - b.id;
    });

  const totalPages = Math.ceil(filteredAssignments.length / itemsPerPage);

  const paginatedAssignments = filteredAssignments.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage
  );

  return (
    <div className="assignments-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Assignments</h1>
          <p className="page-subtitle">
            Create, manage and assign work to batches, sections or classes
          </p>
        </div>

        <button className="primary-btn" onClick={openCreateModal}>
          + Create Assignment
        </button>
      </div>

      <div className="section-card">
        <h2 className="section-title">My Assignments</h2>

        <FilterBar
          search={search}
          setSearch={setSearch}
          type={filterType}
          setType={setFilterType}
          showStatusFilter={false}
          sort={sort}
          setSort={setSort}
          showSort={true}
        />

        <br />

        {loading ? (
          <p className="loading-text">Loading assignments...</p>
        ) : paginatedAssignments.length === 0 ? (
          <p className="loading-text">No assignments found.</p>
        ) : (
          <>
            <div className="assignment-grid">
              {paginatedAssignments.map((assignment) => {
                const isExpired = new Date(assignment.dueDate) < new Date();

                return (
                  <div className="assignment-card" key={assignment.id}>
                    <h3>{assignment.title}</h3>

                    <br />

                    <h3>{assignment.description}</h3>

                    <p className="meta">
                      Due: {new Date(assignment.dueDate).toLocaleString()}
                    </p>

                    <p className="meta">
                      Type: <span className="badge">{assignment.type}</span>
                    </p>

                    <p className="meta">
                      Status:{" "}
                      {isExpired ? (
                        <span className="badge expired">Expired</span>
                      ) : (
                        <span className="badge green">Active</span>
                      )}
                    </p>

                    <div className="btn-group">
                      <button
                        className="btn edit-btn"
                        onClick={() => openEditModal(assignment)}
                      >
                        Edit
                      </button>

                      <button
                        className="btn delete-btn"
                        onClick={() => handleDelete(assignment.id)}
                      >
                        Delete
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>

            {totalPages > 1 && (
              <div className="pagination">
                <button
                  className="page-btn"
                  disabled={currentPage === 1}
                  onClick={() => setCurrentPage((prev) => prev - 1)}
                >
                  Prev
                </button>

                <span className="page-info">
                  Page {currentPage} of {totalPages}
                </span>

                <button
                  className="page-btn"
                  disabled={currentPage === totalPages}
                  onClick={() => setCurrentPage((prev) => prev + 1)}
                >
                  Next
                </button>
              </div>
            )}
          </>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Create Assignment</h2>
            <p className="modal-subtitle">
              Create professional assignments for your students
            </p>

            <form onSubmit={handleCreateAssignment} className="modal-form">
              <div className="input-group">
                <label>Title</label>
                <input
                  type="text"
                  placeholder="Assignment Title"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                />
              </div>

              <div className="input-group">
                <label>Description</label>
                <textarea
                  placeholder="Assignment Description"
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                />
              </div>

              <div className="input-group">
                <label htmlFor="assignmentType">Assignment Type</label>

                <select
                  id="assignmentType"
                  value={type}
                  onChange={(e) => setType(e.target.value)}
                >
                  <option value="TEXT">TEXT</option>
                  <option value="PDF">PDF</option>
                  <option value="MCQ">MCQ</option>
                </select>
              </div>

              <div className="input-group">
                <label>Due Date</label>
                <input
                  type="datetime-local"
                  value={dueDate}
                  onChange={(e) => setDueDate(e.target.value)}
                />
              </div>

              {type === "PDF" && (
                <div className="input-group">
                  <label>Upload PDF File</label>
                  <input
                    type="file"
                    accept="application/pdf"
                    onChange={(e) => setPdfFile(e.target.files[0])}
                  />
                </div>
              )}

              <div className="targets-box">
                <h3 className="target-title">Assignment Targets</h3>

                <div className="target-row">
                  <div className="input-group">
                    <label>Target Type</label>
                    <select
                      value={targetType}
                      onChange={(e) => {
                        setTargetType(e.target.value);
                        setTargetId("");
                      }}
                    >
                      <option value="CLASS">CLASS</option>
                      <option value="SECTION">SECTION</option>
                      <option value="BATCH">BATCH</option>
                      <option value="HOUSE">HOUSE</option>
                    </select>
                  </div>

                  <div className="input-group">
                    <label>Target</label>
                    {renderTargetDropdown()}
                  </div>
                </div>

                <button
                  type="button"
                  className="add-target-btn"
                  onClick={handleAddTarget}
                >
                  + Add Target
                </button>

                {targets.length > 0 && (
                  <div className="target-list">
                    {targets.map((t, index) => (
                      <div className="target-item" key={index}>
                        <p>{getTargetLabel(t)}</p>

                        <button
                          type="button"
                          className="remove-target-btn"
                          onClick={() => removeTarget(index)}
                        >
                          Remove
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {type === "MCQ" && (
                <div className="targets-box">
                  <h3 className="target-title">MCQ Questions</h3>

                  <div className="input-group">
                    <label>Question</label>
                    <input
                      type="text"
                      value={qText}
                      onChange={(e) => setQText(e.target.value)}
                      placeholder="Enter question"
                    />
                  </div>

                  <div className="input-group">
                    <label>Option A</label>
                    <input
                      type="text"
                      value={optA}
                      onChange={(e) => setOptA(e.target.value)}
                      placeholder="Option A"
                    />
                  </div>

                  <div className="input-group">
                    <label>Option B</label>
                    <input
                      type="text"
                      value={optB}
                      onChange={(e) => setOptB(e.target.value)}
                      placeholder="Option B"
                    />
                  </div>

                  <div className="input-group">
                    <label>Option C</label>
                    <input
                      type="text"
                      value={optC}
                      onChange={(e) => setOptC(e.target.value)}
                      placeholder="Option C"
                    />
                  </div>

                  <div className="input-group">
                    <label>Option D</label>
                    <input
                      type="text"
                      value={optD}
                      onChange={(e) => setOptD(e.target.value)}
                      placeholder="Option D"
                    />
                  </div>

                  <div className="input-group">
                    <label>Correct Option</label>
                    <select
                      value={correctOpt}
                      onChange={(e) => setCorrectOpt(e.target.value)}
                    >
                      <option value="A">A</option>
                      <option value="B">B</option>
                      <option value="C">C</option>
                      <option value="D">D</option>
                    </select>
                  </div>

                  <button
                    type="button"
                    className="add-target-btn"
                    onClick={addMcqQuestion}
                  >
                    + Add Question
                  </button>

                  {questions.length > 0 && (
                    <div className="target-list">
                      {questions.map((q, index) => (
                        <div className="target-item" key={index}>
                          <p>
                            {index + 1}. {q.question} (Correct:{" "}
                            {q.correctOption})
                          </p>

                          <button
                            type="button"
                            className="remove-target-btn"
                            onClick={() => removeQuestion(index)}
                          >
                            Remove
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn cancel-btn"
                  onClick={() => setShowModal(false)}
                >
                  Cancel
                </button>

                <button type="submit" className="btn save-btn">
                  Create
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showEditModal && selectedAssignment && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Edit Assignment</h2>
            <p className="modal-subtitle">
              Update assignment details and save changes
            </p>

            <form onSubmit={handleUpdateAssignment} className="modal-form">
              <div className="input-group">
                <label>Title</label>
                <input
                  type="text"
                  value={editTitle}
                  onChange={(e) => setEditTitle(e.target.value)}
                />
              </div>

              <div className="input-group">
                <label>Description</label>
                <textarea
                  value={editDescription}
                  onChange={(e) => setEditDescription(e.target.value)}
                />
              </div>

              <div className="input-group">
                <label>Assignment Type</label>
                <select
                  value={editType}
                  onChange={(e) => setEditType(e.target.value)}
                >
                  <option value="TEXT">TEXT</option>
                  <option value="PDF">PDF</option>
                  <option value="MCQ">MCQ</option>
                </select>
              </div>

              <div className="input-group">
                <label>Due Date</label>
                <input
                  type="datetime-local"
                  value={editDueDate}
                  onChange={(e) => setEditDueDate(e.target.value)}
                />
              </div>

              {editType === "PDF" && (
                <div className="input-group">
                  <label>Upload New PDF</label>
                  <input
                    type="file"
                    accept="application/pdf"
                    onChange={(e) => setEditPdfFile(e.target.files[0])}
                  />
                </div>
              )}

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn cancel-btn"
                  onClick={() => setShowEditModal(false)}
                >
                  Cancel
                </button>

                <button type="submit" className="btn save-btn">
                  Update
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default AssignmentsPage;
