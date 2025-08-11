import { useState, useEffect } from "react";
import VideoCard from "../components/VideoCard";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";
import { useAllVideos } from "../hooks/useAllVideos";
import { RefreshCw, Video, TrendingUp } from "lucide-react";

export default function Home() {
  const { videosLoading, isError, videos, error } = useAllVideos();
  const [isRefreshing, setIsRefreshing] = useState(false);

  // Simulate refresh animation
  const handleRefresh = async () => {
    setIsRefreshing(true);
    // Force refetch
    window.location.reload();
  };

  // Loading state with skeleton
  if (videosLoading) {
    return (
      <div className="space-y-8">
        {/* Hero Section */}
        <div className="text-center space-y-4 py-12">
          <div className="w-20 h-20 mx-auto bg-gradient-to-br from-[#8cb369] to-[#5b8e7d] rounded-full flex items-center justify-center shadow-2xl">
            <Video className="w-10 h-10 text-white" />
          </div>
          <h1 className="text-4xl font-bold bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] bg-clip-text text-transparent">
            Welcome to MediaHub
          </h1>
          <p className="text-slate-300 text-lg max-w-2xl mx-auto">
            Discover amazing videos from creators around the world
          </p>
        </div>

        {/* Loading Grid */}
        <div className="grid gap-6 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {[...Array(8)].map((_, index) => (
            <div key={index} className="animate-pulse">
              <div className="aspect-video bg-gradient-to-br from-white/5 to-white/10 rounded-xl mb-4"></div>
              <div className="space-y-3">
                <div className="h-4 bg-white/5 rounded w-3/4"></div>
                <div className="h-3 bg-white/5 rounded w-1/2"></div>
              </div>
            </div>
          ))}
        </div>
      </div>
    );
  }

  // Error state
  if (isError) {
    return (
      <div className="max-w-2xl mx-auto py-12">
        <ErrorMessage
          error={error}
          onRetry={handleRefresh}
          title="Failed to load videos"
          variant="error"
        />
      </div>
    );
  }

  // Empty state
  if (!videos || videos.length === 0) {
    return (
      <div className="text-center py-16 space-y-6">
        <div className="w-24 h-24 mx-auto bg-gradient-to-br from-[#8cb369]/20 to-[#5b8e7d]/20 rounded-full flex items-center justify-center">
          <Video className="w-12 h-12 text-[#8cb369]" />
        </div>
        <h2 className="text-2xl font-bold text-white">No videos found</h2>
        <p className="text-slate-300 max-w-md mx-auto">
          It looks like there are no videos available right now. Check back
          later or be the first to upload!
        </p>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Hero Section */}
      <div className="text-center space-y-4 py-8">
        <div className="flex items-center justify-center gap-3 mb-4">
          <div className="w-16 h-16 bg-gradient-to-br from-[#8cb369] to-[#5b8e7d] rounded-full flex items-center justify-center shadow-lg">
            <TrendingUp className="w-8 h-8 text-white" />
          </div>
          <h1 className="text-3xl font-bold bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] bg-clip-text text-transparent">
            Trending Videos
          </h1>
        </div>
        <p className="text-slate-300 text-lg max-w-2xl mx-auto">
          Discover the latest and most popular content from our community
        </p>
      </div>

      {/* Videos Grid */}
      <div className="grid gap-6 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        {videos.map((video) => (
          <VideoCard key={video.id} video={video} />
        ))}
      </div>

      {/* Refresh Button */}
      <div className="text-center pt-8">
        <button
          onClick={handleRefresh}
          disabled={isRefreshing}
          className="inline-flex items-center gap-2 bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] hover:from-[#7aa058] hover:to-[#4a7d6c] text-white font-medium px-6 py-3 rounded-lg transition-all duration-200 hover:scale-105 active:scale-95 shadow-lg hover:shadow-xl"
        >
          <RefreshCw
            className={`w-5 h-5 ${isRefreshing ? "animate-spin" : ""}`}
          />
          {isRefreshing ? "Refreshing..." : "Refresh Videos"}
        </button>
      </div>
    </div>
  );
}
