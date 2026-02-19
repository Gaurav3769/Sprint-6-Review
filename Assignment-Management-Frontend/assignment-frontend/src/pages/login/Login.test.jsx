import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import Login from "./Login";
import axiosInstance from "../../api/axiosInstance";
import { AuthContext } from "../../auth/AuthContext";
import { BrowserRouter } from "react-router-dom";
import { toast } from "react-toastify";
import { describe, test, expect, beforeEach, vi } from "vitest";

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

describe("Login Component", () => {
  const mockLogin = vi.fn();

  const renderLogin = () => {
    render(
      <AuthContext.Provider value={{ login: mockLogin }}>
        <BrowserRouter>
          <Login />
        </BrowserRouter>
      </AuthContext.Provider>
    );
  };

  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
  });

  test("should render login form fields", () => {
    renderLogin();

    expect(screen.getByText("Welcome Back")).toBeInTheDocument();
    expect(screen.getByPlaceholderText("Enter your email")).toBeInTheDocument();
    expect(
      screen.getByPlaceholderText("Enter your password")
    ).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Login" })).toBeInTheDocument();
  });

  test("should update email and password input values", () => {
    renderLogin();

    const emailInput = screen.getByPlaceholderText("Enter your email");
    const passwordInput = screen.getByPlaceholderText("Enter your password");

    fireEvent.change(emailInput, { target: { value: "gaurav@gmail.com" } });
    fireEvent.change(passwordInput, { target: { value: "12345" } });

    expect(emailInput.value).toBe("gaurav@gmail.com");
    expect(passwordInput.value).toBe("12345");
  });

  test("should login successfully and navigate to student dashboard", async () => {
    localStorage.setItem("role", "STUDENT");

    axiosInstance.post.mockResolvedValueOnce({
      data: { token: "dummyToken" },
    });

    renderLogin();

    fireEvent.change(screen.getByPlaceholderText("Enter your email"), {
      target: { value: "gaurav@gmail.com" },
    });

    fireEvent.change(screen.getByPlaceholderText("Enter your password"), {
      target: { value: "Password@123" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Login" }));

    await waitFor(() => {
      expect(axiosInstance.post).toHaveBeenCalledWith("/auth/login", {
        email: "gaurav@gmail.com",
        password: "Password@123",
      });
    });

    expect(mockLogin).toHaveBeenCalledWith("dummyToken");
    expect(toast.success).toHaveBeenCalledWith("Login Successful ✅");
    expect(mockNavigate).toHaveBeenCalledWith("/student");
  });

  test("should login successfully and navigate to teacher dashboard", async () => {
    localStorage.setItem("role", "TEACHER");

    axiosInstance.post.mockResolvedValueOnce({
      data: { token: "dummyToken" },
    });

    renderLogin();

    fireEvent.change(screen.getByPlaceholderText("Enter your email"), {
      target: { value: "teacher@gmail.com" },
    });

    fireEvent.change(screen.getByPlaceholderText("Enter your password"), {
      target: { value: "Password@123" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Login" }));

    await waitFor(() => {
      expect(mockLogin).toHaveBeenCalledWith("dummyToken");
    });

    expect(mockNavigate).toHaveBeenCalledWith("/teacher");
  });

  test("should show error toast on invalid login", async () => {
    axiosInstance.post.mockRejectedValueOnce(new Error("Invalid credentials"));

    renderLogin();

    fireEvent.change(screen.getByPlaceholderText("Enter your email"), {
      target: { value: "wrong@gmail.com" },
    });

    fireEvent.change(screen.getByPlaceholderText("Enter your password"), {
      target: { value: "wrongpass" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Login" }));

    await waitFor(() => {
      expect(toast.error).toHaveBeenCalledWith("Invalid Credentials ❌");
    });
  });
});
