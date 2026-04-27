// src/components/footer/OuterFooter.tsx
import { AnimatePresence, motion } from "framer-motion";
import { ArrowUp, Clock3, Code2, Users } from "lucide-react";
import { useEffect, useState } from "react";

export default function OuterFooter() {
  const [showScrollTop, setShowScrollTop] = useState(false);
  const [visitorCount, setVisitorCount] = useState(0);

  useEffect(() => {
    const onScroll = () => setShowScrollTop(window.scrollY > 200);
    window.addEventListener("scroll", onScroll);
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  // ✅ Corrected scroll to top
  const scrollToTop = () => {
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  // Simulate visitor count (frontend only)
  useEffect(() => {
    const storedCount = localStorage.getItem("visitorCount");
    const count = storedCount ? parseInt(storedCount, 10) + 1 : 1;
    localStorage.setItem("visitorCount", count.toString());
    setVisitorCount(count);
  }, []);

  const formattedDate = new Intl.DateTimeFormat("en-US", {
    month: "long",
    day: "numeric",
    year: "numeric",
  }).format(new Date());

  const lastUpdated = "April 25th, 2026";
  const buildVersion = "1.2.8 R";

  return (
    <footer
      id="footer"
      className="relative bg-[#101828]
                 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 text-foreground mt-auto overflow-hidden"
    >
      {/* CONTENT WRAPPER */}
      <div className="relative z-10">
        {/* MAIN FOOTER CONTENT */}
        <div className="max-w-7xl mx-auto py-6 px-6 grid md:grid-cols-4 gap-12">
          <div className="md:col-span-4 flex flex-col items-center text-center">
            <h3 className="text-2xl font-bold text-white mb-4">
              JK Land Records
            </h3>
            <p className="text-muted-foreground mb-4 max-w-md text-white">
              Ensuring secure, transparent land record digitization.
            </p>
          </div>
        </div>

        {/* MODERN SYSTEM INFO BOX */}
        <AnimatePresence>
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.4, ease: "easeOut" }}
            className="max-w-4xl mx-auto mb-16 px-6"
          >
            <div
              className="backdrop-blur-md bg-white/10  
                            rounded-xl shadow-md p-6 grid grid-cols-1 sm:grid-cols-3 gap-6 text-center"
            >
              <div>
                <Clock3 className="mx-auto mb-1 text-indigo-500" size={20} />
                <p className="text-sm text-white">Last Updated</p>
                <p className="text-base font-medium text-white">
                  {lastUpdated}
                </p>
              </div>
              <div>
                <Code2 className="mx-auto mb-1 text-indigo-500" size={20} />
                <p className="text-sm text-white">Build Version</p>
                <p className="text-base font-medium text-white">
                  {buildVersion}
                </p>
              </div>
              <div>
                <Users className="mx-auto mb-1 text-indigo-500" size={20} />
                <p className="text-sm text-white">Visitors</p>
                <p className="text-base font-medium text-white">
                  {visitorCount.toLocaleString()}
                </p>
              </div>
            </div>
          </motion.div>
        </AnimatePresence>

        {/* COPYRIGHT */}
        <div className="flex flex-col md:flex-row justify-between items-center px-4 text-center gap-2 text-white ">
          <p className="text-muted-foreground text-sm text-white">
            © {new Date().getFullYear()}, Website Developed by BISAG-N.
          </p>
          <p className="text-muted-foreground text-sm text-white">
            © {new Date().getFullYear()} Content Owned by Government of J&K. All
            rights reserved.
          </p>
        </div>

        {/* SCROLL TO TOP BUTTON */}
        <AnimatePresence>
          {showScrollTop && (
            <motion.button
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={scrollToTop}
              className="fixed bottom-6 right-6 bg-[#e5ab57] text-white p-3 rounded-full shadow-lg hover:bg-[#9e6b22] transition cursor-pointer"
            >
              <ArrowUp className="w-5 h-5" />
            </motion.button>
          )}
        </AnimatePresence>
      </div>
    </footer>
  );
}
