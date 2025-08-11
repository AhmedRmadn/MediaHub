import { useState, useRef } from "react";
import { useUpload } from "../hooks/useUpload";
import { useUserProfile } from "../hooks/useUserProfile";
import { useNavigate } from "react-router-dom";
import Button from "../components/ui/Button";
import Input from "../components/ui/Input";
import {
  Upload as UploadIcon,
  Image as ImageIcon,
  FileVideo,
  Loader2,
  Info,
  Sparkles,
  SquarePlay,
} from "lucide-react";

function Upload() {
  const [progress, setProgress] = useState(0);
  const [posterName, setPosterName] = useState("");
  const [videoName, setVideoName] = useState("");
  const [posterPreview, setPosterPreview] = useState(null);
  const { profileLoading, isError, user } = useUserProfile();
  const navigate = useNavigate();
  const isAuthUser = !!user;

  const { mutate: startUpload, isPending: isLoading } = useUpload();

  const posterDropRef = useRef(null);
  const videoDropRef = useRef(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    const file = e.target.video.files[0];
    const poster = e.target.poster.files[0];
    const title = e.target.title.value;
    const description = e.target.description.value;

    if (!file) return alert("Please select a video");

    startUpload({
      file,
      poster,
      title,
      description,
      onProgress: setProgress,
    });
  };

  if (!isAuthUser) {
    navigate("/login", { replace: true });
  }

  if (profileLoading) {
    return (
      <div className="flex items-center justify-center h-[50vh]">
        <div className="text-center space-y-4">
          <Loader2 className="w-10 h-10 text-[#8cb369] animate-spin mx-auto" />
          <p className="text-slate-200">Loading profile...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto text-white py-8">
      {/* Title */}
      <div className="text-center mb-8">
        <div className="w-16 h-16 mx-auto mb-4 bg-[#8cb369] rounded-xl flex items-center justify-center">
          <SquarePlay className="w-8 h-8 text-white" />
        </div>
        <h1 className="text-3xl font-bold">Upload Video</h1>
        <p className="text-slate-300">Share your creation with the world</p>
      </div>

      <form
        onSubmit={handleSubmit}
        className="space-y-6 bg-slate-800 border border-slate-600 rounded-2xl p-6"
      >
        {/* Title */}
        <Input
          label="Title"
          name="title"
          placeholder="Video title"
          fullWidth
          required
          disabled={isLoading}
        />

        {/* Description */}
        <div>
          <label className="block text-sm font-medium text-slate-200 mb-2">
            Description <span className="text-slate-400">(max 100 chars)</span>
          </label>
          <textarea
            name="description"
            placeholder="Short description..."
            maxLength={100}
            required
            disabled={isLoading}
            className="w-full px-4 py-3 bg-slate-700 border border-slate-500 rounded-lg text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-[#8cb369] focus:border-[#8cb369] resize-none disabled:opacity-50 disabled:cursor-not-allowed"
          />
        </div>

        {/* Poster Upload */}
        <div>
          <label className="block text-sm font-medium text-slate-200 mb-2">
            Poster Image (JPG)
          </label>
          <label
            ref={posterDropRef}
            className={`flex flex-col items-center justify-center w-full px-6 py-10 border-2 border-dashed rounded-xl transition-all duration-200 ${
              isLoading
                ? "bg-slate-700 border-slate-500 cursor-not-allowed opacity-50"
                : "bg-slate-700 border-slate-500 cursor-pointer hover:border-[#8cb369] hover:scale-[1.01]"
            }`}
          >
            <ImageIcon className="w-10 h-10 text-[#8cb369] mb-3" />
            <span className="text-slate-300 text-sm">
              {posterName ? "Change image" : "Click to select image"}
            </span>
            <input
              type="file"
              name="poster"
              accept="image/jpeg"
              className="hidden"
              disabled={isLoading}
              onChange={(e) => {
                const file = e.target.files[0];
                if (file) {
                  setPosterName(file.name);
                  setPosterPreview(URL.createObjectURL(file));
                }
              }}
            />
          </label>
          {posterName && (
            <div className="mt-3">
              <p className="text-sm text-slate-300">Selected: {posterName}</p>
              {posterPreview && (
                <img
                  src={posterPreview}
                  alt="Poster Preview"
                  className="mt-2 rounded-xl max-h-56 border border-white/20"
                />
              )}
            </div>
          )}
        </div>

        {/* Video Upload */}
        <div>
          <label className="block text-sm font-medium text-slate-200 mb-2">
            Video File (MP4)
          </label>
          <label
            ref={videoDropRef}
            className={`flex flex-col items-center justify-center w-full px-6 py-10 border-2 border-dashed rounded-xl transition-all duration-200 ${
              isLoading
                ? "bg-slate-700 border-slate-500 cursor-not-allowed opacity-50"
                : "bg-slate-700 border-slate-500 cursor-pointer hover:border-[#8cb369] hover:scale-[1.01]"
            }`}
          >
            <FileVideo className="w-10 h-10 text-[#8cb369] mb-3" />
            <span className="text-slate-300 text-sm">
              {videoName ? "Change video" : "Click to select video"}
            </span>
            <input
              type="file"
              name="video"
              accept="video/mp4"
              className="hidden"
              required
              disabled={isLoading}
              onChange={(e) => {
                const file = e.target.files[0];
                if (file) setVideoName(file.name);
              }}
            />
          </label>
          {videoName && (
            <p className="mt-2 text-sm text-slate-300">Selected: {videoName}</p>
          )}
        </div>

        {/* Progress */}
        {progress > 0 && (
          <div>
            <div className="w-full bg-slate-700 rounded-full h-3 overflow-hidden">
              <div
                className="bg-[#8cb369] h-3 rounded-full transition-all"
                style={{ width: `${progress}%` }}
              />
            </div>
            <p className="text-sm mt-2 text-slate-200">{progress}%</p>
          </div>
        )}

        {/* Submit Button */}
        <Button
          type="submit"
          variant="primary"
          size="lg"
          fullWidth
          loading={isLoading}
          icon={<UploadIcon size={20} />}
        >
          {isLoading ? "Uploading..." : "Start Upload"}
        </Button>

        {/* Info */}
        <div className="flex items-start gap-3 text-slate-300 text-sm border-t border-white/10 pt-4">
          <Info className="w-4 h-4 mt-0.5 text-slate-400" />
          <p>
            Please ensure your video is in MP4 format and the poster is a JPG
            image. Maximum description length is 100 characters.
          </p>
        </div>
      </form>
    </div>
  );
}

export default Upload;
