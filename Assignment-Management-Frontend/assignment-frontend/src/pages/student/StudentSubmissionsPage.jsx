import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./StudentSubmissionsPage.css";
import FilterBar from "../../components/FilterBar";

const StudentSubmissionsPage = () => {
  const [submissions, setSubmissions] = useState([]);
  const [loading, setLoading] = useState(true);

  const [assignmentMap, setAssignmentMap] = useState({});
  const [evaluationMap, setEvaluationMap] = useState({});

  const [showEvalModal, setShowEvalModal] = useState(false);
  const [selectedEval, setSelectedEval] = useState(null);

  const [search, setSearch] = useState("");
  const [type, setType] = useState("ALL");
  const [sort, setSort] = useState("NEWEST");

  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 6;

  const fetchMySubmissions = async (showLoader = false) => {
    try {
      if (showLoader) setLoading(true);

      const res = await axiosInstance.get("/submissions/student/my");
      const submissionsData = res.data;

      setSubmissions(submissionsData);

      const assignmentTemp = {};
      const evaluationTemp = {};

      await Promise.all(
        submissionsData.map(async (sub) => {
          try {
            const assignmentRes = await axiosInstance.get(
              `/assignments/internal/${sub.assignmentId}`
            );
            assignmentTemp[sub.assignmentId] = assignmentRes.data;
          } catch (err) {
            assignmentTemp[sub.assignmentId] = null;
          }

          try {
            const evalRes = await axiosInstance.get(
              `/evaluations/student/submission/${sub.id}`
            );
            evaluationTemp[sub.id] = evalRes.data;
          } catch (err) {
            evaluationTemp[sub.id] = null;
          }
        })
      );

      setAssignmentMap(assignmentTemp);
      setEvaluationMap(evaluationTemp);
    } catch (err) {
      toast.error("Failed to fetch submissions");
    } finally {
      if (showLoader) setLoading(false);
    }
  };

  useEffect(() => {
    fetchMySubmissions(true);

    const interval = setInterval(() => {
      fetchMySubmissions(false);
    }, 5000);

    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    setCurrentPage(1);
  }, [search, type, status, sort]);

  const viewEvaluation = async (submissionId) => {
    try {
      const res = await axiosInstance.get(
        `/evaluations/student/submission/${submissionId}`
      );

      setSelectedEval(res.data);
      setShowEvalModal(true);
    } catch (err) {
      if (err.response?.status === 404) {
        toast.info("Evaluation is not ready yet. Please wait...");
      } else {
        toast.error("Failed to fetch evaluation");
      }
    }
  };

  const viewSubmittedFile = (fileName) => {
    if (!fileName) {
      toast.error("No file found");
      return;
    }

    window.open(`http://localhost:8080/submissions/files/${fileName}`, "_blank");
  };

  const filteredSubmissions = submissions
    .filter((sub) => {
      const assignment = assignmentMap[sub.assignmentId];
      const evaluation = evaluationMap[sub.id];

      const title = assignment?.title || "";

      const matchesSearch = title
        .toLowerCase()
        .includes(search.toLowerCase());

      const matchesType =
        type === "ALL" ||
        (type === "PDF" && sub.submissionType === "FILE") ||
        sub.submissionType === type;

      

      return matchesSearch && matchesType ;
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
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Submissions</h1>
          <p className="page-subtitle">
            Track your submitted assignments and evaluation results
          </p>
        </div>
      </div>

     
   <FilterBar
  search={search}
  setSearch={setSearch}
  type={type}
  setType={setType}
  sort={sort}
  setSort={setSort}
  showSort={true}
/>


      <br />

      <div className="section-card">
        <h2 className="section-title">Submission History</h2>

        {loading ? (
          <p className="loading-text">Loading submissions...</p>
        ) : paginatedSubmissions.length === 0 ? (
          <p className="loading-text">No submissions found.</p>
        ) : (
          <>
            <div className="submission-grid">
              {paginatedSubmissions.map((sub) => {
                const evaluation = evaluationMap[sub.id];
                const assignment = assignmentMap[sub.assignmentId];

                const displayType =
                  sub.submissionType === "FILE" ? "PDF" : sub.submissionType;

                return (
                  <div className="submission-card" key={sub.id}>
                    <h3>{assignment ? assignment.title : "Assignment"}</h3>

                    <p className="meta">
                      Submitted At:{" "}
                      {sub.submittedAt
                        ? new Date(sub.submittedAt).toLocaleString()
                        : "N/A"}
                    </p>

                    {assignment?.dueDate && (
                      <p className="meta">
                        Due Date:{" "}
                        {new Date(assignment.dueDate).toLocaleString()}
                      </p>
                    )}

                    <p className="meta">
                      Type: <span className="badge">{displayType || "N/A"}</span>
                    </p>

                    <p className="meta">
                      Evaluation:{" "}
                      {evaluation ? (
                        <span className="badge green">
                          {evaluation.status || "EVALUATED"}
                        </span>
                      ) : (
                        <span className="badge red">PENDING</span>
                      )}
                    </p>

                    {sub.submissionType === "MCQ" && evaluation && (
                      <p className="meta">
                        Score:{" "}
                        <span className="badge green">
                          {evaluation.marksObtained}/{evaluation.totalMarks}
                        </span>
                      </p>
                    )}

                    <div className="btn-group">
                      {sub.submissionType === "FILE" && sub.fileName && (
                        <button
                          className="btn view-btn"
                          onClick={() => viewSubmittedFile(sub.fileName)}
                        >
                          View File
                        </button>
                      )}

                      <button
                        className="btn eval-btn"
                        onClick={() => viewEvaluation(sub.id)}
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

      {showEvalModal && selectedEval && (
        <div className="modal-overlay">
          <div className="modal-box">
            <h2>Evaluation Details</h2>

            <p>
              <b>Status:</b> {selectedEval.status}
            </p>

            <p>
              <b>Marks:</b> {selectedEval.marksObtained ?? "N/A"} /{" "}
              {selectedEval.totalMarks ?? "N/A"}
            </p>

            <p>
              <b>Feedback:</b>{" "}
              {selectedEval.feedback ? selectedEval.feedback : "No feedback yet"}
            </p>

            <div className="modal-actions">
              <button
                className="btn cancel-btn"
                onClick={() => setShowEvalModal(false)}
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

export default StudentSubmissionsPage;
