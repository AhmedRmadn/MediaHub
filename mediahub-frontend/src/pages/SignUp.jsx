import { useForm } from "react-hook-form";
import { Link } from "react-router-dom";
import { useSignUp } from "../hooks/useSignUp";
import Button from "../components/ui/Button";
import Input from "../components/ui/Input";
import {
  UserPlus,
  Mail,
  Lock,
  IdCard,
  Hash,
  Sparkles,
  SquarePlay,
} from "lucide-react";

function SignUp() {
  const { isSigningUp, signUp } = useSignUp();
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm();

  const onSubmit = async (data) => {
    signUp(data);
  };

  const isLoading = isSubmitting || isSigningUp;

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-900 p-4">
      <div className="w-full max-w-md">
        {/* Logo and Title */}
        <div className="text-center mb-8">
          <div className="w-20 h-20 mx-auto mb-6 bg-[#8cb369] rounded-full flex items-center justify-center shadow-2xl">
            <SquarePlay className="w-10 h-10 text-white" />
          </div>
          <h1 className="text-3xl font-bold text-white mb-2">
            Create your account
          </h1>
          <p className="text-slate-200">
            Join MediaHub and start sharing your content
          </p>
        </div>

        {/* Sign Up Form */}
        <div className="bg-slate-800 border border-slate-600 rounded-2xl p-8 shadow-2xl">
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <Input
                label="First Name"
                placeholder="John"
                leftIcon={<IdCard size={20} />}
                error={errors.firstName?.message}
                fullWidth
                disabled={isLoading}
                {...register("firstName", {
                  required: "First name is required",
                })}
              />
              <Input
                label="Last Name"
                placeholder="Doe"
                leftIcon={<IdCard size={20} />}
                error={errors.lastName?.message}
                fullWidth
                disabled={isLoading}
                {...register("lastName", { required: "Last name is required" })}
              />
            </div>

            <Input
              label="Email Address"
              type="email"
              placeholder="you@example.com"
              leftIcon={<Mail size={20} />}
              error={errors.email?.message}
              fullWidth
              disabled={isLoading}
              {...register("email", {
                required: "Email is required",
                pattern: {
                  value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                  message: "Enter a valid email",
                },
              })}
            />

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <Input
                label="Password"
                type="password"
                placeholder="••••••••"
                leftIcon={<Lock size={20} />}
                showPasswordToggle
                error={errors.password?.message}
                fullWidth
                disabled={isLoading}
                {...register("password", {
                  required: "Password is required",
                  minLength: {
                    value: 6,
                    message: "Password must be at least 6 characters",
                  },
                })}
              />
              <Input
                label="Age"
                type="number"
                placeholder="18"
                error={errors.age?.message}
                fullWidth
                min={1}
                disabled={isLoading}
                {...register("age", {
                  required: "Age is required",
                  valueAsNumber: true,
                  min: { value: 1, message: "Age must be at least 1" },
                })}
              />
            </div>

            <Button
              type="submit"
              variant="primary"
              size="lg"
              fullWidth
              loading={isLoading}
              icon={<UserPlus size={20} />}
              className="mt-2"
            >
              {isLoading ? "Creating account..." : "Create Account"}
            </Button>
          </form>

          {/* Divider */}
          <div className="relative my-8">
            <div className="absolute inset-0 flex items-center">
              <div className="w-full border-t border-white/20"></div>
            </div>
            <div className="relative flex justify-center text-sm">
              <span className="px-2 bg-slate-800 text-[#8cb369]">
                Already have an account?
              </span>
            </div>
          </div>

          <div className="text-center">
            <Link
              to="/login"
              className="inline-flex items-center gap-2 text-[#8cb369] hover:text-[#7aa058] font-medium transition-colors duration-200 hover:scale-105"
            >
              Sign in
              <span className="text-lg">→</span>
            </Link>
          </div>
        </div>

        <p className="text-center text-sm text-slate-400 mt-8">
          By creating an account, you agree to our Terms of Service and Privacy
          Policy
        </p>
      </div>
    </div>
  );
}

export default SignUp;
