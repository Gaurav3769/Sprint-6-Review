import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import TeacherHome from "./TeacherHome";
import { BrowserRouter } from "react-router-dom";
import axiosInstance from "../../api/axiosInstance";

vi.mock("../../api/axiosInstance");

vi.mock("react-toastify", () => ({
  toast: {
    error: vi.fn(),
    success: vi.fn(),
  },
}));

describe("TeacherHome Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("should render Teacher Dashboard title", () => {
    render(
      <BrowserRouter>
        <TeacherHome />
      </BrowserRouter>
    );

    expect(screen.getByText("Teacher Dashboard")).toBeInTheDocument();
  });

  it("should fetch dashboard stats on load", async () => {
    axiosInstance.get.mockResolvedValueOnce({
      data: {
        totalAssignments: 5,
        totalSubmissions: 10,
        pendingEvaluations: 3,
        activeBatches: 2,
      },
    });

    render(
      <BrowserRouter>
        <TeacherHome />
      </BrowserRouter>
    );

    await waitFor(() => {
      expect(axiosInstance.get).toHaveBeenCalledWith("/dashboard/teacher/stats");
    });
  });

 
});
