"use client";

import { useEffect, useState, useRef, useCallback } from "react";
import { useSearchParams, useRouter } from "next/navigation";
import MasonryGallery from "@/components/MasonryGallery";
import Sidebar from "@/components/Sidebar";
import { listImages } from "@/api/image";
import { isLoggedIn } from "@/api/auth";
import { MdClose } from "react-icons/md";
import toast from "react-hot-toast";

export default function Galerio() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const sortParam = searchParams.get("sort") || "newest";
  const filterParam = searchParams.get("filter") || null;

  const [images, setImages] = useState([]);
  const [startAt, setStartAt] = useState(0);
  const [loading, setLoading] = useState(false);
  const [hasMore, setHasMore] = useState(true);
  const [viewerImage, setViewerImage] = useState(null);

  const loaderRef = useRef(null);

  useEffect(() => {
    async function checkLogin() {
      try {
        const loggedInUser = await isLoggedIn();
        if (!loggedInUser) {
          router.push("/");
          toast.error("Please log in to access Galerio.");
        }
      } catch (err) {
        router.push("/");
        toast.error("Please log in to access Galerio.");
      }
    }
    checkLogin();
  }, []);

  const loadMore = useCallback(async () => {
    if (loading || !hasMore) return;
    setLoading(true);

    try {
      const res = await listImages({ directory: filterParam, startAt, count: 30, sort: sortParam });
      if (!res || res.length === 0) {
        setHasMore(false);
        setLoading(false);
        return;
      }

      setImages(prev => {
        const existing = new Set(prev.map(i => i.id));
        const filtered = res.filter(i => !existing.has(i.id));
        return [...prev, ...filtered];
      });

      setStartAt(prev => prev + res.length);
    } catch (err) {
      console.error("Error loading images:", err);
      toast.error("Failed to load images.");
    } finally {
      setLoading(false);
    }
  }, [startAt, loading, hasMore, sortParam]);

  useEffect(() => {
    setImages([]);
    setStartAt(0);
    setHasMore(true);
  }, [sortParam]);

  useEffect(() => {
    const observer = new IntersectionObserver(
      entries => {
        if (entries[0].isIntersecting) loadMore();
      },
      { threshold: 0.5 }
    );

    if (loaderRef.current) observer.observe(loaderRef.current);
    return () => observer.disconnect();
  }, [loadMore]);

  return (
    <div className="flex flex-col md:flex-row min-h-screen bg-zinc-950 text-white">
      <Sidebar />

      {/* Masonry Gallery */}
      <div className="flex-1 overflow-y-auto p-4">
        <MasonryGallery images={images} onImageClick={setViewerImage} />
        {hasMore && (
          <div ref={loaderRef} className="w-full text-center py-6 text-gray-400">
            Loading...
          </div>
        )}
        {!hasMore && (
          <div className="text-center text-gray-500 py-6">No more pictures</div>
        )}
        {viewerImage && (
          <div className="fixed inset-0 bg-black bg-opacity-90 backdrop-blur-sm flex items-center justify-center z-50">

            {/* Close Button */}
            <button
              onClick={() => setViewerImage(null)}
              className="absolute top-4 right-4 text-white text-4xl font-bold z-50 cursor-pointer"
            >
              <MdClose />
            </button>

            {/* Image */}
            {viewerImage.fileType.startsWith("image") && (
              <img
                src={viewerImage.src}
                className="max-w-[95vw] max-h-[95vh] rounded-lg shadow-2xl"
              />
            )}

            {/* Video */}
            {viewerImage.fileType.startsWith("video") && (
              <video
                src={viewerImage.src}
                controls
                autoPlay
                className="max-w-[95vw] max-h-[95vh] rounded-lg shadow-2xl"
              />
            )}
          </div>
        )}
      </div>
    </div>
  );
}
