import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./TeacherStudentSubmissionsPage.css";

import FilterBar from "../../components/FilterBar";

const TeacherStudentSubmissionsPage = () => {
  const [studentSearch, setStudentSearch] = useState("");
  const [studentResults, setStudentResults] = useState([]);
  const [selectedStudent, setSelectedStudent] = useState(null);

  const [submissions, setSubmissions] = useState([]);
  const [loading, setLoading] = useState(false);

  const [assignmentMap, setAssignmentMap] = useState({});
  const [evaluationMap, setEvaluationMap] = useState({});

  const [showViewModal, setShowViewModal] = useState(false);
  const [viewEvaluation, setViewEvaluation] = useState(null);

  const [search, setSearch] = useState("");
  const [type, setType] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [sort, setSort] = useState("NEWEST");

  const searchStudents = async () => {
    if (!studentSearch.trim()) {
      toast.error("Enter student name to search");
      return;
    }

    try {
      const res = await axiosInstance.get(
        `/users/search?name=${studentSearch}`
      );

      setStudentResults(res.data);
    } catch (err) {
      toast.error("Failed to search students");
    }
  };

  const handleSelectStudent = async (student) => {
    setSelectedStudent(student);
    setStudentResults([]);
    setStudentSearch(student.name);

    await fetchStudentSubmissions(student.id);
  };

  const fetchStudentSubmissions = async (studentId) => {
    try {
      setLoading(true);

      const res = await axiosInstance.get(
        `/submissions/student/teacher/student/${studentId}`
      );

      setSubmissions(res.data);

      await fetchExtraData(res.data);
    } catch (err) {
      toast.error("Failed to fetch student submissions");
    } finally {
      setLoading(false);
    }
  };

  const fetchExtraData = async (submissionList) => {
    try {
      const assignmentIds = [
        ...new Set(submissionList.map((s) => s.assignmentId)),
      ];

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

  const openViewEvaluation = async (submissionId) => {
    try {
      const res = await axiosInstance.get(
        `/evaluations/teacher/submission/${submissionId}`
      );

      setViewEvaluation(res.data);
      setShowViewModal(true);
    } catch (err) {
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
      const evaluation = evaluationMap[sub.id];

      const assignmentTitle = assignment?.title || "";

      const matchesSearch = assignmentTitle
        .toLowerCase()
        .includes(search.toLowerCase());

      const matchesType = type === "ALL" || sub.submissionType === type;

      const matchesStatus =
        status === "ALL" ||
        (status === "PENDING" && !evaluation) ||
        (status === "EVALUATED" && evaluation);

      return matchesSearch && matchesType && matchesStatus;
    })
    .sort((a, b) => {
      const dateA = new Date(a.submittedAt);
      const dateB = new Date(b.submittedAt);

      return sort === "NEWEST" ? dateB - dateA : dateA - dateB;
    });

  return (
    <div className="teacher-student-submissions-page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Student Submissions</h1>
          <p className="page-subtitle">
            Search a student and view all their submissions
          </p>
        </div>
      </div>

      <div className="section-card">
        <h2 className="section-title">Search Student</h2>

        <div className="student-search-box">
          <input
            type="text"
            placeholder="Enter student name..."
            value={studentSearch}
            onChange={(e) => setStudentSearch(e.target.value)}
          />

          <button className="btn search-btn" onClick={searchStudents}>
            Search
          </button>
        </div>

        {studentResults.length > 0 && (
          <div className="student-results">
            {studentResults.map((s) => (
              <div
                key={s.id}
                className="student-result-item"
                onClick={() => handleSelectStudent(s)}
              >
                <b>{s.name}</b>
                <p>{s.email}</p>
              </div>
            ))}
          </div>
        )}

        {selectedStudent && (
          <div className="selected-student-box">
            <h3>Selected Student:</h3>
            <p>
              <b>{selectedStudent.name}</b> ({selectedStudent.email})
            </p>
          </div>
        )}
      </div>

      {selectedStudent && (
        <>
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
        </>
      )}

      {selectedStudent && (
        <div className="section-card">
          <h2 className="section-title">Submission List</h2>

          {loading ? (
            <p className="loading-text">Loading submissions...</p>
          ) : filteredSubmissions.length === 0 ? (
            <p className="loading-text">No submissions found.</p>
          ) : (
            <div className="submission-grid">
              {filteredSubmissions.map((sub) => {
                const assignment = assignmentMap[sub.assignmentId];
                const evaluation = evaluationMap[sub.id];

                return (
                  <div className="submission-card" key={sub.id}>
                    <h3 className="submission-title">
                      {assignment ? assignment.title : "Assignment"}
                    </h3>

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
                      <span className="badge default">{sub.submissionType}</span>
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
          )}
        </div>
      )}

      {showViewModal && viewEvaluation && (
        <div className="modal-overlay">
          <div className="modal-box">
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

export default TeacherStudentSubmissionsPage;
