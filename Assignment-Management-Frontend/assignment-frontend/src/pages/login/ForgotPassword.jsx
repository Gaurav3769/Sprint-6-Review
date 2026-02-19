import { useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import "./ForgotPassword.css";

const ForgotPassword = () => {
  const [email, setEmail] = useState("");
  const [otp, setOtp] = useState("");
  const [newPassword, setNewPassword] = useState("");

  const [step, setStep] = useState(1);
  const navigate = useNavigate();

  const sendOtp = async (e) => {
    e.preventDefault();

    try {
      await axiosInstance.post("/auth/forgot-password", { email });
      toast.success("OTP sent to your email ✅");
      setStep(2);
    } catch (err) {
      toast.error("Failed to send OTP ❌");
    }
  };

  const resetPassword = async (e) => {
    e.preventDefault();

    try {
      await axiosInstance.post("/auth/reset-password", {
        email,
        otp,
        newPassword,
      });

      toast.success("Password reset successful ✅");
      navigate("/login");
    } catch (err) {
      toast.error("Invalid OTP or failed to reset ❌");
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2 className="auth-title">Forgot Password</h2>
        <p className="auth-subtitle">
          Reset your password using OTP verification
        </p>

        {step === 1 && (
          <form className="auth-form" onSubmit={sendOtp}>
            <div className="input-group">
              <label>Email</label>
              <input
                type="email"
                placeholder="Enter your registered email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <button className="auth-btn" type="submit">
              Send OTP
            </button>
          </form>
        )}

        {step === 2 && (
          <form className="auth-form" onSubmit={resetPassword}>
            <div className="input-group">
              <label>OTP</label>
              <input
                type="text"
                placeholder="Enter OTP"
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                required
              />
            </div>

            <div className="input-group">
              <label>New Password</label>
              <input
                type="password"
                placeholder="Enter new password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                required
              />
            </div>

            <button className="auth-btn" type="submit">
              Reset Password
            </button>
          </form>
        )}
      </div>
    </div>
  );
};

export default ForgotPassword;
