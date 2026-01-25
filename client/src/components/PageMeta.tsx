import { useEffect } from "react";
import { useLocation } from "react-router-dom";

type PageMetaProps = {
    title: string;
    description: string;
    image?: string;
};

const FRONTEND_URL = window.location.origin;

const DEFAULT_SOCIAL_IMAGE = new URL(
    "/images/default-preview.png",
    FRONTEND_URL
).toString();

const PageMeta = ({ title, description, image }: PageMetaProps) => {
    const location = useLocation();

    useEffect(() => {
        // 1️⃣ Title
        document.title = `${title} | ${import.meta.env.VITE_APP_TITLE}`;

        // 2️⃣ Helpers
        const setMeta = (name: string, content: string) => {
            let tag = document.querySelector(`meta[name='${name}']`) as HTMLMetaElement;
            if (!tag) {
                tag = document.createElement("meta");
                tag.setAttribute("name", name);
                document.head.appendChild(tag);
            }
            tag.setAttribute("content", content);
        };

        const setPropertyMeta = (property: string, content: string) => {
            let tag = document.querySelector(`meta[property='${property}']`) as HTMLMetaElement;
            if (!tag) {
                tag = document.createElement("meta");
                tag.setAttribute("property", property);
                document.head.appendChild(tag);
            }
            tag.setAttribute("content", content);
        };

        // 3️⃣ ✅ CORRECT canonical / og:url computation
        const currentUrl = new URL(
            location.pathname + location.search,
            FRONTEND_URL
        ).toString();

        // 4️⃣ Meta
        setMeta("description", description);

        // Open Graph
        setPropertyMeta("og:title", title);
        setPropertyMeta("og:description", description);
        setPropertyMeta("og:url", currentUrl);
        setPropertyMeta("og:image", image || DEFAULT_SOCIAL_IMAGE);

        // Twitter
        setMeta("twitter:title", title);
        setMeta("twitter:description", description);
        setMeta("twitter:image", image || DEFAULT_SOCIAL_IMAGE);

        // 5️⃣ Canonical
        let canonical = document.querySelector("link[rel='canonical']") as HTMLLinkElement;
        if (!canonical) {
            canonical = document.createElement("link");
            canonical.setAttribute("rel", "canonical");
            document.head.appendChild(canonical);
        }
        canonical.setAttribute("href", currentUrl);

    }, [title, description, image, location]);

    return null;
};

export default PageMeta;
