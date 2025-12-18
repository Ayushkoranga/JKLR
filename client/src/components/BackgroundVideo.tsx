import { memo } from "react";

const BackgroundVideo = memo(() => (
    <video key="bg-video"
        autoPlay
        loop
        muted
        playsInline
        preload="auto"
        className="absolute inset-0 w-full h-full object-cover"
    >
        <source
            src={`${import.meta.env.VITE_BASE.replace(/\/$/, "")}/234706_small.mp4`}
            type="video/mp4"
        />
    </video>
));

export default BackgroundVideo;
