import React, { useState } from "react";
import { toast } from "sonner";
import { RiShieldKeyholeLine } from "react-icons/ri";
import { ImSpinner2 } from "react-icons/im";

const OAuthLogin: React.FC = () => {
  const [isLoading, setIsLoading] = useState(false);

  // Generate random code_verifier for PKCE
  const generateCodeVerifier = (): string => {
    const array = new Uint8Array(32);
    window.crypto.getRandomValues(array);
    return Array.from(array, (dec) => ("0" + dec.toString(16)).substr(-2)).join(
      "",
    );
  };

  // Generate code_challenge (SHA256) - S256 method
  const generateCodeChallenge = async (verifier: string): Promise<string> => {
    const encoder = new TextEncoder();
    const data = encoder.encode(verifier);
    const digest = await window.crypto.subtle.digest("SHA-256", data);
    return btoa(String.fromCharCode(...new Uint8Array(digest)))
      .replace(/\+/g, "-")
      .replace(/\//g, "_")
      .replace(/=/g, "");
  };

  const loginWithJKLR = async () => {
    setIsLoading(true);

    try {
      const codeVerifier = generateCodeVerifier();
      const codeChallenge = await generateCodeChallenge(codeVerifier);

      const clientId = "demo.bhunaksha"; // ← Change to real client ID for production
      const clientConsent = true; // ← Hardcode to true for public clients (no consent screen)
      const redirectUri = "https://bhunaksha.nic.in/bhunaksha/callback"; // ← Real callback URL from Bhunaksha
      const state = crypto.randomUUID();
      const codeChallengeMethod = "S256";

      // Save for debugging / future use
      sessionStorage.setItem("pkce_code_verifier", codeVerifier);
      sessionStorage.setItem("sso_state", state);

      const url =
        `http://localhost:5173/login?` +
        `sso_client_id=${encodeURIComponent(clientId)}&` +
        `sso_redirect_uri=${encodeURIComponent(redirectUri)}&` +
        `sso_user_consent=${encodeURIComponent(clientConsent)}&` +
        `state=${encodeURIComponent(state)}&` +
        `code_challenge=${encodeURIComponent(codeChallenge)}&` +
        `code_challenge_method=${encodeURIComponent(codeChallengeMethod)}`;

      console.log("🔐 Initiating SSO with PKCE - Code Challenge generated");
      window.location.href = url;
    } catch (error) {
      console.error("Failed to initiate SSO with PKCE:", error);
      toast.error("Failed to start login. Please try again.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <button
      onClick={loginWithJKLR}
      disabled={isLoading}
      title="Login with JKLR"
      className="p-2 border-r border-gray-300 dark:border-gray-600 hover:bg-gray-100 dark:hover:bg-gray-700 transition disabled:opacity-50 focus:outline-none focus:ring-2 focus:ring-blue-500/40"
    >
      {isLoading ? (
        <ImSpinner2 className="h-5 w-5 animate-spin text-gray-400" />
      ) : (
        <RiShieldKeyholeLine className="h-5 w-5 text-gray-600 dark:text-gray-400" />
      )}
    </button>
  );
};

export default OAuthLogin;
