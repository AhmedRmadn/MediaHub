import { useQuery } from "@tanstack/react-query";
import { fetchAllVideos } from "../services/StreamService";

export function useAllVideos() {
  const {
    isPending: videosLoading,
    data: videos,
    error,
    isError,
    refetch,
  } = useQuery({
    queryKey: ["videosHome"],
    queryFn: fetchAllVideos,
    retry: 3,
    retryDelay: (attemptIndex) => Math.min(1000 * 2 ** attemptIndex, 30000),
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  });

  return {
    videosLoading,
    error,
    videos,
    isError,
    refetch,
  };
}
