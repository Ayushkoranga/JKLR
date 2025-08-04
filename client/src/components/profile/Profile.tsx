import React, { useRef, useState } from 'react';
import ChangePasswordModal from './ChangePasswordModal';
import type { AuthType } from '../../context/AuthProvider';
import useAuth from '../../hooks/useAuth';
import DocumentTitle from '../DocumentTitle';
import { toast } from 'sonner';
import { d, e } from '../utils/crypto';
import { axiosPrivate } from '../../axios/axios';
import useLogout from '../../hooks/useLogout';
import { useNavigate } from 'react-router-dom';

const RoleMap = {
    "ROLE_ADMIN": "Admin",
    "ROLE_USER": "User",
     "ROLE_TEHSILDAR": "Tehsildar"
}

const UserProfile: React.FC = () => {
    const { auth, setAuth } = useAuth() as { auth: AuthType, setAuth: React.Dispatch<React.SetStateAction<AuthType | null>> };

    const fileInputRef = useRef<HTMLInputElement>(null);

    const [newProfileImageFile, setNewProfileImageFile] = useState<File | null>(null); // To store the selected file object
    const [isPasswordModalOpen, setIsPasswordModalOpen] = useState<boolean>(false);

    const logout = useLogout();
    const navigate = useNavigate();

    const signOut = async () => {
        // if used in more components, this should be in context
        // axios to /logout endpoint
        await logout();
        navigate("/login");
    };

    const handleChangePassword = async (currentPassword: string, newPassword: string, confirmPassword: string) => {
        try {
            const params = {
                username: auth?.user, currentPassword, newPassword, confirmPassword
            }
            const result = await axiosPrivate.post('/api/user/change-password', await e(JSON.stringify(params)));
            if (result.status === 200) {
                toast.success("Password changed successfully");
                // after 10 seconds logout the user
                setTimeout(() => {
                    signOut();
                }, 10000);
                // show a toast message for 10 seconds
                toast.info("You will be logged out in 10 seconds", {
                    duration: 10000,     // Show for 10 seconds
                    dismissible: false,  // Prevent manual dismissal (X button)
                });
            } else {
                toast.error("Error changing password");
            }
        } catch (error) {
            toast.error("Error changing password");
        }
        setIsPasswordModalOpen(false); // Close modal after submission
    };

    const handleEditProfilePictureClick = () => {
        fileInputRef.current?.click();
    };

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0]; // Get the first selected file
        if (file) {
            setNewProfileImageFile(file); // Store the file object

            // Create a URL for immediate preview
            const reader = new FileReader();
            reader.onloadend = () => {
                // check file size if it more than 1 mb throw error
                if (file.size > 1024 * 1024) {
                    toast.error("File size is too large. Please select a file smaller than 1MB.");
                    return;
                }
            };
            reader.readAsDataURL(file); // Read the file as a Data URL
        }
    };

    const handleSaveProfileImage = async () => {
        if (newProfileImageFile) {

            try {
                let fd = new FormData();
                fd.append("file", newProfileImageFile);

                const params = {
                    username: auth?.user,
                }

                fd.append("data", await e(JSON.stringify(params)));

                const result = await axiosPrivate.post("/api/user/upload-profile-image", fd, {
                    headers: {
                        'Content-Type': 'multipart/form-data',
                    },
                });
                const response = JSON.parse(await d(result.data))
                setAuth(prev => ({ ...prev, profileImage: response }));
                toast.success("Profile image updated successfully.");

            } catch (error) {
                toast.error("Error uploading profile image. Please try again.");
                return;
            }

            setNewProfileImageFile(null);
        }
    };

    const handleCancelImageEdit = () => {
        setNewProfileImageFile(null);
    };

    return (
        <>
            <DocumentTitle title='User Profile' />
            <div className='min-h-full flex flex-col'>
                <div className="bg-gray-100 min-h-[calc)100vh-4rem] flex items-center justify-center p-4">
                    <div className="bg-white shadow-lg rounded-lg p-8 w-full max-w-md">
                        <h2 className="text-3xl font-bold text-gray-800 mb-6 text-center">User Profile</h2>

                        <div className="flex flex-col items-center mb-6 relative">

                            <img
                                src={`${import.meta.env.VITE_APP_API_BASE_URL}/files/load-file-by-path?path=${encodeURIComponent(auth?.profileImage || "")}`}
                                alt="Profile"
                                className="w-32 h-32 rounded-full object-cover mb-4 border-4 border-blue-500 shadow-md"
                            />

                            <input
                                type="file"
                                accept="image/*" // Only accept image files
                                ref={fileInputRef}
                                onChange={handleFileChange}
                                className="hidden" // Hide the input visually
                            />

                            {!newProfileImageFile && <button
                                onClick={handleEditProfilePictureClick}
                                className="absolute bottom-6 right-1/2 translate-x-1/2 bg-blue-500 hover:bg-blue-600 text-white p-2 rounded-full shadow-md transition duration-300 ease-in-out"
                                title="Change Profile Picture"
                            >
                                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                                    <path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.38-2.827-2.828z" />
                                </svg>
                            </button>}

                            {newProfileImageFile && (
                                <div className="flex space-x-2 mt-1">
                                    <button
                                        onClick={handleSaveProfileImage}
                                        className="bg-green-500 hover:bg-green-600 text-white font-bold py-1 px-3 rounded-lg text-sm transition duration-300 ease-in-out"
                                    >
                                        Update Profile Image
                                    </button>
                                    <button
                                        onClick={handleCancelImageEdit}
                                        className="bg-red-500 hover:bg-red-600 text-white font-bold py-1 px-3 rounded-lg text-sm transition duration-300 ease-in-out"
                                    >
                                        Cancel
                                    </button>
                                </div>
                            )}

                            {auth?.name && (
                                <h3 className="text-2xl font-semibold text-gray-900">{auth?.name}</h3>
                            )}
                        </div>

                        <div className="space-y-4 mb-6">
                            {auth?.email && (
                                <div>
                                    <label className="block text-gray-700 text-sm font-bold mb-1">Email:</label>
                                    <p className="text-gray-800 bg-gray-50 p-2 rounded-md border border-gray-200">{auth?.email}</p>
                                </div>
                            )}

                            {auth?.mobile && (
                                <div>
                                    <label className="block text-gray-700 text-sm font-bold mb-1">Mobile:</label>
                                    <p className="text-gray-800 bg-gray-50 p-2 rounded-md border border-gray-200">{auth?.mobile}</p>
                                </div>
                            )}

                            {auth?.roles && auth?.roles.length > 0 && (
                                <div>
                                    <label className="block text-gray-700 text-sm font-bold mb-1">Roles:</label>
                                    <div className="flex flex-wrap gap-2">
                                        {auth?.roles.map((role, index) => (
                                            <span key={index} className="bg-blue-100 text-blue-800 text-xs font-medium px-2.5 py-0.5 rounded-full">
                                                {RoleMap[role as keyof typeof RoleMap]}
                                            </span>
                                        ))}
                                    </div>
                                </div>
                            )}
                        </div>

                        <div className="flex justify-center mt-6">
                            <button
                                onClick={() => setIsPasswordModalOpen(true)}
                                className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg focus:outline-none focus:shadow-outline transition duration-300 ease-in-out"
                            >
                                Change Password
                            </button>
                        </div>
                    </div>
                    {isPasswordModalOpen && (
                        <ChangePasswordModal
                            onClose={() => setIsPasswordModalOpen(false)}
                            onSubmit={handleChangePassword}
                        />
                    )}
                </div>
            </div>
        </>
    );
};

export default UserProfile;