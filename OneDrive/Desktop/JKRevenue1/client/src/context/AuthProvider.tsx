import { createContext, useState, useEffect } from "react";
import { setupAxiosPrivate } from "../axios/axios";

const AuthContext = createContext({});

export type AuthType = {
  user?: string;
  accessToken?: string;
  roles?: string[];
  email?: string;
  maskedEmail?: string;
  name?: string;
  mobile?: string;
  // profileImage?: string;
  isDashboardVisible?: boolean;
  profileUpdated?: boolean;
};

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [auth, setAuth] = useState<AuthType>(() => {
    try {
      const savedAuth = sessionStorage.getItem("auth");
      if (savedAuth) {
        const parsedAuth = JSON.parse(savedAuth);
        if (parsedAuth?.accessToken) {
          setupAxiosPrivate(parsedAuth.accessToken);
        }
        return parsedAuth;
      }
    } catch (error) {
      console.error("Failed to parse auth from sessionStorage", error);
    }
    return {} as AuthType;
  });

  useEffect(() => {
    if (auth && Object.keys(auth).length > 0) {
      sessionStorage.setItem("auth", JSON.stringify(auth));
      if (auth.accessToken) {
        setupAxiosPrivate(auth.accessToken);
      }
    } else {
      sessionStorage.removeItem("auth");
      sessionStorage.removeItem("dashboardPopupShown");
    }
  }, [auth]); 

  return (
    <AuthContext.Provider value={{ auth, setAuth }}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContext;