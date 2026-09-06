type AccessTokenResponse = {
  token: string;
};

type ErrorResponse = {
  status: number;
  code: string;
};

type FetchWithAuthOptions = {
  url: string;
  method?: string;
  headers?: HeadersInit;
  body?: BodyInit | null;
  nowAccessToken: string | null;
  setAccessToken: (token: string) => void;
};

export const fetchWithAuth = async ({
  url,
  method = "GET",
  headers = {},
  body = null,
  nowAccessToken,
  setAccessToken,
}: FetchWithAuthOptions): Promise<Response> => {
  const request = async (token: string | null) => {
    const requestHeaders = new Headers(headers);

    if (token !== null) {
      requestHeaders.set(
        "Authorization",
        `Bearer ${token}`,
      );
    }

    return fetch(url, {
      method,
      headers: requestHeaders,
      body,
    });
  };

  let response = await request(nowAccessToken);

  if (response.status !== 401) {
    return response;
  }

  const errorResponse: ErrorResponse =
    await response.json();

  if (errorResponse.code !== "INVALID_ACCESS_TOKEN") {
    return new Response(
      JSON.stringify(errorResponse),
      {
        status: 401,
        headers: {
          "Content-Type": "application/json",
        },
      },
    );
  }

  const refreshResponse = await fetch(
    "http://localhost:8080/api/auth/refresh",
    {
      method: "POST",
      credentials: "include",
    },
  );

  if (!refreshResponse.ok) {
    return refreshResponse;
  }

  const { token }: AccessTokenResponse =
    await refreshResponse.json();

  setAccessToken(token);

  return request(token);
};
