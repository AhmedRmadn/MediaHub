const API_BASE = "http://localhost:7070/UPLOADVIDEOS/mediahub";
const CHUNK_SIZE = 5 * 1024 * 1024; // 5MB

export async function initUpload({ totalChunks, fileName, title, description }) {
  const res = await fetch(`${API_BASE}/init-upload`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify({ totalChunks, fileName, title, description }),
  });
  if (!res.ok) throw new Error(`Init failed: ${res.status}`);
  return res.json();
}

export async function uploadPoster(uploadId, posterFile) {
  const formData = new FormData();
  formData.append("poster", posterFile);

  const res = await fetch(
    `${API_BASE}/upload-poster?uploadSessionId=${encodeURIComponent(uploadId)}`,
    {
      method: "POST",
      credentials: "include",
      body: formData,
    }
  );
  if (!res.ok) throw new Error(`Poster upload failed: ${res.status}`);
}

export async function uploadChunk(uploadId, file, chunkIndex) {
  const start = chunkIndex * CHUNK_SIZE;
  const end = Math.min(start + CHUNK_SIZE, file.size);
  const chunk = file.slice(start, end);

  const formData = new FormData();
  formData.append("chunk", chunk);
  formData.append("chunkIndex", chunkIndex);
  formData.append("totalChunks", Math.ceil(file.size / CHUNK_SIZE));
  formData.append("fileName", file.name);

  const res = await fetch(
    `${API_BASE}/upload-chunk?uploadSessionId=${encodeURIComponent(uploadId)}`,
    {
      method: "POST",
      credentials: "include",
      body: formData,
    }
  );
  if (!res.ok) throw new Error(`Chunk ${chunkIndex} failed: ${res.status}`);
}

export { CHUNK_SIZE };
