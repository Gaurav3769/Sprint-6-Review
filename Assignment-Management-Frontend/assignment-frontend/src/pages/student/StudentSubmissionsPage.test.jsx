import { render, screen, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import StudentSubmissionsPage from "./StudentSubmissionsPage";
import axiosInstance from "../../api/axiosInstance";

vi.mock("../../api/axiosInstance");

vi.mock("react-toastify", () => ({
  toast: {
    error: vi.fn(),
    info: vi.fn(),
  },
}));

describe("StudentSubmissionsPage Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("should fetch submissions on load", async () => {
    axiosInstance.get.mockResolvedValueOnce({ data: [] });

    render(<StudentSubmissionsPage />);

    await waitFor(() => {
      expect(axiosInstance.get).toHaveBeenCalledWith("/submissions/student/my");
    });
  });

  it("should show No submissions found if empty", async () => {
    axiosInstance.get.mockResolvedValueOnce({ data: [] });

    render(<StudentSubmissionsPage />);

    expect(await screen.findByText(/No submissions found/i)).toBeInTheDocument();
  });
});
