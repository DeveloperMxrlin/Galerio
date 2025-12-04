"use client";

import { useState, useEffect, useRef } from "react";
import { useRouter, usePathname, useSearchParams } from "next/navigation";
import { logout } from "@/api/auth";
import DirectoryFilter from "./DirectoryFilter";
import { MdCheck, MdSettings } from "react-icons/md";

export default function Sidebar() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const pathname = usePathname();

  const paramSort = searchParams.get("sort") || "newest";
  const paramFilter = searchParams.get("filter") || null;

  const [sort, setSort] = useState(paramSort);
  const [currentPath, setCurrentPath] = useState(paramFilter);
  const [isMobile, setIsMobile] = useState(false);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [changesMade, setChangesMade] = useState(false);

  const settingsRef = useRef(null);

  useEffect(() => {
    function handleClickOutside(event) {
      if (settingsRef.current && !settingsRef.current.contains(event.target)) {
        setSettingsOpen(false);
      }
    }

    if (settingsOpen) document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, [settingsOpen]);

  useEffect(() => {
    if (sort !== paramSort || currentPath !== paramFilter) {
      setChangesMade(true);
    } else {
      setChangesMade(false);
    }
  }, [sort, currentPath]);

  // Prüft die Bildschirmgröße
  useEffect(() => {
    const handleResize = () => setIsMobile(window.innerWidth < 768); // md = 768px
    handleResize();
    window.addEventListener("resize", handleResize);
    return () => window.removeEventListener("resize", handleResize);
  }, []);

  const sortOptions = [
    { label: "Newest", value: "newest" },
    { label: "Oldest", value: "oldest" },
    { label: "A-Z", value: "a-z" },
    { label: "Z-A", value: "z-a" },
  ];

  const handleApply = () => {
    const params = new URLSearchParams();
    params.set("sort", sort);
    if (currentPath) params.set("filter", currentPath);
    window.location.href = `${pathname}?${params.toString()}`;
  };

  const handleLogout = async () => {
    await logout();
    router.push("/");
  };

  // --- Mobile Navbar ---
  if (isMobile) {
    return (
      <div className="bg-zinc-950 w-full p-4 flex flex-col gap-4">
        {/* Sort Buttons */}
        <div className="flex flex-wrap justify-center">
          {sortOptions.map(opt => (
            <button
              key={opt.value}
              className={`px-3 py-2 text-sm font-medium ${sort === opt.value
                ? "bg-sky-600 text-white"
                : "text-gray-200 hover:bg-gray-600"
                }`}
              onClick={() => setSort(opt.value)}
            >
              {opt.label}
            </button>
          ))}
        </div>

        {/* Directory Filter */}
        <DirectoryFilter currentPath={currentPath} setCurrentPath={setCurrentPath} />

        {/* Apply + Logout Buttons */}
        <div className="flex justify-around mt-auto">
          <button
            onClick={handleApply}
            className="px-4 py-2 bg-green-600 rounded text-white"
          >
            Apply
          </button>
          <button
            onClick={handleLogout}
            className="px-4 py-2 bg-red-600 rounded text-white"
          >
            Logout
          </button>
        </div>
      </div>
    );
  }

  // --- Desktop Sidebar ---
  return (
    <div className="w-64 bg-zinc-950 border-r border-zinc-800 sticky top-0 h-screen flex flex-col">
      <h1 className="text-3xl font-bold py-10 px-5 border-b border-zinc-800">Galerio</h1>

      <div className="overflow-y-auto">
        <div className="border-b border-zinc-800 px-3 py-6">
          <h2 className="text-white mb-2 font-semibold">Sort:</h2>
          <div className="flex">
            {sortOptions.map(opt => (
              <button
                key={opt.value}
                className={`flex-1 py-1 text-sm font-medium ${sort === opt.value
                  ? "bg-sky-600 text-white"
                  : "text-white hover:bg-gray-600"
                  }`}
                onClick={() => setSort(opt.value)}
              >
                {opt.label}
              </button>
            ))}
          </div>
        </div>
        <DirectoryFilter currentPath={currentPath} setCurrentPath={setCurrentPath} />
      </div>

      <div className="mt-auto relative p-4 border-t border-zinc-800">

        {/* Settings Dropdown */}
        {settingsOpen && (
          <div ref={settingsRef} className="absolute bottom-14 right-4 bg-zinc-900 border border-zinc-700 rounded-lg shadow-xl px-4 py-3 w-40">
            {/* vorerst leer */}
            <p className="text-zinc-400 text-sm italic">Settings…</p>
          </div>
        )}

        <div className="flex justify-end items-center gap-3">

          {/* Check Icon (nur sichtbar bei Änderungen) */}
          {changesMade && (
            <button
              onClick={handleApply}
              className="p-3 rounded-full bg-green-600 hover:bg-green-700 text-white shadow-md transition"
            >
              <MdCheck size={22} />
            </button>
          )}

          {/* Settings Icon (immer sichtbar) */}
          <button
            onClick={() => handleLogout()}
            className="p-3 rounded-full bg-zinc-800 hover:bg-zinc-700 text-white shadow-md transition"
          >
            <MdSettings size={22} />
          </button>

        </div>
      </div>
    </div>
  );
}
