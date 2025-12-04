"use client";

import { useEffect, useState } from "react";
import { listDirectories } from "@/api/image";

export default function DirectoryFilter({ currentPath, setCurrentPath }) {
  const [directories, setDirectories] = useState([]);
  const [loading, setLoading] = useState(false);

  // Load directories whenever currentPath changes
  useEffect(() => {
    const fetchDirs = async () => {
      setLoading(true);
      try {
        const dirs = await listDirectories(currentPath);
        setDirectories(dirs);
      } catch (err) {
        console.error("Failed to load directories:", err);
        toast.error("Failed to load directories.");
      } finally {
        setLoading(false);
      }
    };

    fetchDirs();
  }, [currentPath]);

  const handleEnter = dirName => {
    setCurrentPath(currentPath ? `${currentPath}/${dirName}` : dirName);
  };

  const handleBack = () => {
    if (!currentPath) return;
    const parts = currentPath.split("/");
    parts.pop();
    setCurrentPath(parts.length > 0 ? parts.join("/") : null);
  };

  return (
    <div className="border-b border-zinc-800 py-6">
      <h2 className="text-white mb-2 font-semibold px-3">Filter:</h2>

      {/* Current dir */}
      <div className="text-gray-400 text-sm mb-2 px-3">
        Selected directory: {currentPath || "Root"}
      </div>

      {/* Breadcrumb / Back */}
      {currentPath && (
        <button
          onClick={handleBack}
          className="text-gray-400 text-sm mb-2 hover:text-gray-200 px-3"
        >
          &hellip; (Back)
        </button>
      )}

      {/* Directory List */}
      {loading ? (
        <div className="text-gray-400 text-sm">Loading...</div>
      ) : directories.length === 0 ? (
        <div className="text-gray-400 text-sm">No subdirectories</div>
      ) : (
        <ul className="space-y-1 max-h-60 overflow-y-auto">
          {directories.map(dir => {
            const fullPath = currentPath ? `${currentPath}/${dir.name}` : dir.name;
            return (
              <li
                key={fullPath}
                onClick={() => handleEnter(dir.name)}
                className={`flex justify-between items-center cursor-pointer px-3 py-1 hover:bg-gray-600 text-white`}
              >
                <span>{dir.name}</span>
                <span className="text-gray-400 text-sm">{dir.count}</span>
              </li>
            );
          })}
        </ul>
      )}
    </div>
  );
}
