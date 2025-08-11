import { useMutation } from "@tanstack/react-query";
import { initUpload, uploadPoster, uploadChunk, CHUNK_SIZE } from "../services/uploadService";
import { parallelUploadChunks } from "../utils/progressUtils";
import { toast } from "react-hot-toast";

export function useUpload() {
  return useMutation({
    mutationFn: async ({ file, poster, title, description, onProgress }) => {
      const totalChunks = Math.ceil(file.size / CHUNK_SIZE);

      // Step 1: Init upload
      const { uploadId } = await initUpload({
        totalChunks,
        fileName: file.name,
        title,
        description,
      });

      // Step 2: Upload poster
      if (poster) {
        await uploadPoster(uploadId, poster);
      }

      // Step 3: Upload chunks in parallel
      await parallelUploadChunks({
        file,
        totalChunks,
        uploadId,
        concurrency: 4,
        onProgress,
        uploadFn: uploadChunk,
      });

      return uploadId;
    },
    onSuccess: () => {
      toast.success("Upload complete!");
    },
    onError: (err) => {
      toast.error(err.message || "Upload failed");
    },
  });
}
