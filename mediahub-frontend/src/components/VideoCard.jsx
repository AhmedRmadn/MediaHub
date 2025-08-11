import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Play, Clock, User } from "lucide-react";

export default function VideoCard({ video, type = "avatar" }) {
  const [isHovered, setIsHovered] = useState(false);
  const [imageError, setImageError] = useState(false);
  const [videoError, setVideoError] = useState(false);
  const navigate = useNavigate();

  const handleImageError = () => setImageError(true);
  const handleVideoError = () => setVideoError(true);

  return (
    <div
      className="group bg-gradient-to-br from-white/5 to-white/10 border border-white/20 rounded-xl overflow-hidden hover:scale-[1.02] transition-all duration-300 cursor-pointer shadow-lg hover:shadow-2xl hover:shadow-[#8cb369]/20"
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
      onClick={() => navigate(`/video/${video.id}`)}
    >
      {/* Thumbnail / Preview */}
      <div className="aspect-video bg-gradient-to-br from-slate-800 to-slate-900 relative overflow-hidden">
        {/* Subtle play badge in corner (improves preview visibility) */}
        <div className="absolute top-2 left-2 z-10">
          <div className="px-2 py-1 rounded-md bg-black/60 text-white text-xs font-medium backdrop-blur-sm border border-white/10 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center gap-1">
            <Play className="w-3 h-3" />
            Preview
          </div>
        </div>

        {/* Video preview or image */}
        {isHovered && video.previewUrl && !videoError ? (
          <video
            src={video.previewUrl}
            poster={video.posterUrl || "/no_poster.png"}
            autoPlay
            muted
            loop
            playsInline
            className="absolute inset-0 w-full h-full object-cover transition-transform duration-300 group-hover:scale-110"
            onError={handleVideoError}
          />
        ) : (
          <img
            src={
              imageError || !video.posterUrl
                ? "/no_poster.png"
                : video.posterUrl
            }
            alt={video.title}
            className="w-full h-full object-cover transition-transform duration-300 group-hover:scale-110"
            onError={handleImageError}
          />
        )}

        {/* Duration badge */}
        {video.duration && (
          <span className="absolute bottom-3 right-3 bg-black/80 text-white text-xs px-2 py-1 rounded-lg backdrop-blur-sm flex items-center gap-1">
            <Clock size={12} />
            {video.duration}
          </span>
        )}

        {/* Gradient overlay */}
        <div className="absolute inset-0 bg-gradient-to-t from-black/60 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300" />
      </div>

      {/* Video Info */}
      <div className="p-4 space-y-3">
        {/* Title */}
        <h3 className="font-semibold text-white text-lg leading-tight line-clamp-2 group-hover:text-[#8cb369] transition-colors duration-200">
          {video.title}
        </h3>

        {/* Uploader Info */}
        <div className="flex items-center gap-3">
          {type === "avatar" && (
            <div className="relative">
              <img
                src={video.uploaderAvatar || "/no_profile.png"}
                alt={`${video.uploaderFirstName} ${video.uploaderLastName}`}
                className="w-10 h-10 rounded-full object-cover border-2 border-white/20 group-hover:border-[#8cb369] transition-colors duration-200"
                onError={(e) => {
                  e.target.src = "/no_profile.png";
                }}
              />
              <div className="absolute -bottom-1 -right-1 w-4 h-4 bg-[#8cb369] rounded-full border-2 border-white flex items-center justify-center">
                <User size={10} className="text-white" />
              </div>
            </div>
          )}

          <div className="flex-1 min-w-0">
            <p className="text-sm font-medium text-[#8cb369] group-hover:text-[#7aa058] transition-colors duration-200 truncate">
              {video.uploaderFirstName} {video.uploaderLastName}
            </p>
            {video.uploadTime && (
              <p className="text-xs text-[#8cb369]/60 group-hover:text-[#8cb369]/80 transition-colors duration-200">
                {video.uploadTime}
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
