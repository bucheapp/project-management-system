type LoginStatusResponse = {
  loggedIn: boolean;
};

type AccessTokenResponse = {
  token: string;
};

export async function getAccessToken(
  accessToken: string | null,
  setAccessToken: (token: string) => void,
): Promise<string | null> {
  if (accessToken !== null) {
    return accessToken;
  }

  const statusResponse = await fetch(
    "http://localhost:8080/api/auth/status",
    {
      method: "GET",
      credentials: "include",
    },
  );

  const status: LoginStatusResponse = await statusResponse.json();

  if (!status.loggedIn) {
    return null;
  }

  const refreshResponse = await fetch(
    "http://localhost:8080/api/auth/refresh",
    {
      method: "POST",
      credentials: "include",
    },
  );

  const data: AccessTokenResponse = await refreshResponse.json();

  setAccessToken(data.token);

  return data.token;
}