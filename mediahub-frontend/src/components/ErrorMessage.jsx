import React from "react";
import { AlertCircle, RefreshCw, XCircle } from "lucide-react";

const ErrorMessage = ({
  error,
  onRetry,
  title = "Something went wrong",
  variant = "error",
  className = "",
  showRetry = true,
}) => {
  const variants = {
    error: {
      icon: XCircle,
      bgColor: "bg-[#bc4b51]/20",
      borderColor: "border-[#bc4b51]/30",
      textColor: "text-[#bc4b51]",
      iconColor: "text-[#bc4b51]",
    },
    warning: {
      icon: AlertCircle,
      bgColor: "bg-[#f4a259]/20",
      borderColor: "border-[#f4a259]/30",
      textColor: "text-[#f4a259]",
      iconColor: "text-[#f4a259]",
    },
    info: {
      icon: AlertCircle,
      bgColor: "bg-[#8cb369]/20",
      borderColor: "border-[#8cb369]/30",
      textColor: "text-[#8cb369]",
      iconColor: "text-[#8cb369]",
    },
  };

  const currentVariant = variants[variant];
  const IconComponent = currentVariant.icon;

  return (
    <div
      className={`rounded-xl border ${currentVariant.bgColor} ${currentVariant.borderColor} p-6 ${className}`}
    >
      <div className="flex items-start space-x-3">
        <IconComponent
          className={`w-6 h-6 mt-0.5 ${currentVariant.iconColor} flex-shrink-0`}
        />

        <div className="flex-1 min-w-0">
          <h3
            className={`text-lg font-semibold ${currentVariant.textColor} mb-2`}
          >
            {title}
          </h3>

          {error && (
            <p className="text-white/80 text-sm leading-relaxed mb-4">
              {typeof error === "string"
                ? error
                : error.message || "An unexpected error occurred"}
            </p>
          )}

          {showRetry && onRetry && (
            <button
              onClick={onRetry}
              className="inline-flex items-center gap-2 bg-white/10 hover:bg-white/20 text-white font-medium px-4 py-2 rounded-lg transition-all duration-200 hover:scale-105 active:scale-95 border border-white/20"
            >
              <RefreshCw className="w-4 h-4" />
              Try Again
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default ErrorMessage;
