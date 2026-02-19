import { render, screen } from "@testing-library/react";
import { describe, it, expect, vi } from "vitest";
import App from "./App";

vi.mock("./pages/login/Login", () => ({
  default: () => <h1>Login Page</h1>,
}));

vi.mock("./pages/register/Register", () => ({
  default: () => <h1>Register Page</h1>,
}));

vi.mock("./components/ProtectedRoute", () => ({
  default: ({ children }) => children,
}));

describe("App Routing", () => {
  it("should render Login page by default", () => {
    render(<App />);
    expect(screen.getByText("Login Page")).toBeInTheDocument();
  });
});
