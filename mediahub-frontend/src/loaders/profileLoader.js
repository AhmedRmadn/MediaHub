import { fetchUserProfileByUserName } from "../services/ProfileService";
import { fetchUserVideoByUserName } from "../services/StreamService";
export default async function profileLoader({ params }) {
  const { userName } = params;

  try {
    const [user, videos] = await Promise.all([
      fetchUserProfileByUserName(userName),
      fetchUserVideoByUserName(userName),
    ]);
    console.log("user ", user);
    return { user, videos };
  } catch (error) {
    console.error("Failed to load user data", error);
    throw error;
  }
}
