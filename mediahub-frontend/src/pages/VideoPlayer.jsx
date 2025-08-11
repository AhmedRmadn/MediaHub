import React, { useEffect, useRef, useState } from "react";
import { Link, useLoaderData } from "react-router-dom";
import Hls from "hls.js";
import Plyr from "plyr";
import "plyr/dist/plyr.css";

export default function VideoPlayer() {
  const videoData = useLoaderData();
  const videoRef = useRef(null);
  const hlsRef = useRef(null);
  const playerRef = useRef(null);

  // Local loading state for video player readiness
  const [isPlayerReady, setIsPlayerReady] = useState(false);

  useEffect(() => {
    if (!videoData?.videoUrl) return;

    const { videoUrl, thumbnailsUrl } = videoData;
    const video = videoRef.current;

    if (!video) return;

    setIsPlayerReady(false); // Reset loader state before initializing

    if (Hls.isSupported()) {
      const hls = new Hls();
      hlsRef.current = hls;
      hls.loadSource(videoUrl);
      hls.attachMedia(video);

      hls.on(Hls.Events.MANIFEST_PARSED, (_, data) => {
        const levels = data.levels;
        const qualityHeights = [...new Set(levels.map((l) => l.height))].sort(
          (a, b) => b - a
        );
        const availableQualities = [-1, ...qualityHeights];

        const player = new Plyr(video, {
          controls: [
            "play",
            "progress",
            "current-time",
            "mute",
            "volume",
            "captions",
            "settings",
            "fullscreen",
          ],
          settings: ["quality", "speed", "captions"],
          i18n: { qualityLabel: { "-1": "Auto" } },
          previewThumbnails: thumbnailsUrl
            ? { enabled: true, src: thumbnailsUrl }
            : undefined,
          quality: {
            default: -1,
            options: availableQualities,
            forced: true,
            onChange: (quality) => {
              hls.currentLevel =
                quality === -1
                  ? -1
                  : levels.findIndex((l) => l.height === quality);
            },
          },
        });

        playerRef.current = player;
        setIsPlayerReady(true); // Player is ready to show
      });

      return () => {
        hls.destroy();
        playerRef.current?.destroy();
      };
    } else if (video.canPlayType("application/vnd.apple.mpegurl")) {
      video.src = videoUrl;
      playerRef.current = new Plyr(video);
      setIsPlayerReady(true);
    }
  }, [videoData]);

  // Show global loader until we have data
  if (!videoData) {
    return (
      <div className="flex items-center justify-center h-[50vh] text-white">
        <div className="text-center space-y-6">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-[#8cb369] mx-auto"></div>
          <p className="text-[#8cb369] text-lg">Loading video...</p>
        </div>
      </div>
    );
  }

  const {
    title,
    description,
    uploaderFirstName,
    uploaderLastName,
    uploaderUserName,
    duration,
    uploaderAvatar,
    posterUrl,
  } = videoData;

  return (
    <>
      {/* Title */}
      <div className="mb-8">
        <h1 className="text-4xl font-extrabold bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] bg-clip-text text-transparent mb-3">
          {title || "Untitled Video"}
        </h1>
        <div className="w-32 h-1 bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] rounded-full shadow-lg"></div>
      </div>

      {/* Video Player */}
      <div className="relative rounded-2xl overflow-hidden shadow-2xl bg-black border border-white/20 mb-8">
        {!isPlayerReady && (
          <div className="absolute inset-0 flex items-center justify-center bg-black/80 z-10 backdrop-blur-sm">
            <div className="text-center space-y-4">
              <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-[#8cb369] mx-auto"></div>
              <p className="text-white text-lg font-medium">
                Preparing video player...
              </p>
              <p className="text-[#8cb369] text-sm">
                This may take a few moments
              </p>
            </div>
          </div>
        )}
        <video
          ref={videoRef}
          className="w-full aspect-video"
          controls
          playsInline
          poster={posterUrl || ""}
        />
      </div>

      {/* Modern Uploader Info Card */}
      <div className="bg-gradient-to-r from-slate-800/50 to-slate-700/50 backdrop-blur-sm border border-white/10 rounded-2xl p-6 mb-8 shadow-xl">
        <Link
          to={`/user/${uploaderUserName}`}
          className="flex items-center gap-6 group hover:scale-[1.02] transition-all duration-300"
        >
          {/* Avatar with modern border */}
          <div className="relative">
            <div className="w-20 h-20 rounded-full p-1 bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] shadow-lg">
              <img
                src={uploaderAvatar || "/no_profile.png"}
                alt={`${uploaderFirstName || ""} ${uploaderLastName || ""}`}
                className="w-full h-full rounded-full object-cover border-2 border-slate-800"
              />
            </div>
            {/* Online status indicator */}
            <div className="absolute -bottom-1 -right-1 w-5 h-5 bg-[#5b8e7d] rounded-full border-3 border-slate-800 flex items-center justify-center">
              <div className="w-2 h-2 bg-white rounded-full"></div>
            </div>
          </div>

          {/* User Info */}
          <div className="flex-1">
            <h2 className="text-xl font-bold text-white group-hover:text-[#8cb369] transition-colors duration-300 mb-1">
              {uploaderFirstName} {uploaderLastName}
            </h2>
            <p className="text-[#8cb369] font-medium mb-2">
              @{uploaderUserName}
            </p>
            <div className="flex items-center gap-4 text-sm text-slate-400">
              <span className="flex items-center gap-2">
                <div className="w-2 h-2 bg-[#f4a259] rounded-full"></div>
                {duration || "Unknown duration"}
              </span>
              <span className="flex items-center gap-2">
                <div className="w-2 h-2 bg-[#f4e285] rounded-full"></div>
                Creator
              </span>
            </div>
          </div>

          {/* Arrow indicator */}
          <div className="text-[#8cb369] group-hover:translate-x-1 transition-transform duration-300">
            <svg
              className="w-6 h-6"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M9 5l7 7-7 7"
              />
            </svg>
          </div>
        </Link>
      </div>

      {/* Modern Description Card */}
      <div className="bg-gradient-to-r from-slate-800/30 to-slate-700/30 backdrop-blur-sm border border-white/10 rounded-2xl p-6 shadow-xl">
        <div className="flex items-center gap-3 mb-4">
          <div className="w-8 h-8 bg-gradient-to-r from-[#8cb369] to-[#5b8e7d] rounded-lg flex items-center justify-center">
            <svg
              className="w-4 h-4 text-white"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
              />
            </svg>
          </div>
          <h3 className="text-xl font-bold text-white">Description</h3>
        </div>

        <div className="bg-slate-800/50 rounded-xl p-4 border border-white/5">
          <p className="text-slate-300 leading-relaxed whitespace-pre-line text-sm">
            {description || "No description available for this video."}
          </p>
        </div>
      </div>
    </>
  );
}
