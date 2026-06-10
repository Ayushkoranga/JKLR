export interface User {
  name: string;
  email: string;
  bio: string;
  profilePicture: string;
}

export interface ChangePasswordModalProps {
  onClose: () => void;
  onSubmit: (currentPassword: string, newPassword: string, confirmPassword: string) => void;
}