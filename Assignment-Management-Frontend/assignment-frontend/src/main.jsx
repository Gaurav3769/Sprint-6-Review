import React from "react";
import ReactDOM from "react-dom/client";
import App from "./App";
import { AuthProvider } from "./auth/AuthContext";

import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

ReactDOM.createRoot(document.getElementById("root")).render(
    <AuthProvider>
      <App />
      <ToastContainer position="top-right" autoClose={2000} theme="dark" />
    </AuthProvider>
);
