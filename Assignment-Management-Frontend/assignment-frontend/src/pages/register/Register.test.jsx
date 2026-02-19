import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { vi } from "vitest";
import Register from "./Register";
import axiosInstance from "../../api/axiosInstance";
import { BrowserRouter } from "react-router-dom";
import { toast } from "react-toastify";
import { describe, test, expect, beforeEach } from "vitest";

vi.mock("../../api/axiosInstance");

vi.mock("react-toastify", () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
  },
}));

const mockNavigate = vi.fn();
vi.mock("react-router-dom", async () => {
  const actual = await vi.importActual("react-router-dom");
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

describe("Register Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  const renderRegister = () => {
    render(
      <BrowserRouter>
        <Register />
      </BrowserRouter>
    );
  };

  test("should render register form fields", () => {
    renderRegister();

    expect(screen.getByText("Create Account")).toBeInTheDocument();
    expect(screen.getByPlaceholderText("Enter your name")).toBeInTheDocument();
    expect(screen.getByPlaceholderText("Enter your email")).toBeInTheDocument();
    expect(
      screen.getByPlaceholderText("Create a strong password")
    ).toBeInTheDocument();

    expect(screen.getByRole("button", { name: "Register" })).toBeInTheDocument();
  });

  test("should show error toast if password is weak", async () => {
    renderRegister();

    fireEvent.change(screen.getByPlaceholderText("Enter your name"), {
      target: { value: "Gaurav" },
    });

    fireEvent.change(screen.getByPlaceholderText("Enter your email"), {
      target: { value: "gaurav@gmail.com" },
    });

    fireEvent.change(screen.getByPlaceholderText("Create a strong password"), {
      target: { value: "12345" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Register" }));

    await waitFor(() => {
      expect(toast.error).toHaveBeenCalled();
    });

    expect(axiosInstance.post).not.toHaveBeenCalled();
  });

  test("should register successfully and navigate to login", async () => {
    axiosInstance.post.mockResolvedValueOnce({});

    renderRegister();

    fireEvent.change(screen.getByPlaceholderText("Enter your name"), {
      target: { value: "Gaurav" },
    });

    fireEvent.change(screen.getByPlaceholderText("Enter your email"), {
      target: { value: "gaurav@gmail.com" },
    });

    fireEvent.change(screen.getByPlaceholderText("Create a strong password"), {
      target: { value: "Password@123" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Register" }));

    await waitFor(() => {
      expect(axiosInstance.post).toHaveBeenCalledWith("/auth/register", {
        name: "Gaurav",
        email: "gaurav@gmail.com",
        password: "Password@123",
        role: "STUDENT",
      });
    });

    expect(toast.success).toHaveBeenCalledWith("Registration Successful! 🎉");
    expect(mockNavigate).toHaveBeenCalledWith("/login");
  });

  test("should show error toast if registration fails", async () => {
    axiosInstance.post.mockRejectedValueOnce(new Error("failed"));

    renderRegister();

    fireEvent.change(screen.getByPlaceholderText("Enter your name"), {
      target: { value: "Gaurav" },
    });

    fireEvent.change(screen.getByPlaceholderText("Enter your email"), {
      target: { value: "gaurav@gmail.com" },
    });

    fireEvent.change(screen.getByPlaceholderText("Create a strong password"), {
      target: { value: "Password@123" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Register" }));

    await waitFor(() => {
      expect(toast.error).toHaveBeenCalledWith("Registration Failed ❌");
    });
  });
});
