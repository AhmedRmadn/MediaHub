import { toast } from "react-hot-toast";
import { updateUserProfile } from "../services/ProfileService";
import { useMutation } from "@tanstack/react-query";

export function useUpdateProfileImage() {
  const {
    mutate: updateProfileImage,
    isPending: updatingProfile,
    error: errorProfile,
  } = useMutation({
    mutationFn: updateUserProfile,
    onSuccess: () => {
      toast.success("✅ Avatar updated successfully!");
    },
    onError: (err) => toast.error(err.message),
  });

  return { updateProfileImage, updatingProfile, errorProfile };
}
