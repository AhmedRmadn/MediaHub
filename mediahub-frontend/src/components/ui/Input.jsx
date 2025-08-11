import React, { forwardRef } from "react";
import { Eye, EyeOff, AlertCircle, CheckCircle } from "lucide-react";

const Input = forwardRef(
  (
    {
      label,
      error,
      success,
      type = "text",
      placeholder,
      className = "",
      fullWidth = false,
      leftIcon,
      rightIcon,
      showPasswordToggle = false,
      ...props
    },
    ref
  ) => {
    const [showPassword, setShowPassword] = React.useState(false);
    const [isFocused, setIsFocused] = React.useState(false);

    const inputType =
      showPasswordToggle && type === "password"
        ? showPassword
          ? "text"
          : "password"
        : type;

    const baseClasses =
      "w-full px-4 py-3 bg-white/10 border rounded-lg text-white placeholder-slate-300/60 transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-slate-900";

    const stateClasses = {
      default: "border-white/20 focus:border-[#8cb369] focus:ring-[#8cb369]",
      error: "border-[#bc4b51]/50 focus:border-[#bc4b51] focus:ring-[#bc4b51]",
      success:
        "border-[#5b8e7d]/50 focus:border-[#5b8e7d] focus:ring-[#5b8e7d]",
    };

    const getStateClass = () => {
      if (error) return stateClasses.error;
      if (success) return stateClasses.success;
      return stateClasses.default;
    };

    const widthClass = fullWidth ? "w-full" : "";
    const inputClasses = `${baseClasses} ${getStateClass()} ${widthClass} ${className}`;

    const renderLeftIcon = () => {
      if (leftIcon) {
        return (
          <div className="absolute left-3 top-1/2 transform -translate-y-1/2 text-[#8cb369]">
            {leftIcon}
          </div>
        );
      }
      return null;
    };

    const renderRightIcon = () => {
      if (showPasswordToggle && type === "password") {
        return (
          <button
            type="button"
            onClick={() => setShowPassword(!showPassword)}
            className="absolute right-3 top-1/2 transform -translate-y-1/2 text-[#8cb369] hover:text-[#7aa058] transition-colors"
          >
            {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
          </button>
        );
      }

      if (rightIcon) {
        return (
          <div className="absolute right-3 top-1/2 transform -translate-y-1/2 text-[#8cb369]">
            {rightIcon}
          </div>
        );
      }

      if (error) {
        return (
          <div className="absolute right-3 top-1/2 transform -translate-y-1/2 text-[#bc4b51]">
            <AlertCircle size={20} />
          </div>
        );
      }

      if (success) {
        return (
          <div className="absolute right-3 top-1/2 transform -translate-y-1/2 text-[#5b8e7d]">
            <CheckCircle size={20} />
          </div>
        );
      }

      return null;
    };

    const renderLabel = () => {
      if (!label) return null;

      return (
        <label className="block text-sm font-medium text-slate-200 mb-2">
          {label}
        </label>
      );
    };

    const renderError = () => {
      if (!error) return null;

      return (
        <p className="mt-2 text-sm text-[#bc4b51] flex items-center gap-1">
          <AlertCircle size={16} />
          {error}
        </p>
      );
    };

    const renderSuccess = () => {
      if (!success) return null;

      return (
        <p className="mt-2 text-sm text-[#5b8e7d] flex items-center gap-1">
          <CheckCircle size={16} />
          {success}
        </p>
      );
    };

    const hasLeftIcon = leftIcon;
    const hasRightIcon = rightIcon || showPasswordToggle || error || success;

    return (
      <div className={`${fullWidth ? "w-full" : ""} ${className}`}>
        {renderLabel()}

        <div className="relative">
          {renderLeftIcon()}

          <input
            ref={ref}
            type={inputType}
            placeholder={placeholder}
            className={`${inputClasses} ${hasLeftIcon ? "pl-12" : ""} ${
              hasRightIcon ? "pr-12" : ""
            }`}
            onFocus={() => setIsFocused(true)}
            onBlur={() => setIsFocused(false)}
            {...props}
          />

          {renderRightIcon()}
        </div>

        {renderError()}
        {renderSuccess()}
      </div>
    );
  }
);

Input.displayName = "Input";

export default Input;
