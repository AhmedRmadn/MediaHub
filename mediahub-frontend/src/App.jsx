import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";
import {
  RouterProvider,
  createBrowserRouter,
  Navigate,
} from "react-router-dom";
import { Toaster } from "react-hot-toast";
import ErrorBoundary from "./components/ErrorBoundary";

import AppLayout from "./ui/AppLayout";
import Home from "./pages/Home";
import Login from "./pages/Login";
import VideoPlayer from "./pages/VideoPlayer";
import SignUp from "./pages/SignUp";
import Upload from "./pages/Upload";
import User from "./pages/User";
import videoLoader from "./loaders/videoLoader";
import profileLoader from "./loaders/profileLoader";
// React Query setup
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60 * 1000,
    },
  },
});

// Router setup
const router = createBrowserRouter([
  {
    element: <AppLayout />,
    children: [
      { index: true, element: <Navigate replace to="home" /> },
      { path: "home", element: <Home /> },
      {
        path: "video/:videoId",
        element: <VideoPlayer />,
        loader: videoLoader, // <-- loader runs before rendering
      },
      { path: "login", element: <Login /> },
      { path: "signup", element: <SignUp /> },
      { path: "upload", element: <Upload /> },
      { path: "user/:userName", element: <User />, loader: profileLoader },
    ],
  },
]);

function App() {
  return (
    <ErrorBoundary>
      <QueryClientProvider client={queryClient}>
        <ReactQueryDevtools initialIsOpen={false} />
        <RouterProvider router={router} />

        <Toaster
          position="top-center"
          gutter={12}
          containerStyle={{ margin: "8px" }}
          toastOptions={{
            success: {
              duration: 3000,
              style: {
                background: "linear-gradient(90deg, #3b82f6 0%, #8b5cf6 100%)",
                color: "white",
                fontWeight: "600",
                fontSize: "16px",
                maxWidth: "500px",
                padding: "16px 24px",
                boxShadow: "0 4px 15px rgba(59, 130, 246, 0.6)",
                borderRadius: "12px",
              },
            },
            error: {
              duration: 5000,
              style: {
                background: "linear-gradient(90deg, #ef4444 0%, #b91c1c 100%)",
                color: "white",
                fontWeight: "600",
                fontSize: "16px",
                maxWidth: "500px",
                padding: "16px 24px",
                boxShadow: "0 4px 15px rgba(239, 68, 68, 0.6)",
                borderRadius: "12px",
              },
            },
            style: {
              fontSize: "16px",
              maxWidth: "500px",
              padding: "16px 24px",
              backgroundColor: "rgba(15, 23, 42, 0.85)",
              color: "#bfdbfe",
              borderRadius: "12px",
              boxShadow: "0 4px 12px rgba(0,0,0,0.5)",
              fontWeight: "500",
              backdropFilter: "blur(8px)",
            },
          }}
        />
      </QueryClientProvider>
    </ErrorBoundary>
  );
}

export default App;
