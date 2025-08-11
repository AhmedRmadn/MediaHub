import React from "react";
import { Loader2 } from "lucide-react";

const Button = ({
  children,
  variant = "primary",
  size = "md",
  disabled = false,
  loading = false,
  fullWidth = false,
  onClick,
  type = "button",
  className = "",
  icon,
  iconPosition = "left",
  ...props
}) => {
  const baseClasses =
    "inline-flex items-center justify-center font-semibold rounded-lg transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-slate-900 disabled:opacity-50 disabled:cursor-not-allowed";

  const variants = {
    primary:
      "bg-[#8cb369] hover:bg-[#7aa058] text-white shadow-lg hover:shadow-xl focus:ring-[#8cb369] hover:scale-105 active:scale-95",
    secondary:
      "bg-[#f4e285] hover:bg-[#e6d675] text-slate-800 border border-[#f4e285] hover:border-[#e6d675] focus:ring-[#f4e285] hover:scale-105 active:scale-95",
    success:
      "bg-[#5b8e7d] hover:bg-[#4a7d6c] text-white shadow-lg hover:shadow-xl focus:ring-[#5b8e7d] hover:scale-105 active:scale-95",
    danger:
      "bg-[#bc4b51] hover:bg-[#ab3a40] text-white shadow-lg hover:shadow-xl focus:ring-[#bc4b51] hover:scale-105 active:scale-95",
    warning:
      "bg-[#f4a259] hover:bg-[#e39148] text-white shadow-lg hover:shadow-xl focus:ring-[#f4a259] hover:scale-105 active:scale-95",
    ghost:
      "bg-transparent hover:bg-slate-700 text-white hover:text-[#8cb369] focus:ring-[#8cb369]",
    outline:
      "bg-transparent border-2 border-[#8cb369] text-[#8cb369] hover:bg-[#8cb369] hover:text-white focus:ring-[#8cb369] transition-colors",
  };

  const sizes = {
    sm: "px-3 py-2 text-sm gap-2",
    md: "px-4 py-2.5 text-sm gap-2",
    lg: "px-6 py-3 text-base gap-3",
    xl: "px-8 py-4 text-lg gap-3",
  };

  const widthClass = fullWidth ? "w-full" : "";

  const buttonClasses = `${baseClasses} ${variants[variant]} ${sizes[size]} ${widthClass} ${className}`;

  const renderIcon = () => {
    if (loading) {
      return <Loader2 className="animate-spin" />;
    }
    if (icon) {
      return icon;
    }
    return null;
  };

  const renderContent = () => {
    if (iconPosition === "right") {
      return (
        <>
          {children}
          {renderIcon()}
        </>
      );
    }
    return (
      <>
        {renderIcon()}
        {children}
      </>
    );
  };

  return (
    <button
      type={type}
      className={buttonClasses}
      disabled={disabled || loading}
      onClick={onClick}
      {...props}
    >
      {renderContent()}
    </button>
  );
};

export default Button;
