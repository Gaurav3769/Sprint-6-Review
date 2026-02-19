import React from "react";
import "./FilterBar.css";

const FilterBar = ({
  search,
  setSearch,

  type,
  setType,
  showTypeFilter = true,

  status,
  setStatus,
  showStatusFilter = false,
  statusOptions = ["ALL", "SUBMITTED", "PENDING", "EVALUATED"],

  sort,
  setSort,
  showSort = true,
}) => {
  const handleReset = () => {
    if (setSearch) setSearch("");
    if (setType) setType("ALL");
    if (setStatus) setStatus("ALL");
    if (setSort) setSort("NEWEST");
  };

  return (
    <div className="filterbar-container">
      <div className="filterbar-search">
        <input
          type="text"
          placeholder="Search..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      <div className="filterbar-filters">
        {showTypeFilter && (
          <select value={type} onChange={(e) => setType(e.target.value)}>
            <option value="ALL">All Types</option>
            <option value="PDF">PDF</option>
            <option value="MCQ">MCQ</option>
            <option value="TEXT">TEXT</option>
          </select>
        )}

        {showStatusFilter && (
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            {statusOptions.map((opt) => (
              <option key={opt} value={opt}>
                {opt}
              </option>
            ))}
          </select>
        )}

        {showSort && (
          <select value={sort} onChange={(e) => setSort(e.target.value)}>
            <option value="NEWEST">Newest First</option>
            <option value="OLDEST">Oldest First</option>
          </select>
        )}

=        <button className="filterbar-reset-btn" onClick={handleReset}>
          Reset
        </button>
      </div>
    </div>
  );
};

export default FilterBar;
