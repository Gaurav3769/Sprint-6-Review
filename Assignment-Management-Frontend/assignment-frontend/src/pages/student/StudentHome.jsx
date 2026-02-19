import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import "./StudentHome.css";

const StudentHome = () => {
  const [profile, setProfile] = useState(null);
  const [loadingProfile, setLoadingProfile] = useState(true);

  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [houses, setHouses] = useState([]);
  const [batches, setBatches] = useState([]);

  const [pending, setPending] = useState(false);

  const fetchProfile = async () => {
    try {
      setLoadingProfile(true);

      const userId = localStorage.getItem("userId");

      const res = await axiosInstance.get(`/academic/student/${userId}/profile`);

      setProfile(res.data);
      setPending(false);
    } catch (err) {
      setPending(true);
      setProfile(null);
    } finally {
      setLoadingProfile(false);
    }
  };

  const fetchAcademicData = async () => {
    try {
      const clsRes = await axiosInstance.get("/academic/teacher/classes");
      const secRes = await axiosInstance.get("/academic/teacher/sections");
      const houseRes = await axiosInstance.get("/academic/teacher/houses");
      const batchRes = await axiosInstance.get("/academic/teacher/batches");

      setClasses(clsRes.data);
      setSections(secRes.data);
      setHouses(houseRes.data);
      setBatches(batchRes.data);
    } catch (err) {
      console.log("Academic data not accessible for student.");
    }
  };

  useEffect(() => {
    fetchProfile();
    fetchAcademicData();
  }, []);

  const getClassName = (id) => {
    const cls = classes.find((c) => c.id === id);
    return cls ? cls.name : id;
  };

  const getSectionName = (id) => {
    const sec = sections.find((s) => s.id === id);
    return sec ? sec.name : id;
  };

  const getHouseName = (id) => {
    const house = houses.find((h) => h.id === id);
    return house ? house.name : id;
  };

  const getBatchNames = (batchIds) => {
    if (!batchIds || batchIds.length === 0) return "None";

    return batchIds
      .map((id) => {
        const batch = batches.find((b) => b.id === id);
        return batch ? batch.name : id;
      })
      .join(", ");
  };

  return (
    <div>
      <div className="profile-header">
        <h1>My Academic Profile</h1>
        <p className="profile-subtitle">
          Your assigned class, section, house & batches
        </p>
      </div>

      {loadingProfile && <p className="loading-text">Loading profile...</p>}

      {!loadingProfile && pending && (
        <div className="pending-box">
          <h2>⏳ Profile Not Assigned Yet</h2>

          <p>Welcome! Your account has been created successfully 🎉</p>

          <p>
            Please wait until your teacher assigns you a <b>Class</b>,{" "}
            <b>Section</b>, <b>House</b> and <b>Batch</b>.
          </p>

          <p>
            Once assigned, you will be able to view your assignments and submit
            them from your dashboard.
          </p>
        </div>
      )}

      {!loadingProfile && profile && (
        <div className="stats-grid">
          <div className="stat-card">
            <h4>Class</h4>
            <h2>{getClassName(profile.classId)}</h2>
          </div>

          <div className="stat-card">
            <h4>Section</h4>
            <h2>{getSectionName(profile.sectionId)}</h2>
          </div>

          <div className="stat-card">
            <h4>House</h4>
            <h2>{getHouseName(profile.houseId)}</h2>
          </div>

          <div className="stat-card">
            <h4>Batches</h4>
            <h2 style={{ fontSize: "18px" }}>
              {getBatchNames(profile.batchIds)}
            </h2>
          </div>
        </div>
      )}
    </div>
  );
};

export default StudentHome;
