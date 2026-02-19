import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { BrowserRouter } from "react-router-dom";
import AssignmentsPage from "./AssignmentsPage";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";

vi.mock("../../api/axiosInstance", () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}));

vi.mock("react-toastify", () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
    warning: vi.fn(),
  },
}));

describe("AssignmentsPage Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();

    axiosInstance.get.mockImplementation((url) => {
      if (url === "/assignments/teacher/my") {
        return Promise.resolve({ data: [] });
      }

      if (url === "/academic/teacher/classes") {
        return Promise.resolve({
          data: [{ id: 1, name: "Class A" }],
        });
      }

      if (url === "/academic/teacher/sections") {
        return Promise.resolve({
          data: [{ id: 1, name: "Section A" }],
        });
      }

      if (url === "/academic/teacher/batches") {
        return Promise.resolve({
          data: [{ id: 1, name: "Batch A" }],
        });
      }

      if (url === "/academic/teacher/houses") {
        return Promise.resolve({
          data: [{ id: 1, name: "House A" }],
        });
      }

      return Promise.resolve({ data: [] });
    });
  });

  const renderPage = () => {
    render(
      <BrowserRouter>
        <AssignmentsPage />
      </BrowserRouter>
    );
  };

  it("should render assignments page title", async () => {
    renderPage();

    expect(screen.getByText("Assignments")).toBeInTheDocument();
    expect(screen.getByText("My Assignments")).toBeInTheDocument();
  });

  it("should open create modal when clicking create assignment button", async () => {
    renderPage();

    const btn = screen.getByText("+ Create Assignment");
    fireEvent.click(btn);

    expect(screen.getByText("Create Assignment")).toBeInTheDocument();
  });

  
  it("should call delete API when deleting assignment", async () => {
    axiosInstance.get.mockImplementation((url) => {
      if (url === "/assignments/teacher/my") {
        return Promise.resolve({
          data: [
            {
              id: 1,
              title: "Assignment 1",
              description: "desc",
              type: "TEXT",
              dueDate: new Date().toISOString(),
            },
          ],
        });
      }

      return Promise.resolve({ data: [] });
    });

    axiosInstance.delete.mockResolvedValue({ data: {} });

    window.confirm = vi.fn(() => true);

    renderPage();

    await waitFor(() => {
      expect(screen.getByText("Assignment 1")).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText("Delete"));

    await waitFor(() => {
      expect(axiosInstance.delete).toHaveBeenCalledWith(
        "/assignments/teacher/1"
      );
    });

    expect(toast.success).toHaveBeenCalled();
  });

  it("should call update API when updating assignment", async () => {
    axiosInstance.get.mockImplementation((url) => {
      if (url === "/assignments/teacher/my") {
        return Promise.resolve({
          data: [
            {
              id: 1,
              title: "Assignment 1",
              description: "desc",
              type: "TEXT",
              dueDate: new Date().toISOString(),
            },
          ],
        });
      }
      return Promise.resolve({ data: [] });
    });

    axiosInstance.put.mockResolvedValue({ data: {} });

    renderPage();

    await waitFor(() => {
      expect(screen.getByText("Assignment 1")).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText("Edit"));

    const titleInput = screen.getByDisplayValue("Assignment 1");
    fireEvent.change(titleInput, { target: { value: "Updated Assignment" } });

    fireEvent.click(screen.getByText("Update"));

    await waitFor(() => {
      expect(axiosInstance.put).toHaveBeenCalledWith(
        "/assignments/teacher/1",
        expect.objectContaining({
          title: "Updated Assignment",
        })
      );
    });

    expect(toast.success).toHaveBeenCalled();
  });
});
