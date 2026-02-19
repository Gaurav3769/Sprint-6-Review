import { render, screen, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import TeacherSubmissionsPage from "./TeacherSubmissionsPage";
import axiosInstance from "../../api/axiosInstance";

vi.mock("../../api/axiosInstance");

vi.mock("react-toastify", () => ({
  toast: {
    error: vi.fn(),
    success: vi.fn(),
    info: vi.fn(),
  },
}));

describe("TeacherSubmissionsPage Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("should fetch submissions on load", async () => {
    axiosInstance.get.mockResolvedValueOnce({ data: [] });

    render(<TeacherSubmissionsPage />);

    await waitFor(() => {
      expect(axiosInstance.get).toHaveBeenCalledWith("/submissions/teacher/my");
    });
  });

  it("should show No submissions found if list empty", async () => {
    axiosInstance.get.mockResolvedValueOnce({ data: [] });

    render(<TeacherSubmissionsPage />);

    expect(await screen.findByText(/No submissions found/i)).toBeInTheDocument();
  });
});
