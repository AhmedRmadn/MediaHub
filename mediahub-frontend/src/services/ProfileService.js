export async function fetchUserProfile() {
  const res = await fetch("http://localhost:7070/USER-PROFILE/profile", {
    credentials: "include",
  });

  if (!res.ok) {
    throw new Error("Unauthorized or failed to fetch profile");
  }

  const json = await res.json();
  return json.data; // access data after resolving json
}

export async function fetchUserProfileByUserName(userName) {
  const res = await fetch(
    `http://localhost:7070/USER-PROFILE/profile/${userName}`,
    {
      credentials: "include",
    }
  );

  if (!res.ok) {
    throw new Error("could not load user page try again later");
  }

  const json = await res.json();
  return json.data; // access data after resolving json
}

export async function updateUserProfile(profileImage) {
  const formData = new FormData();
  formData.append("profile-image", profileImage);

  const res = await fetch(
    "http://localhost:7070/USER-PROFILE/profile/update-profile-image",
    {
      method: "POST",
      credentials: "include",
      body: formData,
    }
  );

  if (!res.ok) {
    const errorText = await res.text();
    throw new Error(`Update profile image failed: ${res.status} ${errorText}`);
  }
}

export async function updateUserCover(coverImage) {
  const formData = new FormData();
  formData.append("cover-image", coverImage);

  const res = await fetch(
    "http://localhost:7070/USER-PROFILE/profile/update-cover-image",
    {
      method: "POST",
      credentials: "include",
      body: formData,
    }
  );

  if (!res.ok) {
    const errorText = await res.text();
    throw new Error(`Update cover image failed: ${res.status} ${errorText}`);
  }
}
