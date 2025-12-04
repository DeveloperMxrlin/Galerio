const API_BASE = "/api/auth";

export async function login(username, password) {
    try {
        const res = await fetch(`${API_BASE}/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password }),
            credentials: "include"
        });
        if (!res.ok) {
            throw new Error("Login failed");
        }
        return true;

    } catch (err) {
        console.error("Login error:", err);
        throw err;
    }
}

export async function logout(){
    try{
        const res = await fetch(`${API_BASE}/logout`, {
            method: "POST",
            credentials: "include"
        });
        if(!res.ok){
            throw new Error("Logout failed");
        }
        return true;
    }catch(err){
        console.error("Logout error:", err);
        throw err;
    }
}

export async function isLoggedIn() {
    try {
        const res = await fetch(`${API_BASE}/me`, {
            credentials: "include"
        });

        if (!res.ok) {
            return false;
        }

        const user = await res.json();
        return user;

    } catch (err) {
        console.error("Check login error:", err);
        return false;
    }
}