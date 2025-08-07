// src/components/footer/OuterFooter.tsx
import { AnimatePresence, motion } from "framer-motion";
import { ArrowUp, Facebook, Twitter, Instagram, Linkedin } from "lucide-react";
import { useEffect, useState } from "react";
import { Separator } from "@/components/ui/separator";

export default function OuterFooter() {
    const [showScrollTop, setShowScrollTop] = useState(false);

    useEffect(() => {
        const onScroll = () => setShowScrollTop(window.scrollY > 200);
        window.addEventListener("scroll", onScroll);
        return () => window.removeEventListener("scroll", onScroll);
    }, []);

    const scrollToTop = () => {
        document.getElementById("hero")?.scrollIntoView({ behavior: "smooth" });
    };

    return (
        <footer
            id="footer"
            className="bg-gradient-to-b from-indigo-100 to-purple-100 dark:from-gray-800 dark:to-gray-900 text-foreground mt-auto relative"
        >
            <div className="max-w-7xl mx-auto py-6 px-6 grid md:grid-cols-4 gap-12">
                <div className="md:col-span-4 flex flex-col items-center text-center">
                    <h3 className="text-2xl font-bold bg-gradient-to-r from-indigo-500 to-purple-500 bg-clip-text text-transparent mb-4">
                        JK Land Records
                    </h3>
                    <p className="text-muted-foreground mb-4 max-w-md">
                        Ensuring secure, transparent land record digitization.
                    </p>
                    <div className="flex gap-4 justify-center">
                        <a href="#"><Facebook className="w-5 h-5 hover:text-indigo-500" /></a>
                        <a href="#"><Twitter className="w-5 h-5 hover:text-indigo-500" /></a>
                        <a href="#"><Instagram className="w-5 h-5 hover:text-indigo-500" /></a>
                        <a href="#"><Linkedin className="w-5 h-5 hover:text-indigo-500" /></a>
                    </div>
                </div>
            </div>

            <Separator className="my-6" />

            <div className="flex flex-col md:flex-row justify-between items-center px-4 text-center gap-2">
                <p className="text-muted-foreground text-sm">
                    © {new Date().getFullYear()}, Website Developed by BISAG-N.
                </p>
                <p className="text-muted-foreground text-sm">
                    © {new Date().getFullYear()} Content Owned by Government of J&K. All rights reserved.
                </p>
            </div>

            <AnimatePresence>
                {showScrollTop && (
                    <motion.button
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        onClick={scrollToTop}
                        className="fixed bottom-6 right-6 bg-indigo-500 text-white p-3 rounded-full shadow-lg hover:bg-indigo-600 transition"
                    >
                        <ArrowUp className="w-5 h-5" />
                    </motion.button>
                )}
            </AnimatePresence>
        </footer>
    );
}
