import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./StudentAssignmentsPage.css";
import FilterBar from "../../components/FilterBar";
import { useNavigate } from "react-router-dom";

const StudentAssignmentsPage = () => {
  const navigate = useNavigate();

  const [assignments, setAssignments] = useState([]);
  const [loading, setLoading] = useState(true);

  const [pending, setPending] = useState(null);

  const [submissionMap, setSubmissionMap] = useState({});

  const [search, setSearch] = useState("");
  const [type, setType] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [sort, setSort] = useState("NEWEST");

  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 6;

  const [showModal, setShowModal] = useState(false);
  const [selectedAssignment, setSelectedAssignment] = useState(null);

  const [textAnswer, setTextAnswer] = useState("");
  const [file, setFile] = useState(null);

  const checkStudentProfile = async () => {
    try {
      const userId = localStorage.getItem("userId");

      await axiosInstance.get(`/academic/student/${userId}/profile`);

      setPending(false);
      return true;
    } catch (err) {
      if (err.response?.status === 404) {
        setPending(true);
        return false;
      } else {
        console.log("Failed to verify profile");
        return false;
      }
    }
  };

  const fetchAssignments = async () => {
    try {
      setLoading(true);

      const profileExists = await checkStudentProfile();

      if (!profileExists) {
        setAssignments([]);
        setSubmissionMap({});
        return;
      }

      const res = await axiosInstance.get("/assignments/student/my");
      setAssignments(res.data);

      const map = {};

      await Promise.all(
        res.data.map(async (a) => {
          try {
            const subRes = await axiosInstance.get(
              `/submissions/student/assignment/${a.id}`
            );
            map[a.id] = subRes.data;
          } catch (err) {
            map[a.id] = null;
          }
        })
      );

      setSubmissionMap(map);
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
  }, [search, type, status, sort]);

  const openSubmitModal = async (assignment) => {
    if (assignment.type === "MCQ") {
      navigate(`/student/attempt-mcq/${assignment.id}`);
      return;
    }

    setSelectedAssignment(assignment);
    setTextAnswer("");
    setFile(null);
    setShowModal(true);
  };

  const submitTextAssignment = async () => {
    if (!textAnswer.trim()) {
      toast.error("Please enter your answer");
      return;
    }

    try {
      const res = await axiosInstance.post("/submissions/student/submit/text", {
        assignmentId: selectedAssignment.id,
        textAnswer: textAnswer,
      });

      toast.success("Assignment submitted successfully ✅");

      setSubmissionMap((prev) => ({
        ...prev,
        [selectedAssignment.id]: res.data,
      }));

      setShowModal(false);
    } catch (err) {
      toast.error("Failed to submit assignment");
    }
  };

  const submitFileAssignment = async () => {
    if (!file) {
      toast.error("Please upload a file");
      return;
    }

    try {
      const formData = new FormData();
      formData.append("assignmentId", selectedAssignment.id);
      formData.append("file", file);

      const res = await axiosInstance.post(
        "/submissions/student/submit/file",
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );

      toast.success("File submitted successfully ✅");

      setSubmissionMap((prev) => ({
        ...prev,
        [selectedAssignment.id]: res.data,
      }));

      setShowModal(false);
    } catch (err) {
      toast.error("Failed to submit file");
    }
  };

  const openPdf = (assignment) => {
    if (!assignment.fileName) {
      toast.error("No PDF file available");
      return;
    }

    window.open(
      `http://localhost:8080/assignments/files/${assignment.fileName}`,
      "_blank"
    );
  };

  const filteredAssignments = assignments
    .filter((a) => {
      const matchesSearch = a.title
        .toLowerCase()
        .includes(search.toLowerCase());

      const matchesType = type === "ALL" || a.type === type;

      const submission = submissionMap[a.id];

      const matchesStatus =
        status === "ALL" ||
        (status === "SUBMITTED" && submission) ||
        (status === "NOT_SUBMITTED" && !submission);

      return matchesSearch && matchesType && matchesStatus;
    })
    .sort((a, b) => {
      const dateA = new Date(a.createdAt);
      const dateB = new Date(b.createdAt);

      return sort === "NEWEST" ? dateB - dateA : dateA - dateB;
    });

  const totalPages = Math.ceil(filteredAssignments.length / itemsPerPage);

  const paginatedAssignments = filteredAssignments.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage
  );

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Assignments</h1>
          <p className="page-subtitle">
            View your assignments and submit your work
          </p>
        </div>
      </div>

      {!loading && pending && (
        <div className="pending-box">
          <h2>⏳ Profile Not Assigned Yet</h2>
          <p>
            Please wait for the teacher to assign you a <b>Class</b>,{" "}
            <b>Section</b>, <b>House</b> and <b>Batch</b>.
          </p>
        </div>
      )}

      {!pending && (
        <div className="section-card">
          <h2 className="section-title">Available Assignments</h2>

          <FilterBar
            search={search}
            setSearch={setSearch}
            type={type}
            setType={setType}
            status={status}
            setStatus={setStatus}
            showStatusFilter={true}
            statusOptions={["ALL", "SUBMITTED", "NOT_SUBMITTED"]}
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
                {paginatedAssignments.map((a) => {
                  const submission = submissionMap[a.id];
                  const isExpired = new Date(a.dueDate) < new Date();

                  return (
                    <div className="assignment-card" key={a.id}>
                      <h3>{a.title}</h3>

                      <p className="meta">
                        Due: {new Date(a.dueDate).toLocaleString()}
                      </p>

                      <p className="meta">
                        Type: <span className="badge">{a.type}</span>
                      </p>

                      <p className="meta">
                        Status:{" "}
                        {submission ? (
                          <span className="badge green">Submitted</span>
                        ) : isExpired ? (
                          <span className="badge expired">Expired</span>
                        ) : (
                          <span className="badge red">Not Submitted</span>
                        )}
                      </p>

                      <div className="btn-group">
                        {a.type === "PDF" && (
                          <button
                            className="btn view-btn"
                            onClick={() => openPdf(a)}
                          >
                            View PDF
                          </button>
                        )}

                        {!submission && !isExpired && (
                          <button
                            className="btn submit-btn"
                            onClick={() => openSubmitModal(a)}
                          >
                            Submit
                          </button>
                        )}

                        {!submission && isExpired && (
                          <button className="btn expired-btn" disabled>
                            Expired
                          </button>
                        )}

                        {submission && (
                          <button className="btn submitted-btn" disabled>
                            Submitted
                          </button>
                        )}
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
      )}

      {showModal && selectedAssignment && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Submit Assignment</h2>
            <p className="modal-subtitle">{selectedAssignment.title}</p>

            {selectedAssignment.type === "TEXT" && (
              <>
                <div className="input-group">
                  <label>Your Answer</label>
                  <textarea
                    placeholder="Write your answer here..."
                    value={textAnswer}
                    onChange={(e) => setTextAnswer(e.target.value)}
                  />
                </div>

                <div className="modal-actions">
                  <button
                    className="btn cancel-btn"
                    onClick={() => setShowModal(false)}
                  >
                    Cancel
                  </button>

                  <button
                    className="btn save-btn"
                    onClick={submitTextAssignment}
                  >
                    Submit
                  </button>
                </div>
              </>
            )}

=            {selectedAssignment.type === "PDF" && (
              <>
                <div className="input-group">
                  <label>Upload File</label>
                  <input
                    type="file"
                    onChange={(e) => setFile(e.target.files[0])}
                  />
                </div>

                <div className="modal-actions">
                  <button
                    className="btn cancel-btn"
                    onClick={() => setShowModal(false)}
                  >
                    Cancel
                  </button>

                  <button
                    className="btn save-btn"
                    onClick={submitFileAssignment}
                  >
                    Submit File
                  </button>
                </div>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default StudentAssignmentsPage;
