// src/components/header/OuterHeader.tsx
import { motion, AnimatePresence } from "framer-motion";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import {
    Menu,
    X,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { ThemeSwitch } from "../theme-switch";

export default function OuterHeader() {
    const [menuOpen, setMenuOpen] = useState(false);
    const navigate = useNavigate();

    const scrollTo = (id: string) => {
        const section = document.getElementById(id);
        if (section) section.scrollIntoView({ behavior: "smooth" });
        setMenuOpen(false);
    };

    return (
        <header className="sticky top-0 z-50 bg-gradient-to-b from-indigo-100 to-purple-100 dark:from-gray-800 dark:to-gray-900 backdrop-blur-md border-b border-muted-foreground/20">
            <div className="max-w-7xl mx-auto flex justify-between items-center py-4 px-6">
                <div
                    onClick={() => navigate("/")}
                    className="cursor-pointer font-extrabold text-2xl bg-gradient-to-r from-indigo-500 to-purple-500 bg-clip-text text-transparent"
                >
                    JK Land Records
                </div>

                {/* <nav className="hidden md:flex gap-6 items-center">
                    <button onClick={() => scrollTo("features")} className="hover:text-indigo-500 transition-colors">Features</button>
                    <button onClick={() => scrollTo("steps")} className="hover:text-indigo-500 transition-colors">How It Works</button>
                    <button onClick={() => scrollTo("pricing")} className="hover:text-indigo-500 transition-colors">Pricing</button>
                    <button onClick={() => scrollTo("footer")} className="hover:text-indigo-500 transition-colors">Contact</button>
                </nav> */}

                <div className="flex items-center gap-3">
                    <ThemeSwitch />
                    <div className="hidden md:flex gap-3">
                        <Button variant="outline" onClick={() => navigate("/login")}>Login</Button>
                        {/* <Button onClick={() => navigate("/register")}>Register</Button> */}
                    </div>
                    <button className="md:hidden" onClick={() => setMenuOpen(!menuOpen)} aria-label="Toggle menu">
                        {menuOpen ? <X className="w-6 h-6 text-navy4" /> : <Menu className="w-6 h-6 text-navy4" />}
                    </button>
                </div>
            </div>

            <AnimatePresence>
                {menuOpen && (
                    <motion.div
                        initial={{ opacity: 0, y: -20 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0, y: -20 }}
                        transition={{ duration: 0.3 }}
                        className="md:hidden bg-white dark:bg-gray-950 border-t border-muted-foreground/20 px-6 py-4 space-y-4"
                    >
                        {/* <div className="flex flex-col gap-3 text-lg">
                            <button onClick={() => scrollTo("features")}>Features</button>
                            <button onClick={() => scrollTo("steps")}>How It Works</button>
                            <button onClick={() => scrollTo("pricing")}>Pricing</button>
                            <button onClick={() => scrollTo("footer")}>Contact</button>
                        </div> */}
                        <div className="flex flex-col gap-3 pt-4 border-t border-muted-foreground/20">
                            <Button variant="outline" className="w-full" onClick={() => navigate("/login")}>Login</Button>
                            {/* <Button className="w-full" onClick={() => navigate("/register")}>Register</Button> */}
                        </div>
                    </motion.div>
                )}
            </AnimatePresence>
        </header>
    );
}
