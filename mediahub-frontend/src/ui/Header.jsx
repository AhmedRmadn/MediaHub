import { Link } from "react-router-dom";
import {
  Menu,
  X,
  Home,
  LogIn,
  LogOut,
  Upload,
  Sparkles,
  User,
  SquarePlay,
  Settings,
} from "lucide-react";
import { useState, useEffect } from "react";
import { useUserProfile } from "../hooks/useUserProfile";
import { useSignOut } from "../hooks/useSignOut";
import { useQueryClient } from "@tanstack/react-query";

function Header() {
  const [mobileOpen, setMobileOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);
  const { profileLoading, isError, user } = useUserProfile();
  const { isSigningOut, signOut } = useSignOut();
  const queryClient = useQueryClient();

  // Handle scroll effect
  useEffect(() => {
    const handleScroll = () => {
      setScrolled(window.scrollY > 20);
    };

    window.addEventListener("scroll", handleScroll);
    return () => window.removeEventListener("scroll", handleScroll);
  }, []);

  function logout() {
    signOut();
  }

  return (
    <header
      className={`sticky top-0 z-50 transition-all duration-300 ${
        scrolled
          ? "bg-white/10 backdrop-blur-lg border-b border-white/20 shadow-lg"
          : "bg-white/5 backdrop-blur border-b border-white/10"
      }`}
    >
      <div className="container mx-auto flex items-center justify-between px-6 py-4">
        {/* Logo */}
        <Link
          to="/"
          className="flex items-center gap-3 font-bold text-xl group hover:scale-105 transition-transform duration-200"
        >
          <div className="w-8 h-8 bg-[#8cb369] rounded-lg flex items-center justify-center group-hover:rotate-12 transition-transform duration-300">
            <SquarePlay size={20} className="text-white" />
          </div>
          <span className="text-[#8cb369]">MediaHub</span>
        </Link>

        {/* Desktop nav */}
        <nav className="hidden md:flex items-center gap-6">
          {!user || isError ? (
            <Link
              to="/login"
              className="flex items-center gap-2 px-6 py-2.5 rounded-lg bg-[#8cb369]/20 hover:bg-[#8cb369]/30 border border-white/20 hover:border-white/30 transition-all duration-200 hover:scale-105 active:scale-95 shadow-lg hover:shadow-xl"
            >
              <LogIn size={16} />
              <span className="font-medium">Sign In</span>
            </Link>
          ) : (
            <div className="flex items-center gap-6 text-white">
              <Link
                to={`/user/${user.userName}`}
                className="flex items-center gap-3 px-4 py-2 rounded-lg hover:bg-white/10 transition-all duration-200 group"
                title="Go to your profile"
              >
                <div className="relative">
                  <img
                    src={user.avatarUrl || "/no_profile.png"}
                    alt={`${user.firstName} ${user.lastName}`}
                    className="w-10 h-10 rounded-full object-cover border-2 border-white/20 group-hover:border-[#8cb369] transition-colors duration-200"
                    onError={(e) => {
                      e.target.src = "/no_profile.png";
                    }}
                  />
                  <div className="absolute -bottom-1 -right-1 w-4 h-4 bg-[#5b8e7d] rounded-full border-2 border-white"></div>
                </div>
                <div className="text-left">
                  <span className="block font-medium group-hover:text-[#8cb369] transition-colors duration-200">
                    {user.firstName} {user.lastName}
                  </span>
                  <span className="block text-xs text-[#8cb369]/60">
                    @{user.userName}
                  </span>
                </div>
              </Link>

              <Link
                to="/upload"
                className="p-3 rounded-lg bg-[#8cb369]/20 hover:bg-[#8cb369]/30 border border-white/20 hover:border-white/30 transition-all duration-200 hover:scale-105 active:scale-95"
                title="Upload Video"
              >
                <Upload size={20} />
              </Link>

              <button
                onClick={logout}
                className="p-3 rounded-lg hover:bg-[#bc4b51]/20 hover:border-[#bc4b51]/30 border border-white/20 transition-all duration-200 hover:scale-105 active:scale-95"
                title="Logout"
              >
                <LogOut size={20} />
              </button>
            </div>
          )}
        </nav>

        {/* Mobile toggle */}
        <button
          onClick={() => setMobileOpen(!mobileOpen)}
          className="md:hidden p-2 rounded-lg bg-white/10 hover:bg-white/20"
        >
          {mobileOpen ? <X size={20} /> : <Menu size={20} />}
        </button>
      </div>

      {/* Mobile menu */}
      {mobileOpen && (
        <nav className="md:hidden bg-white/5 backdrop-blur border-t border-white/10">
          {!user || isError ? (
            <Link
              to="/login"
              onClick={() => setMobileOpen(false)}
              className="flex items-center gap-2 px-6 py-3 hover:bg-white/10"
            >
              <LogIn size={16} />
              Login
            </Link>
          ) : (
            <>
              <Link
                to={`/user/${user.userName}`}
                onClick={() => setMobileOpen(false)}
                className="flex items-center gap-2 px-6 py-3 border-b border-white/20 hover:underline"
                title="Go to your profile"
              >
                <img
                  src={user.avatarUrl || "/no_profile.png"}
                  alt={`${user.firstName} ${user.lastName}`}
                  className="w-8 h-8 rounded-full object-cover border border-white/20"
                />
                <span>
                  {user.firstName} {user.lastName}
                </span>
              </Link>
              <Link
                to="/upload"
                onClick={() => setMobileOpen(false)}
                className="flex items-center gap-2 px-6 py-3 hover:bg-white/10"
              >
                <Upload size={16} />
                Upload
              </Link>
              <button
                onClick={() => {
                  logout();
                  setMobileOpen(false);
                }}
                className="flex items-center gap-2 px-6 py-3 w-full hover:bg-white/10 text-red-400 bg-transparent border-none cursor-pointer"
              >
                <LogOut size={16} />
                Logout
              </button>
            </>
          )}
        </nav>
      )}
    </header>
  );
}

export default Header;
