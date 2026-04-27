const API_GATEWAY_URL = "http://127.0.0.1:8888";

async function apiFetch(method, path, body = null, extraHeaders = {}) {
  const url = API_GATEWAY_URL + path;
  const options = {
    method,
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...extraHeaders
    }
  };

  if (body !== null) {
    options.body = JSON.stringify(body);
  }

  console.log(
    "%c[API REQUEST]",
    "background:#1d4ed8;color:#fff;padding:2px 6px;border-radius:4px;font-weight:bold;",
    method,
    path,
    "Body:",
    body
  );

  let response;
  let json;

  try {
    response = await fetch(url, options);
    json = await response.json().catch(() => null);
  } catch (networkError) {
    console.log(
      "%c[API ERROR]",
      "background:#b91c1c;color:#fff;padding:2px 6px;border-radius:4px;font-weight:bold;",
      method,
      path,
      networkError
    );
    throw new Error("Network error: " + networkError.message);
  }

  console.log(
    "%c[API RESPONSE]",
    "background:#047857;color:#fff;padding:2px 6px;border-radius:4px;font-weight:bold;",
    response.status,
    response.statusText,
    "Body:",
    json
  );

  if (!response.ok) {
    const message = (json && json.message) ? json.message : ("HTTP " + response.status);
    throw new Error(message);
  }

  if (json && json.success === false) {
    throw new Error(json.message || "Request failed");
  }

  return json;
}
