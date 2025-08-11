import { fetchVideo } from "../services/StreamService";
export default async function videoLoader({ params }) {
  return await fetchVideo(params.videoId);
}
