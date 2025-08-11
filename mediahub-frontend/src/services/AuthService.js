export async function login(authData) {
  const auth = await fetch("http://localhost:7070/USER-AUTH/auth/signin", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include", // <--- REQUIRED
    body: JSON.stringify(authData),
  });

  if (!auth.ok) {
    // Try to parse error message from response body
    const errorData = await auth.json();
    throw new Error(errorData.message || "Login failed");
  }

  // If OK, parse and return the JSON data
  return auth.json();
}


export async function register(authData) {
  const auth = await fetch("http://localhost:7070/USER-AUTH/auth/signup", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include", // <--- REQUIRED
    body: JSON.stringify(authData),
  });

  if (!auth.ok) {
    // Try to parse error message from response body
    const errorData = await auth.json();
    throw new Error(errorData.message || "signup failed");
  }

  // If OK, parse and return the JSON data
  return auth.json();
}

export async function signout() {
  const auth = await fetch("http://localhost:7070/USER-AUTH/auth/signout", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include", // <--- REQUIRED
  });

  if (!auth.ok) {
    const errorData = await auth.json();
    throw new Error(errorData.message || "signout failed");
  }
}