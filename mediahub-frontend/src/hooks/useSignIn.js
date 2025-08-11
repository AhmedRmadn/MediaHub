import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "react-hot-toast";
import { login } from "../services/AuthService";
import { useNavigate } from "react-router-dom";

export function useSignIn() {
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { mutate: signIn, isPending: isSigning } = useMutation({
    mutationFn: login,
    onSuccess: () => {
      queryClient.invalidateQueries(["userProfile"]);
      toast.success("successful login");
      navigate("/");
    },
    onError: (err) => toast.error(err.message),
  });

  return { isSigning, signIn };
}
