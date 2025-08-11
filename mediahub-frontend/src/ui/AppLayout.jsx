import { Outlet } from "react-router-dom";
import Header from "./Header";
import ErrorBoundary from "../components/ErrorBoundary";

function AppLayout() {
  return (
    <div className="flex flex-col min-h-screen bg-slate-900 text-white">
      {/* Header */}
      <Header />

      {/* Main content */}
      <main className="flex-1 container mx-auto px-6 py-8">
        <ErrorBoundary>
          <Outlet />
        </ErrorBoundary>
      </main>

      {/* Footer */}
      <footer className="bg-white/5 backdrop-blur border-t border-white/10 py-6 text-center text-sm text-blue-200/70">
        © {new Date().getFullYear()} MediaHub. Crafted with passion.
      </footer>
    </div>
  );
}

export default AppLayout;
