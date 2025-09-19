import React, { useState, useEffect } from "react";
import { motion } from "framer-motion";
import { Button } from "@/components/ui/button";
import { useNavigate } from "react-router-dom";
import { useRoleRedirect } from "@/hooks/useRoleRedirect";

const HeroCarousel = () => {
  const [loginOpen, setLoginOpen] = useState(false);
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [isLoaded, setIsLoaded] = useState(false);

  useRoleRedirect();
  const navigate = useNavigate();

  useEffect(() => {
    setIsLoaded(true);
  }, []);

  // Toggle dark mode
  const toggleDarkMode = () => {
    setIsDarkMode(!isDarkMode);
  };

  return (
    <div
      className={`relative w-full h-[60vh] md:h-[80vh] overflow-hidden ${isDarkMode ? "dark" : ""
        }`}
    >
      {/* Background Video */}
      <video
        autoPlay
        loop
        muted
        playsInline
        className="absolute inset-0 w-full h-full object-cover"
      >
        <source src={import.meta.env.VITE_BASE.replace(/\/$/, '') + `/234706_small.mp4`} type="video/mp4" />
        Your browser does not support the video tag.
      </video>

      {/* Gradient overlay */}
      <div className="absolute inset-0 bg-gradient-to-b via-black/20 to-black/50 dark:from-black/70 dark:via-black/40 dark:to-black/80 pointer-events-none z-10"></div>

      {/* Overlay Content */}
      <div className="absolute inset-0 flex flex-col justify-between z-20 text-white dark:text-gray-100">
        {/* Header with Login and Dark Mode Toggle */}
        <div className="flex justify-between items-center p-4 md:p-6">
          {/* Placeholder for Dark Mode Toggle / Login */}
          <div className="relative inline-block text-left">
            {loginOpen && (
              <div className="absolute right-0 mt-2 w-48 bg-white dark:bg-gray-800 shadow-lg rounded-md overflow-hidden z-50">
                <ul className="text-gray-700 dark:text-gray-200 text-sm">
                  <li className="px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-700 cursor-pointer">
                    Citizen Login
                  </li>
                  <li className="px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-700 cursor-pointer border-t border-gray-200 dark:border-gray-600">
                    Administrative Login
                  </li>
                </ul>
              </div>
            )}
          </div>
        </div>

        {/* Center content */}
        <div className="relative z-10 max-w-3xl mx-auto flex flex-col items-center justify-center gap-3 sm:gap-4 md:gap-6">
          <motion.h1
            initial={{ opacity: 0, y: 30 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.8 }}
            className="text-4xl md:text-6xl font-bold   text-gray-200 drop-shadow-[2px_2px_6px_rgba(0,0,0,0.8)]"
          >
            <div><span className="text-white">JK Govt</span>{" "}
            <span className="text-emerald-400">Land Records</span>{" "}</div>
            <div className="ml-8"><span className="text-amber-400 ">Digitization</span> <span>System</span></div>
          </motion.h1>

          <motion.p
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.8, delay: 0.2 }}
            className="text-sm sm:text-base md:text-lg lg:text-xl text-gray-200 ml-5"
          >
            Secure, transparent land records system for Jammu & Kashmir Government.
          </motion.p>

          <div className="flex flex-col sm:flex-row gap-3 sm:gap-4 justify-center">
            <Button
              size="lg"
              className="px-6 sm:px-8 py-4 sm:py-6 text-base sm:text-lg font-semibold bg-emerald-600 hover:bg-emerald-700 text-white cursor-pointer shadow-lg shadow-emerald-500/30"
              onClick={() => navigate("/login")}
            >
              Get Started
            </Button>
          </div>
        </div>


        {/* Bottom - Empty space */}
        <div className="pb-6 md:pb-12"></div>
      </div>
    </div>
  );
};

export default HeroCarousel;
