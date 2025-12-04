"use client";

import { useEffect, useState } from "react";
import { getImage } from "@/api/image";

export default function ImageItem({ id, fileType, onClick }) {
  const [src, setSrc] = useState(null);

  useEffect(() => {
    let isMounted = true;

    async function fetchImage() {
      try {
        const blob = await getImage(id);
        if (!isMounted) return;

        const url = URL.createObjectURL(blob);
        setSrc(url);
      } catch (err) {
        console.error("Image load error:", err);
        toast.error("Failed to load image.");
      }
    }

    fetchImage();
    return () => {
      isMounted = false;
    };
  }, [id]);

  return (
    <div className="w-full bg-black rounded-md overflow-hidden transition-transform duration-300 hover:shadow-xl hover:scale-[1.02] cursor-pointer"
      onClick={() => src && onClick({ id, fileType, src })}
      >
      {!src && (
        <div className="w-full pt-[56.25%] bg-zinc-800 animate-pulse"></div>
      )}

      {src && fileType.startsWith("image") && (
        <img
          src={src}
          alt=""
          className="w-full h-auto block"
          loading="lazy"
        />
      )}

      {src && fileType.startsWith("video") && (
        <video src={src} controls className="w-full h-auto block" />
      )}
    </div>
  );
}
