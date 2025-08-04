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
    title: "Lightning Fast",
    desc: "Sub-second load times and smooth interactions on all devices.",
  },
  {
    title: "Global Reach",
    desc: "Optimized CDN ensures top performance worldwide.",
  },
  {
    title: "Premium UI/UX",
    desc: "Eye-catching animations and modern design principles.",
  },
];

const steps = [
  {
    title: "Sign Up",
    desc: "Create an account in seconds with our streamlined signup process.",
  },
  {
    title: "Customize",
    desc: "Easily configure your dashboard and features to your needs.",
  },
  {
    title: "Launch",
    desc: "Go live instantly with your project, fully optimized and secure.",
  },
];

const stats = [
  { value: "50K+", label: "Active Users" },
  { value: "99.9%", label: "Uptime" },
  { value: "120+", label: "Countries Served" },
];

const testimonials = [
  {
    name: "Sarah Johnson",
    role: "Product Manager",
    quote:
      "This product transformed our workflow. The speed and ease are unmatched!",
  },
  {
    name: "Michael Chen",
    role: "Startup Founder",
    quote: "The UI/UX is top-notch. Our customers love it!",
  },
  {
    name: "Alicia Gomez",
    role: "Designer",
    quote:
      "Beautiful animations and responsiveness across devices. Highly recommend!",
  },
];

const pricingPlans = [
  {
    tier: "Starter",
    price: "$0",
    features: ["1 Project", "Community Support", "Basic Analytics"],
  },
  {
    tier: "Pro",
    price: "$29/mo",
    features: ["Unlimited Projects", "Priority Support", "Advanced Analytics"],
  },
  {
    tier: "Enterprise",
    price: "Custom",
    features: ["All Pro Features", "Dedicated Support", "Custom Integrations"],
  },
];

const footerLinks = [
  { title: "Company", links: ["About", "Careers", "Blog", "Press"] },
  {
    title: "Product",
    links: ["Features", "Pricing", "Integrations", "Updates"],
  },
  { title: "Support", links: ["Help Center", "Contact", "Status", "FAQ"] },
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
            SaaSBrand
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

          {/* Desktop Auth */}
          <div className="hidden md:flex gap-3">
            <ThemeSwitch />
            <Button variant="outline" onClick={() => navigate("/login")}>
              Login
            </Button>
            <Button onClick={() => navigate("/register")}>Register</Button>
          </div>

          {/* Mobile Menu */}
          <button
            className="md:hidden"
            onClick={() => setMenuOpen(!menuOpen)}
            aria-label="Toggle menu"
          >
            {menuOpen ? (
              <X className="w-6 h-6" />
            ) : (
              <Menu className="w-6 h-6" />
            )}
          </button>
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
          Build <span className="text-indigo-500">Modern</span> &{" "}
          <span className="text-purple-500">Beautiful</span> SaaS Websites
        </motion.h1>
        <motion.p
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8, delay: 0.2 }}
          className="text-lg md:text-xl text-muted-foreground mb-8"
        >
          Fully responsive, premium animations, and seamless dark/light mode out
          of the box.
        </motion.p>
        <div className="flex flex-col sm:flex-row gap-4 justify-center">
          <Button size="lg" className="px-8 py-6 text-lg">
            Get Started
          </Button>
          <Button size="lg" variant="outline" className="px-8 py-6 text-lg">
            Learn More
          </Button>
        </div>
      </section>

      {/* FEATURES */}
      <section
        id="features"
        className="py-20 px-6 md:px-12 bg-gradient-to-b from-indigo-100 to-purple-100 dark:from-gray-800 dark:to-gray-900 w-full"
      >
        <h2 className="text-3xl md:text-4xl font-bold text-center mb-12">
          Why Choose Us?
        </h2>
        <div className="grid md:grid-cols-3 gap-8 max-w-6xl mx-auto">
          {features.map((feature, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 40 }}
              whileInView={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: i * 0.2 }}
              viewport={{ once: true }}
              className="p-8 rounded-2xl bg-card shadow-lg hover:shadow-xl transition border border-muted-foreground/10"
            >
              <h3 className="text-xl font-semibold mb-3">{feature.title}</h3>
              <p className="text-muted-foreground">{feature.desc}</p>
            </motion.div>
          ))}
        </div>
      </section>

      {/* HOW IT WORKS */}
      <section
        id="steps"
        className="py-20 px-6 bg-white dark:bg-gray-950 text-center"
      >
        <h2 className="text-3xl md:text-4xl font-bold mb-12">How It Works</h2>
        <div className="flex flex-col md:flex-row justify-center items-center gap-12 max-w-5xl mx-auto">
          {steps.map((step, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 40 }}
              whileInView={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: i * 0.2 }}
              viewport={{ once: true }}
              className="flex-1 p-6 rounded-xl bg-card shadow-md border border-muted-foreground/10"
            >
              <div className="text-4xl font-bold text-indigo-500 mb-4">
                {i + 1}
              </div>
              <h4 className="text-xl font-semibold mb-2">{step.title}</h4>
              <p className="text-muted-foreground">{step.desc}</p>
            </motion.div>
          ))}
        </div>
      </section>

      {/* STATS */}
      <section
        id="stats"
        className="py-20 px-6 bg-gradient-to-r from-purple-100 to-indigo-100 dark:from-gray-800 dark:to-gray-900 text-center"
      >
        <div className="max-w-5xl mx-auto grid md:grid-cols-3 gap-8">
          {stats.map((stat, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 30 }}
              whileInView={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: i * 0.2 }}
              viewport={{ once: true }}
            >
              <div className="text-4xl font-bold text-indigo-600 dark:text-indigo-400">
                {stat.value}
              </div>
              <p className="text-muted-foreground mt-2">{stat.label}</p>
            </motion.div>
          ))}
        </div>
      </section>

      {/* TESTIMONIALS */}
      <section
        id="testimonials"
        className="py-20 px-6 bg-white dark:bg-gray-950 text-center"
      >
        <h2 className="text-3xl md:text-4xl font-bold mb-12">
          What Our Clients Say
        </h2>
        <div className="grid md:grid-cols-3 gap-8 max-w-6xl mx-auto">
          {testimonials.map((t, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 40 }}
              whileInView={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: i * 0.2 }}
              viewport={{ once: true }}
              className="p-6 rounded-xl bg-card shadow-md border border-muted-foreground/10"
            >
              <p className="mb-4 text-muted-foreground italic">"{t.quote}"</p>
              <h4 className="font-semibold">{t.name}</h4>
              <p className="text-sm text-muted-foreground">{t.role}</p>
            </motion.div>
          ))}
        </div>
      </section>

      {/* PRICING */}
      <section
        id="pricing"
        className="py-20 px-6 bg-gradient-to-b from-purple-100 to-indigo-100 dark:from-gray-800 dark:to-gray-900 text-center"
      >
        <h2 className="text-3xl md:text-4xl font-bold mb-12">
          Choose Your Plan
        </h2>
        <div className="grid md:grid-cols-3 gap-8 max-w-6xl mx-auto">
          {pricingPlans.map((plan, i) => (
            <motion.div
              key={i}
              initial={{ opacity: 0, y: 40 }}
              whileInView={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: i * 0.2 }}
              viewport={{ once: true }}
              className="p-8 rounded-2xl bg-card shadow-lg hover:shadow-xl transition border border-muted-foreground/10 flex flex-col items-center"
            >
              <h3 className="text-xl font-bold mb-2">{plan.tier}</h3>
              <div className="text-3xl font-bold text-indigo-500 mb-4">
                {plan.price}
              </div>
              <ul className="mb-6 space-y-2 text-muted-foreground">
                {plan.features.map((f, idx) => (
                  <li key={idx}>• {f}</li>
                ))}
              </ul>
              <Button>Choose Plan</Button>
            </motion.div>
          ))}
        </div>
      </section>

      {/* CTA */}
      <section className="py-20 px-6 text-center bg-white dark:bg-gray-950">
        <h2 className="text-3xl md:text-4xl font-bold mb-6">
          Ready to Boost Your SaaS?
        </h2>
        <p className="text-muted-foreground mb-8 max-w-xl mx-auto">
          Join thousands of businesses building stunning websites with
          SaaSBrand.
        </p>
        <Button size="lg" className="px-10 py-6 text-lg">
          Get Started Free
        </Button>
      </section>

      {/* FOOTER */}
      <footer
        id="footer"
        className="bg-gradient-to-b from-white to-indigo-50 dark:from-gray-950 dark:to-gray-900 text-foreground mt-auto relative"
      >
        <div className="max-w-7xl mx-auto py-16 px-6 grid md:grid-cols-4 gap-12">
          <div>
            <h3 className="text-2xl font-bold bg-gradient-to-r from-indigo-500 to-purple-500 bg-clip-text text-transparent mb-4">
              SaaSBrand
            </h3>
            <p className="text-muted-foreground mb-4">
              We build beautiful, modern SaaS landing pages effortlessly.
            </p>
            <div className="flex gap-4">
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
          {footerLinks.map((col, idx) => (
            <div key={idx}>
              <h4 className="font-semibold mb-4">{col.title}</h4>
              <ul className="space-y-2 text-muted-foreground">
                {col.links.map((link, i) => (
                  <li key={i}>
                    <a href="#" className="hover:text-indigo-500">
                      {link}
                    </a>
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
        <Separator className="my-6" />
        <p className="text-center text-muted-foreground pb-6 text-sm">
          © {new Date().getFullYear()} SaaSBrand. All rights reserved.
        </p>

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
