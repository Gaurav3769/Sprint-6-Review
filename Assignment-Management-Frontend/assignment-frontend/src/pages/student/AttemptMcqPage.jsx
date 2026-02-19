import { useEffect, useState, useRef } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import "./AttemptMcqPage.css";

const AttemptMcqPage = () => {
  const { assignmentId } = useParams();
  const navigate = useNavigate();

  const [questions, setQuestions] = useState([]);
  const [answers, setAnswers] = useState({});
  const [loading, setLoading] = useState(true);

  const [timeLeft, setTimeLeft] = useState(300); 
  const [isSubmitting, setIsSubmitting] = useState(false);

  const timerRef = useRef(null);
  const submittedRef = useRef(false);

  const storageKey = `mcq_end_time_${assignmentId}`;

  const fetchQuestions = async () => {
    try {
      setLoading(true);

      const res = await axiosInstance.get(
        `/assignments/internal/${assignmentId}/mcqs`
      );

      setQuestions(res.data);
    } catch (err) {
      toast.error("Failed to load MCQ questions");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchQuestions();
  }, []);


  useEffect(() => {
  window.history.pushState(null, "", window.location.href);

  const handleBackButton = () => {
    window.history.pushState(null, "", window.location.href);
    toast.error("Back button is disabled during MCQ attempt!");
  };

  window.addEventListener("popstate", handleBackButton);

  return () => {
    window.removeEventListener("popstate", handleBackButton);
  };
}, []);

  useEffect(() => {
    let endTime = localStorage.getItem(storageKey);

    if (!endTime) {
      endTime = Date.now() + 5 * 60 * 1000; 
      localStorage.setItem(storageKey, endTime);
    } else {
      endTime = parseInt(endTime);
    }

    const updateTimer = () => {
      const remaining = Math.floor((endTime - Date.now()) / 1000);

      if (remaining <= 0) {
        setTimeLeft(0);
        clearInterval(timerRef.current);

        if (!submittedRef.current) {
          toast.info("Time is over! Auto submitting...");
          submitMcq(true);
        }
      } else {
        setTimeLeft(remaining);
      }
    };

    updateTimer();
    timerRef.current = setInterval(updateTimer, 1000);

    return () => clearInterval(timerRef.current);
  }, [assignmentId]);

  useEffect(() => {
    const handleVisibilityChange = () => {
      if (document.hidden && !submittedRef.current) {
        toast.error("Tab switched! Auto submitting MCQ...");
        submitMcq(true);
      }
    };

    document.addEventListener("visibilitychange", handleVisibilityChange);

    return () => {
      document.removeEventListener("visibilitychange", handleVisibilityChange);
    };
  }, [answers, questions]);

  const handleOptionChange = (questionId, option) => {
    setAnswers((prev) => ({
      ...prev,
      [questionId]: option,
    }));
  };

  const submitMcq = async (isAuto = false) => {
    if (submittedRef.current) return;

    if (questions.length === 0) {
      toast.error("No MCQ questions found");
      return;
    }

    if (!isAuto && Object.keys(answers).length !== questions.length) {
      toast.error("Please answer all questions");
      return;
    }

    submittedRef.current = true;
    setIsSubmitting(true);

    try {
      const formattedAnswers = questions.map((q) => ({
        questionId: q.id,
        selectedOption: answers[q.id] || "", 
      }));

      await axiosInstance.post("/submissions/student/submit/mcq", {
        assignmentId: assignmentId,
        answers: formattedAnswers,
      });

      localStorage.removeItem(storageKey);

      toast.success(isAuto ? "Auto submitted successfully ✅" : "Submitted ✅");

      navigate("/student/assignments");
    } catch (err) {
      toast.error("Failed to submit MCQ");
      submittedRef.current = false;
    } finally {
      setIsSubmitting(false);
    }
  };

  const formatTime = (seconds) => {
    const min = Math.floor(seconds / 60);
    const sec = seconds % 60;
    return `${min}:${sec < 10 ? "0" : ""}${sec}`;
  };

  return (
    <div className="mcq-page">
      <div className="mcq-header">
        <h1>Attempt MCQ</h1>

        <div className="timer-box">
          ⏳ Time Left: <span>{formatTime(timeLeft)}</span>
        </div>
      </div>

      {loading ? (
        <p>Loading questions...</p>
      ) : questions.length === 0 ? (
        <p>No MCQ questions found.</p>
      ) : (
        <div className="mcq-container">
          {questions.map((q, index) => (
            <div className="mcq-card" key={q.id}>
              <h3>
                {index + 1}. {q.question}
              </h3>

              <label>
                <input
                  type="radio"
                  name={`q-${q.id}`}
                  checked={answers[q.id] === "A"}
                  onChange={() => handleOptionChange(q.id, "A")}
                />
                A) {q.optionA}
              </label>

              <label>
                <input
                  type="radio"
                  name={`q-${q.id}`}
                  checked={answers[q.id] === "B"}
                  onChange={() => handleOptionChange(q.id, "B")}
                />
                B) {q.optionB}
              </label>

              <label>
                <input
                  type="radio"
                  name={`q-${q.id}`}
                  checked={answers[q.id] === "C"}
                  onChange={() => handleOptionChange(q.id, "C")}
                />
                C) {q.optionC}
              </label>

              <label>
                <input
                  type="radio"
                  name={`q-${q.id}`}
                  checked={answers[q.id] === "D"}
                  onChange={() => handleOptionChange(q.id, "D")}
                />
                D) {q.optionD}
              </label>
            </div>
          ))}

          <button
            className="submit-btn"
            disabled={isSubmitting}
            onClick={() => submitMcq(false)}
          >
            {isSubmitting ? "Submitting..." : "Submit MCQ"}
          </button>
        </div>
      )}
    </div>
  );
};

export default AttemptMcqPage;
