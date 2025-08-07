import React, { useState, useEffect } from "react";
import { motion, AnimatePresence } from "framer-motion";
import { Button } from "@/components/ui/button";
import { Separator } from "@/components/ui/separator";
import {
  Menu,
  X,
  ArrowUp,
  Facebook,
  Twitter,
  Instagram,
  Linkedin,
} from "lucide-react";
import { useNavigate } from "react-router-dom";
import { ThemeSwitch } from "./theme-switch";

const features = [
  {
    title: "Query Records",
    items: ["Search by Plot No", "View Owner Details", "Download Documents"],
  },
  {
    title: "Update Records",
    items: ["Edit Ownership", "Upload Documents", "Verify Updates"],
  },
  {
    title: "Reports & Analytics",
    items: ["Generate Reports", "Statistical Insights", "Export Data"],
  },
];

export default function LandingPage() {
  const [menuOpen, setMenuOpen] = useState(false);
  const [showScrollTop, setShowScrollTop] = useState(false);

  useEffect(() => {
    const onScroll = () => setShowScrollTop(window.scrollY > 200);
    window.addEventListener("scroll", onScroll);
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  const scrollTo = (id: string) => {
    const section = document.getElementById(id);
    if (section) section.scrollIntoView({ behavior: "smooth" });
    setMenuOpen(false);
  };

  const navigate = useNavigate();

  return (
    <div className="min-h-screen flex flex-col bg-gradient-to-b from-indigo-50 via-white to-purple-50 dark:from-gray-900 dark:via-gray-950 dark:to-black text-foreground">
      {/* NAVBAR */}
      <header className="sticky top-0 z-50 bg-white/80 dark:bg-gray-950/70 backdrop-blur-md border-b border-muted-foreground/20">
        <div className="max-w-7xl mx-auto flex justify-between items-center py-4 px-6">
          {/* Logo */}
          <div
            onClick={() => scrollTo("hero")}
            className="cursor-pointer font-extrabold text-2xl bg-gradient-to-r from-indigo-500 to-purple-500 bg-clip-text text-transparent"
          >
            JK Land Records
          </div>

          {/* Desktop Nav */}
          <nav className="hidden md:flex gap-6 items-center">
            <button
              onClick={() => scrollTo("features")}
              className="hover:text-indigo-500 transition-colors"
            >
              Features
            </button>
            <button
              onClick={() => scrollTo("steps")}
              className="hover:text-indigo-500 transition-colors"
            >
              How It Works
            </button>
            <button
              onClick={() => scrollTo("pricing")}
              className="hover:text-indigo-500 transition-colors"
            >
              Pricing
            </button>
            <button
              onClick={() => scrollTo("footer")}
              className="hover:text-indigo-500 transition-colors"
            >
              Contact
            </button>
          </nav>

          {/* Auth & Theme Switch */}
          <div className="flex items-center gap-3">
            <ThemeSwitch />
            <div className="hidden md:flex gap-3">
              <Button variant="outline" onClick={() => navigate("/login")}>Login</Button>
              <Button onClick={() => navigate("/register")}>Register</Button>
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
              <div className="flex flex-col gap-3 text-lg">
                <button onClick={() => scrollTo("features")}>Features</button>
                <button onClick={() => scrollTo("steps")}>How It Works</button>
                <button onClick={() => scrollTo("pricing")}>Pricing</button>
                <button onClick={() => scrollTo("footer")}>Contact</button>
              </div>
              <div className="flex flex-col gap-3 pt-4 border-t border-muted-foreground/20">
                <Button
                  variant="outline"
                  className="w-full"
                  onClick={() => navigate("/login")}
                >
                  Login
                </Button>
                <Button
                  className="w-full"
                  onClick={() => navigate("/register")}
                >
                  Register
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </header>

      {/* HERO */}
      <section
        id="hero"
        className="flex flex-col items-center justify-center text-center max-w-3xl mx-auto px-6 py-20 md:py-28"
      >
        <motion.h1
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8 }}
          className="text-4xl md:text-6xl font-bold leading-tight mb-6"
        >
          JK Govt <span className="text-indigo-500">Land Records</span> {" "}
          <span className="text-purple-500">Digitization</span> System
        </motion.h1>
        <motion.p
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8, delay: 0.2 }}
          className="text-lg md:text-xl text-muted-foreground mb-8"
        >
          Secure, transparent land records system for Jammu & Kashmir Government.
        </motion.p>
        <div className="flex flex-col sm:flex-row gap-4 justify-center">
          <Button size="lg" className="px-8 py-6 text-lg" onClick={() => navigate("/login")}>
            Get Started
          </Button>
        </div>
      </section>

      {/* FEATURES */}
      <section
        id="features"
        className="py-20 px-6 md:px-12 bg-gradient-to-b from-indigo-100 to-purple-100 dark:from-gray-800 dark:to-gray-900 w-full"
      >
        <h2 className="text-3xl md:text-4xl font-bold text-center mb-12">
          Core Features
        </h2>
        <div className="grid md:grid-cols-3 gap-8 max-w-6xl mx-auto">

          {features.map((f, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 30 }}
              whileInView={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: i * 0.2 }}
              viewport={{ once: true }}
              className="p-8 rounded-2xl bg-card shadow-lg hover:shadow-xl transition border border-muted-foreground/10"
            >
              <h3 className="text-xl font-semibold mb-3">
                {f.title}
              </h3>
              <ul className="list-disc list-inside space-y-1">
                {f.items.map((it) => (
                  <li key={it}>{it}</li>
                ))}
              </ul>
            </motion.div>
          ))}

        </div>
      </section>

      {/* FOOTER */}
      <footer
        id="footer"
        className="bg-gradient-to-b from-white to-indigo-50 dark:from-gray-950 dark:to-gray-900 text-foreground mt-auto relative"
      >
        <div className="max-w-7xl mx-auto py-6 px-6 grid md:grid-cols-4 gap-12">
          {/* Centered Branding Section */}
          <div className="md:col-span-4 flex flex-col items-center text-center">
            <h3 className="text-2xl font-bold bg-gradient-to-r from-indigo-500 to-purple-500 bg-clip-text text-transparent mb-4">
              JK Land Records
            </h3>
            <p className="text-muted-foreground mb-4 max-w-md">
              Ensuring secure, transparent land record digitization.
            </p>
            <div className="flex gap-4 justify-center">
              <a href="#">
                <Facebook className="w-5 h-5 hover:text-indigo-500" />
              </a>
              <a href="#">
                <Twitter className="w-5 h-5 hover:text-indigo-500" />
              </a>
              <a href="#">
                <Instagram className="w-5 h-5 hover:text-indigo-500" />
              </a>
              <a href="#">
                <Linkedin className="w-5 h-5 hover:text-indigo-500" />
              </a>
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


        {/* Back-to-top button */}
        <AnimatePresence>
          {showScrollTop && (
            <motion.button
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => scrollTo("hero")}
              className="fixed bottom-6 right-6 bg-indigo-500 text-white p-3 rounded-full shadow-lg hover:bg-indigo-600 transition"
            >
              <ArrowUp className="w-5 h-5" />
            </motion.button>
          )}
        </AnimatePresence>
      </footer>
    </div>
  );
}
