import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "react-hot-toast";
import { signout } from "../services/AuthService";
import { useNavigate } from "react-router-dom";

export function useSignOut() {
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { mutate: signOut, isLoading: isSigningOut } = useMutation({
    mutationFn: signout,
    onSuccess: () => {
      toast.success("Successfully logged out");
      queryClient.invalidateQueries(["userProfile"]);
      queryClient.clear(); // clear all cached queries on logout
      navigate("/");
    },
    onError: (err) => {
      toast.error(err?.message || "Logout failed");
    },
  });

  return { isSigningOut, signOut };
}
