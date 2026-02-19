import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./TeacherSubmissionsPage.css";

import FilterBar from "../../components/FilterBar";

const TeacherSubmissionsPage = () => {
  const [submissions, setSubmissions] = useState([]);
  const [loading, setLoading] = useState(true);

  const [assignmentMap, setAssignmentMap] = useState({});
  const [studentMap, setStudentMap] = useState({});
  const [evaluationMap, setEvaluationMap] = useState({});

  const [showViewModal, setShowViewModal] = useState(false);
  const [viewEvaluation, setViewEvaluation] = useState(null);

  const [showEvalModal, setShowEvalModal] = useState(false);
  const [selectedSubmission, setSelectedSubmission] = useState(null);

  const [marksObtained, setMarksObtained] = useState("");
  const [totalMarks, setTotalMarks] = useState("");
  const [feedback, setFeedback] = useState("");

  const [search, setSearch] = useState("");
  const [type, setType] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [sort, setSort] = useState("NEWEST");

  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 6;

  const fetchSubmissions = async () => {
    try {
      setLoading(true);

      const res = await axiosInstance.get("/submissions/teacher/my");
      setSubmissions(res.data);

      await fetchExtraData(res.data);
    } catch (err) {
      toast.error("Failed to fetch submissions");
    } finally {
      setLoading(false);
    }
  };

  const fetchExtraData = async (submissionList) => {
    try {
      const assignmentIds = [
        ...new Set(submissionList.map((s) => s.assignmentId)),
      ];
      const studentIds = [...new Set(submissionList.map((s) => s.studentId))];

      const assignmentPromises = assignmentIds.map((id) =>
        axiosInstance.get(`/assignments/internal/${id}`)
      );

      const assignmentResults = await Promise.allSettled(assignmentPromises);

      const newAssignmentMap = {};
      assignmentResults.forEach((res) => {
        if (res.status === "fulfilled") {
          newAssignmentMap[res.value.data.id] = res.value.data;
        }
      });

      setAssignmentMap(newAssignmentMap);

      const studentPromises = studentIds.map((id) =>
        axiosInstance.get(`/users/${id}`)
      );

      const studentResults = await Promise.allSettled(studentPromises);

      const newStudentMap = {};
      studentResults.forEach((res) => {
        if (res.status === "fulfilled") {
          newStudentMap[res.value.data.id] = res.value.data;
        }
      });

      setStudentMap(newStudentMap);

      const evalPromises = submissionList.map((s) =>
        axiosInstance.get(`/evaluations/teacher/submission/${s.id}`)
      );

      const evalResults = await Promise.allSettled(evalPromises);

      const newEvalMap = {};
      evalResults.forEach((res) => {
        if (res.status === "fulfilled") {
          newEvalMap[res.value.data.submissionId] = res.value.data;
        }
      });

      setEvaluationMap(newEvalMap);
    } catch (err) {
      console.log(err);
    }
  };

  useEffect(() => {
    fetchSubmissions();
  }, []);

  useEffect(() => {
    setCurrentPage(1);
  }, [search, type, status, sort]);

  const openEvaluationModal = (submission) => {
    setSelectedSubmission(submission);
    setMarksObtained("");
    setTotalMarks("");
    setFeedback("");
    setShowEvalModal(true);
  };

  const submitEvaluation = async () => {
    if (!marksObtained || !totalMarks) {
      toast.error("Marks Obtained and Total Marks are required");
      return;
    }

    if (Number(marksObtained) > Number(totalMarks)) {
      toast.error("Marks obtained cannot be greater than total marks");
      return;
    }

    try {
      await axiosInstance.post("/evaluations/teacher/manual", {
        submissionId: selectedSubmission.id,
        marksObtained: Number(marksObtained),
        totalMarks: Number(totalMarks),
        feedback: feedback,
      });

      toast.success("Evaluation submitted successfully ✅");

      setShowEvalModal(false);
      setSelectedSubmission(null);

      fetchSubmissions();
    } catch (err) {
      toast.error("Failed to evaluate submission");
    }
  };

  const openViewEvaluation = async (submissionId) => {
    try {
      const res = await axiosInstance.get(
        `/evaluations/teacher/submission/${submissionId}`
      );

      setViewEvaluation(res.data);
      setShowViewModal(true);
    } catch (err) {
      console.log("Evaluation Error:", err);

      if (err.response?.status === 404) {
        toast.error("Evaluation not found");
      } else {
        toast.error("Failed to fetch evaluation");
      }
    }
  };

  const filteredSubmissions = submissions
    .filter((sub) => {
      const assignment = assignmentMap[sub.assignmentId];
      const student = studentMap[sub.studentId];
      const evaluation = evaluationMap[sub.id];

      const assignmentTitle = assignment?.title || "";
      const studentName = student?.name || "";

      const matchesSearch =
        assignmentTitle.toLowerCase().includes(search.toLowerCase()) ||
        studentName.toLowerCase().includes(search.toLowerCase());

const matchesType =
  type === "ALL" ||
  (type === "PDF" && sub.submissionType === "FILE") ||
  sub.submissionType === type;

      const matchesStatus =
        status === "ALL" ||
        (status === "PENDING" && !evaluation) ||
        (status === "EVALUATED" && evaluation);

      return matchesSearch && matchesType && matchesStatus;
    })
    .sort((a, b) => {
  const dateA = a.submittedAt ? new Date(a.submittedAt).getTime() : 0;
  const dateB = b.submittedAt ? new Date(b.submittedAt).getTime() : 0;

  return sort === "NEWEST" ? dateB - dateA : dateA - dateB;
});

  const totalPages = Math.ceil(filteredSubmissions.length / itemsPerPage);

  const paginatedSubmissions = filteredSubmissions.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage
  );

  return (
    <div className="submissions-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Submissions</h1>
          <p className="page-subtitle">
            Track and evaluate student submissions
          </p>
        </div>
      </div>

      <FilterBar
        search={search}
        setSearch={setSearch}
        type={type}
        setType={setType}
        status={status}
        setStatus={setStatus}
        showStatusFilter={true}
        statusOptions={["ALL", "PENDING", "EVALUATED"]}
        sort={sort}
        setSort={setSort}
        showSort={true}
      />

      <br />

      <div className="section-card">
        <h2 className="section-title">Student Submissions</h2>

        {loading ? (
          <p className="loading-text">Loading submissions...</p>
        ) : paginatedSubmissions.length === 0 ? (
          <p className="loading-text">No submissions found.</p>
        ) : (
          <>
            <div className="submission-grid">
              {paginatedSubmissions.map((sub) => {
                const assignment = assignmentMap[sub.assignmentId];
                const student = studentMap[sub.studentId];
                const evaluation = evaluationMap[sub.id];

                return (
                  <div className="submission-card" key={sub.id}>
                    <h3 className="submission-title">
                      {assignment ? assignment.title : "Loading Assignment..."}
                    </h3>

                    <p className="meta">
                      Student:{" "}
                      <b>
                        {student
                          ? student.name
                          : `Student ID: ${sub.studentId}`}
                      </b>
                    </p>

                    <p className="meta">
                      Submitted At:{" "}
                      <b>
                        {sub.submittedAt
                          ? new Date(sub.submittedAt).toLocaleString()
                          : "N/A"}
                      </b>
                    </p>

                    <p className="meta">
                      Type:{" "}
                      <span className="badge default">
                        {sub.submissionType}
                      </span>
                    </p>

                    <p className="meta">
                      Status:{" "}
                      {evaluation ? (
                        <span className="badge green">EVALUATED</span>
                      ) : (
                        <span className="badge red">PENDING</span>
                      )}
                    </p>

                    {sub.submissionType === "MCQ" && evaluation && (
                      <p className="meta">
                        Score:{" "}
                        <b>
                          {evaluation.marksObtained} / {evaluation.totalMarks}
                        </b>
                      </p>
                    )}

                    {sub.fileUrl && (
                      <a
                        href={`http://localhost:8080${sub.fileUrl}`}
                        target="_blank"
                        rel="noreferrer"
                        className="download-link"
                      >
                        📄 View Submission File
                      </a>
                    )}

                    {sub.textAnswer && (
                      <div className="text-answer-box">
                        <p className="text-answer-title">Text Answer:</p>
                        <p className="text-answer">{sub.textAnswer}</p>
                      </div>
                    )}

                    <div className="btn-group">
                      {sub.submissionType !== "MCQ" && (
                        <button
                          className="btn eval-btn"
                          onClick={() => openEvaluationModal(sub)}
                        >
                          Evaluate
                        </button>
                      )}

                      <button
                        className="btn view-btn"
                        onClick={() => openViewEvaluation(sub.id)}
                      >
                        View Evaluation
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

      {showEvalModal && selectedSubmission && (
        <div className="submissions-modal-overlay">
          <div className="submissions-modal-box">
            <h2>Manual Evaluation</h2>

            <p className="modal-subtitle">
              Assignment:{" "}
              <b>
                {assignmentMap[selectedSubmission.assignmentId]?.title ||
                  "Loading..."}
              </b>
            </p>

            <div className="input-group">
              <label>Marks Obtained</label>
              <input
                type="number"
                value={marksObtained}
                onChange={(e) => setMarksObtained(e.target.value)}
                placeholder="Enter marks obtained"
              />
            </div>

            <div className="input-group">
              <label>Total Marks</label>
              <input
                type="number"
                value={totalMarks}
                onChange={(e) => setTotalMarks(e.target.value)}
                placeholder="Enter total marks"
              />
            </div>

            <div className="input-group">
              <label>Feedback</label>
              <textarea
                value={feedback}
                onChange={(e) => setFeedback(e.target.value)}
                placeholder="Enter feedback"
              />
            </div>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowEvalModal(false)}
              >
                Cancel
              </button>

              <button className="btn save-btn" onClick={submitEvaluation}>
                Submit Evaluation
              </button>
            </div>
          </div>
        </div>
      )}

      {showViewModal && viewEvaluation && (
        <div className="submissions-modal-overlay">
          <div className="submissions-modal-box">
            <h2>Evaluation Details</h2>

            <p>
              <b>Status:</b> {viewEvaluation.status}
            </p>
            <p>
              <b>Marks:</b> {viewEvaluation.marksObtained} /{" "}
              {viewEvaluation.totalMarks}
            </p>
            <p>
              <b>Feedback:</b> {viewEvaluation.feedback || "No feedback"}
            </p>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowViewModal(false)}
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TeacherSubmissionsPage;
