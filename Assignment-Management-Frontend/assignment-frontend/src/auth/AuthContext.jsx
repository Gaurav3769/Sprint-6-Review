import { createContext, useState } from "react";
import { jwtDecode } from "jwt-decode";

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const token = localStorage.getItem("token");
    if (!token) return null;

    try {
      return jwtDecode(token);
    } catch {
      return null;
    }
  });

  const login = (token) => {
    localStorage.setItem("token", token);

    const decoded = jwtDecode(token);

    localStorage.setItem("userId", decoded.userId); 
    localStorage.setItem("role", decoded.role);

    setUser(decoded);
  };

  const logout = () => {
    localStorage.clear();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};
