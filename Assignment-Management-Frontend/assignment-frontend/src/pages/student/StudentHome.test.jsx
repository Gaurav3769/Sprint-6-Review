import { render, screen, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import StudentHome from "./StudentHome";
import axiosInstance from "../../api/axiosInstance";

vi.mock("../../api/axiosInstance");

vi.mock("react-toastify", () => ({
  toast: {
    error: vi.fn(),
  },
}));

describe("StudentHome Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.setItem("userId", "101");
  });

  it("should fetch student profile on load", async () => {
    axiosInstance.get.mockResolvedValueOnce({
      data: {
        classId: 1,
        sectionId: 2,
        houseId: 3,
        batchIds: [5],
      },
    });

    axiosInstance.get.mockResolvedValueOnce({ data: [] }); 
    axiosInstance.get.mockResolvedValueOnce({ data: [] }); 
    axiosInstance.get.mockResolvedValueOnce({ data: [] }); 
    axiosInstance.get.mockResolvedValueOnce({ data: [] }); 

    render(<StudentHome />);

    await waitFor(() => {
      expect(axiosInstance.get).toHaveBeenCalledWith("/academic/student/101/profile");
    });
  });

  it("should show pending message if profile not assigned", async () => {
    axiosInstance.get.mockRejectedValueOnce({
      response: { status: 404 },
    });

    axiosInstance.get.mockResolvedValueOnce({ data: [] });
    axiosInstance.get.mockResolvedValueOnce({ data: [] });
    axiosInstance.get.mockResolvedValueOnce({ data: [] });
    axiosInstance.get.mockResolvedValueOnce({ data: [] });

    render(<StudentHome />);

    expect(await screen.findByText(/Profile Not Assigned Yet/i)).toBeInTheDocument();
  });
});
