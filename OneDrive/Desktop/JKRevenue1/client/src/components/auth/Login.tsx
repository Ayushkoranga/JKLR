import useAuth from "../../hooks/useAuth";
import useInput from "../../hooks/useInput";
import useToggle from "../../hooks/useToggle";
import { useNavigate, useLocation } from "react-router-dom";
import { useRef, useState, useEffect, type FormEvent } from "react";
import axios, { setupAxiosPrivate } from "../../axios/axios";
import { d, e } from "../utils/crypto";
import type { AuthType } from "../../context/AuthProvider";
import { toast } from "sonner";
import DocumentTitle from "../DocumentTitle";

import {
  InputOTP,
  InputOTPGroup,
  InputOTPSeparator,
  InputOTPSlot,
} from "@/components/ui/input-otp";

import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Eye, EyeOff } from "lucide-react";

const roleRedirectMap: Record<string, string> = {
  ROLE_MASTER_ADMIN: "/masterAdmin",
  ROLE_SUPER_ADMIN: "/superAdmin",
  ROLE_STATE_ADMIN: "/stateAdmin",
  ROLE_DISTRICT_ADMIN: "/districtAdmin",
  ROLE_TEHSILDAR: "/tehsildar",
  ROLE_NAIB_TEHSILDAR: "/naibTehsildar",
  ROLE_PATWARI: "/patwari",
  ROLE_SDM: "/sdm",
};

const LOGIN_URL = "/api/auth/signin";

const Login = () => {
  const userRef = useRef<HTMLDivElement>(null);
  const errorRef = useRef(null);

  const { auth, setAuth } = useAuth() as {
    auth: AuthType;
    setAuth: React.Dispatch<React.SetStateAction<AuthType>>;
  };
  const [step, setStep] = useState<"credentials" | "otp" | "captcha">(
    "credentials",
  );
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from?.pathname || "/user";

  const [user, resetUser, userAttributes] = useInput("user", "");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);

  const [errorMsg, setErrorMsg] = useState("");
  const [check, toggleCheck] = useToggle("persist", true);

  const [captchaId, setCaptchaId] = useState(null);
  const [captchaImage, setCaptchaImage] = useState<string>("");
  const [captchaInput, setCaptchaInput] = useState("");
  const [otp, setOtp] = useState("");

  const [resendTimer, setResendTimer] = useState(300); // 60 seconds cooldown
  const [canResend, setCanResend] = useState(false);

  const verifyCredentials = async () => {
    try {
      const payload = JSON.stringify({ username: user, password });
      const encrypted = await e(payload);

      await axios.post("/api/auth/verify-credentials", encrypted, {
        headers: { "Content-Type": "text/plain" },
      });

      fetchCaptcha();
    } catch ({ response }: any) {
      const messageMap = {
        401: "Invalid username or password.",
        403: response?.data || "Access denied for this role",
        404: "User not found.",
        500: "Internal server error.",
      };

      toast.error(
        messageMap[response?.status] ??
          "Unable to verify credentials. Please try again.",
      );
    }
  };

  const fetchCaptcha = async () => {
    try {
      const response = await axios.get("/api/auth/captcha", {
        responseType: "blob",
      });

      const captchaIdFromHeader = response.headers["captcha-id"];
      setCaptchaId(captchaIdFromHeader);

      const imageUrl = URL.createObjectURL(response.data);
      setCaptchaImage(imageUrl);

      setStep("captcha");
    } catch (err) {
      toast.error("Could not load CAPTCHA");
    }
  };

  const handleCredentialSubmit = async (e: FormEvent) => {
    e.preventDefault();
    await verifyCredentials();
  };

  const handleCaptchaSubmit = async (event: FormEvent) => {
    event.preventDefault();
    try {
      const encrypted = await e(
        JSON.stringify({
          username: user,
          password,
          captcha: captchaInput,
          captchaId,
        }),
      );
      await axios.post("/api/auth/verify-captcha", encrypted, {
        headers: { "Content-Type": "text/plain" },
      });
      toast.success("CAPTCHA verified. OTP sent.");
      setStep("otp");
      setResendTimer(300); // restart countdown
      setCanResend(false);
    } catch (err) {
      toast.error("Invalid CAPTCHA. Try again.");
      await fetchCaptcha();
    }
  };

  const handleResendOtp = async () => {
    try {
      const encrypted = await e(JSON.stringify({ username: user }));
      await axios.post("/api/auth/resend-otp", encrypted, {
        headers: { "Content-Type": "text/plain" },
      });
      toast.success("OTP resent to your email");
      setResendTimer(300);
      setCanResend(false);
    } catch (err) {
      toast.error("Failed to resend OTP");
    }
  };

  const [isRedirecting, setIsRedirecting] = useState(false);

  const handleOtpSubmit = async (event: FormEvent) => {
    event.preventDefault();

    try {
      const urlParams = new URLSearchParams(window.location.search);
      const isSsoClientPresent = urlParams.has("sso_client_id");
      const encrypted = await e(
        JSON.stringify({ username: user, password, otp }),
      );
      const res = await axios.post(LOGIN_URL, encrypted, {
        headers: { "Content-Type": "text/plain" },
        withCredentials: true,
        params: isSsoClientPresent
          ? {
              sso_client_id: urlParams.get("sso_client_id"),
              sso_redirect_uri: urlParams.get("sso_redirect_uri"),
              sso_user_consent: urlParams.get("sso_user_consent"),
              state: urlParams.get("state"),
              code_challenge: urlParams.get("code_challenge"),
              code_challenge_method: urlParams.get("code_challenge_method"),
            }
          : {},
      });
      const response = JSON.parse(await d(res.data));

      if (response.ssoRedirectUrl && response.isSsoLogin) {
        console.log("SSO Login successful - Redirecting to third-party");
        setIsRedirecting(true);
        setTimeout(() => {
          window.location.replace(response.ssoRedirectUrl);
        }, 1500);
        return;
      }

      setAuth({
        user: response.username,
        accessToken: response.accessToken,
        roles: response.roles,
        email: response.email,
        maskedEmail: response.maskedEmail,
        name: response.name,
        mobile: response.mobile,
        isDashboardVisible: response.isDashboardVisible,
        profileUpdated: response.profileUpdated,
      });
      resetUser("");
      setPassword("");
      toast.success("Login successful");
      setupAxiosPrivate(response.accessToken);

      const rolesList = response.roles || [];
      const matchedRole = rolesList.find((r: string) => roleRedirectMap[r]);
      const destination = matchedRole
        ? roleRedirectMap[matchedRole]
        : "/unauthorized";
      navigate(destination, { replace: true });
    } catch (err) {
      toast.error("Invalid OTP");
    }
  };

  const formatTime = (seconds: number) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
  };

  useEffect(() => {
    userRef?.current?.focus();
  }, []);

  useEffect(() => {
    setErrorMsg("");
  }, [user, password]);

  useEffect(() => {
    if (step === "otp" && resendTimer > 0) {
      const timer = setInterval(() => {
        setResendTimer((prev) => prev - 1);
      }, 1000);
      return () => clearInterval(timer);
    } else if (resendTimer === 0) {
      setCanResend(true); // enable the resend button
    }
  }, [step, resendTimer]);

  const autoOtpSubmissionRef = useRef<HTMLFormElement>(null);

  useEffect(() => {
    if (otp.length === 6) {
      autoOtpSubmissionRef.current?.requestSubmit();
    }
  }, [otp]);

  const validateText = (value: string) => {
    return /^[a-zA-Z0-9\s._-]*$/.test(value);
  };

  const validatePassword = (value: string) => {
    return /^[a-zA-Z0-9\s.,،!?()@_'":\-\/]*$/.test(value);
  };

  return (
    <>
      <DocumentTitle title="Login" />
      <div className="container grid max-w-none items-center justify-center">
        <div className="mx-auto flex w-full flex-col justify-center space-y-2 py-8 sm:w-[480px] sm:p-8">
          <Card className="gap-4">
            <CardHeader>
              <CardTitle className="text-lg tracking-tight">Login</CardTitle>
              <CardDescription>
                Enter your email and password below to <br />
                log into your account
              </CardDescription>
            </CardHeader>
            <CardContent>
              {errorMsg && (
                <p
                  ref={errorRef}
                  className="bg-red-700 text-white font-semibold py-2 px-4 mb-4 rounded-md"
                  aria-live="assertive"
                >
                  {errorMsg}
                </p>
              )}

              {step === "credentials" && (
                <form onSubmit={handleCredentialSubmit}>
                  <input
                    type="text"
                    ref={userRef}
                    placeholder="Username"
                    {...userAttributes}
                    onChange={(e) => {
                      const value = e.target.value;
                      if (!validateText(value)) return;
                      userAttributes.onChange(e);
                    }}
                    autoComplete="off"
                    required
                    className="w-full px-3 py-2 mb-3 border border-gray-300 rounded-md text-black dark:text-white"
                  />
                  {/* Password with animated eye */}
                  <div className="relative mb-3">
                    <input
                      type={showPassword ? "text" : "password"}
                      placeholder="Password"
                      value={password}
                      onChange={(e) => {
                        const value = e.target.value;
                        if (!validatePassword(value)) return;
                        setPassword(value);
                      }}
                      required
                      className="w-full px-3 py-2 border border-gray-300 rounded-md text-black dark:text-white pr-10"
                    />

                    <button
                      type="button"
                      onClick={() => setShowPassword(!showPassword)}
                      aria-label={
                        showPassword ? "Hide password" : "Show password"
                      }
                      className="
          absolute right-3 top-1/2 -translate-y-1/2
          text-gray-500 hover:text-gray-700
          transition-transform duration-200
          active:scale-90
        "
                    >
                      {showPassword ? (
                        <EyeOff
                          size={20}
                          className="transition-all duration-200"
                        />
                      ) : (
                        <Eye
                          size={20}
                          className="transition-all duration-200"
                        />
                      )}
                    </button>
                  </div>
                  <button
                    type="submit"
                    className="w-full py-2 text-white font-bold rounded-md bg-green-600 hover:bg-green-700"
                  >
                    Next
                  </button>
                </form>
              )}

              {step === "captcha" && (
                <form onSubmit={handleCaptchaSubmit}>
                  {captchaImage && (
                    <div className="relative group">
                      <img
                        src={captchaImage}
                        alt="CAPTCHA"
                        className="w-full h-auto rounded mb-2 p-4 bg-line-pattern dark:bg-white"
                      />

                      {/* Reload Button (modern one you asked for) */}
                      <button
                        type="button"
                        onClick={() => {
                          setCaptchaInput("");
                          fetchCaptcha();
                        }}
                        aria-label="Reload CAPTCHA"
                        className="
            absolute top-3 right-3
            transition-all duration-200
            rounded-full p-2
            bg-white/80 dark:bg-gray-800/80
            backdrop-blur
            shadow-md
            text-gray-600 dark:text-gray-300
            hover:rotate-180 hover:text-blue-600
          "
                      >
                        <svg
                          xmlns="http://www.w3.org/2000/svg"
                          className="h-4 w-4"
                          fill="none"
                          viewBox="0 0 24 24"
                          stroke="currentColor"
                          strokeWidth={2}
                        >
                          <path
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            d="M4 4v6h6M20 20v-6h-6M5 19a9 9 0 0014-7 9 9 0 00-14-7"
                          />
                        </svg>
                      </button>
                    </div>
                  )}

                  <input
                    type="text"
                    value={captchaInput}
                    onChange={(e) => {
                      const value = e.target.value;
                      if (!validateText(value)) return;
                      setCaptchaInput(e.target.value);
                    }}
                    placeholder="Enter CAPTCHA"
                    required
                    className="w-full px-3 py-2 border text-black dark:text-white border-gray-300 rounded-md mb-3"
                  />

                  <button
                    type="submit"
                    className="w-full py-2 text-white font-bold rounded-md bg-blue-600 hover:bg-blue-700"
                  >
                    Verify CAPTCHA
                  </button>
                </form>
              )}

              {step === "otp" && (
                <form
                  ref={autoOtpSubmissionRef}
                  onSubmit={handleOtpSubmit}
                  className="w-full"
                >
                  <InputOTP
                    maxLength={6}
                    value={otp}
                    onChange={(value) => setOtp(value.replace(/\D/g, ""))}
                    containerClassName="w-full py-2 mb-2"
                  >
                    <InputOTPGroup className="w-full flex justify-between">
                      <InputOTPSlot
                        index={0}
                        className="flex-1 text-center"
                        inputMode="numeric"
                      />
                      <InputOTPSlot
                        index={1}
                        className="flex-1 text-center"
                        inputMode="numeric"
                      />
                      <InputOTPSlot
                        index={2}
                        className="flex-1 text-center"
                        inputMode="numeric"
                      />
                    </InputOTPGroup>
                    <InputOTPSeparator className="my-2" />
                    <InputOTPGroup className="w-full flex justify-between">
                      <InputOTPSlot
                        index={3}
                        className="flex-1 text-center"
                        inputMode="numeric"
                      />
                      <InputOTPSlot
                        index={4}
                        className="flex-1 text-center"
                        inputMode="numeric"
                      />
                      <InputOTPSlot
                        index={5}
                        className="flex-1 text-center"
                        inputMode="numeric"
                      />
                    </InputOTPGroup>
                  </InputOTP>

                  <button
                    type="submit"
                    className="w-full py-2 text-white font-bold rounded-md bg-purple-600 hover:bg-purple-700"
                    disabled={otp.length !== 6}
                  >
                    Verify OTP & Login
                  </button>

                  <div className="text-sm text-black mt-2 dark:text-white">
                    {!canResend ? (
                      <p>Resend OTP in {formatTime(resendTimer)}s</p>
                    ) : (
                      <button
                        type="button"
                        onClick={handleResendOtp}
                        className="mt-2 text-blue-400 hover:underline"
                      >
                        Resend OTP
                      </button>
                    )}
                  </div>
                </form>
              )}

              {/* 
              <div className="inline-flex items-center mt-3">
                <label className="relative flex cursor-pointer items-center" htmlFor="check-2">
                  <input type="checkbox"
                    onChange={toggleCheck}
                    checked={check}
                    className="peer h-5 w-5 cursor-pointer appearance-none rounded-md border border-slate-300 shadow transition-all checked:border-green-600 checked:bg-green-600 hover:shadow-md" id="check-2" />
                  <span className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 transform text-white opacity-0 peer-checked:opacity-100">
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5" viewBox="0 0 20 20" fill="currentColor" stroke="currentColor" strokeWidth="1">
                      <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd"></path>
                    </svg>
                  </span>
                </label>
                <label className="ml-2 cursor-pointer text-sm text-slate-600" htmlFor="check-2"> Remember Me </label>
              </div> */}

              {/* <p className="mt-4 text-black flex justify-center dark:text-white text-sm">
                Don&apos;t have an account?
                <Link to="/register" className="text-blue-500 font-semibold hover:underline ml-1">Sign Up</Link>
              </p> */}
            </CardContent>
            <CardFooter>
              <p className="text-muted-foreground px-8 text-center text-sm">
                By clicking login, you agree to our{" "}
                <a
                  href="/terms"
                  className="hover:text-primary underline underline-offset-4"
                >
                  Terms of Service
                </a>{" "}
                and{" "}
                <a
                  href="/privacy"
                  className="hover:text-primary underline underline-offset-4"
                >
                  Privacy Policy
                </a>
                .
              </p>
            </CardFooter>
          </Card>
        </div>
      </div>
      {isRedirecting && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-white/80 dark:bg-gray-950/80 backdrop-blur-sm">
          <div className="relative w-full max-w-sm mx-4 rounded-2xl bg-white dark:bg-gray-900 shadow-xl border border-gray-200 dark:border-gray-800 p-8 text-center">
            {/* Spinner */}
            <div className="relative flex items-center justify-center mb-6">
              <div className="h-16 w-16 rounded-full border-4 border-blue-500/20"></div>
              <div className="absolute h-16 w-16 rounded-full border-4 border-blue-600 border-t-transparent animate-spin"></div>
            </div>

            {/* Title */}
            <h2 className="text-xl font-semibold text-gray-900 dark:text-white">
              Redirecting
            </h2>

            {/* Subtext */}
            <p className="mt-2 text-sm text-gray-600 dark:text-gray-400 leading-relaxed">
              Taking you to the secure login service.
              <br />
              This will only take a moment.
            </p>

            {/* Optional subtle progress bar */}
            <div className="mt-6 h-1 w-full overflow-hidden rounded-full bg-gray-200 dark:bg-gray-800">
              <div className="h-full w-1/3 bg-blue-600 animate-[loading_1.2s_ease-in-out_infinite]"></div>
            </div>
          </div>
        </div>
      )}
    </>
  );
};

export default Login;
