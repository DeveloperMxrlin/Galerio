"use client";

import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { login, isLoggedIn } from "@/api/auth";
import { AiOutlineEye, AiOutlineEyeInvisible } from "react-icons/ai";
import toast from "react-hot-toast";

export default function LoginPage() {
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    async function checkLogin() {
      try {
        const loggedInUser = await isLoggedIn();
        if (loggedInUser) router.push("/galerio");
      } catch (err) {}
    }
    checkLogin();
  }, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await login(username, password);
      router.push("/galerio");
    } catch {
      toast.error("Login failed. Wrong username or password.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen bg-zinc-950 flex items-center justify-center px-4">

      <form
        onSubmit={handleSubmit}
        className="bg-zinc-900 p-8 md:p-12 rounded-2xl shadow-xl w-full max-w-md flex flex-col gap-6"
      >
        <h1 className="text-3xl font-bold text-white text-center">Galerio Login</h1>

        {/* Username */}
        <div className="flex flex-col">
          <label className="text-gray-200 mb-1 text-sm font-medium">Username</label>
          <input
            type="text"
            placeholder="Enter username"
            value={username}
            onChange={e => setUsername(e.target.value)}
            className="w-full px-4 py-3 bg-zinc-800 rounded-lg border border-zinc-800 text-white placeholder-gray-400 focus:outline-none focus:border-zinc-700 transition"
            required
          />
        </div>

        {/* Password */}
        <div className="flex flex-col relative">
          <label className="text-gray-200 mb-1 text-sm font-medium">Password</label>
          <input
            type={showPassword ? "text" : "password"}
            placeholder="Enter password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            className="w-full px-4 py-3 bg-zinc-800 rounded-lg border border-zinc-800 text-white placeholder-gray-400 focus:outline-none focus:border-zinc-700 transition"
            required
          />
          <button
            type="button"
            className="absolute right-3 top-[38px] text-gray-400 hover:text-white"
            onClick={() => setShowPassword(!showPassword)}
          >
            {showPassword ? <AiOutlineEyeInvisible size={20} /> : <AiOutlineEye size={20} />}
          </button>
        </div>

        {/* Submit Button */}
        <button
          type="submit"
          disabled={loading}
          className={`w-full py-3 rounded-lg font-semibold text-white transition
            ${loading ? "bg-gray-600 cursor-not-allowed" : "bg-sky-600 hover:bg-sky-700"}`}
        >
          {loading ? "Logging in..." : "Login"}
        </button>
      </form>
    </div>
  );
}
