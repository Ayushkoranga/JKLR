import React from "react";

const OAuthLogin: React.FC = () => {
  const loginWithJKLR = () => {
    const clientId = "bhunaksha123";
    const redirectUri = "https://bhunaksha.com/callback";
    const state = crypto.randomUUID();

    const url = `http://localhost:5173/login?sso_client_id=${clientId}&sso_redirect_uri=${encodeURIComponent(
      redirectUri,
    )}&state=${state}`;

    window.location.href = url;
  };

  return <button onClick={loginWithJKLR}>Login with JKLR</button>;
};

export default OAuthLogin;
