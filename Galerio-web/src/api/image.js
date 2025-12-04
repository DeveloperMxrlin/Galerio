const API_BASE = "/api/image";

export async function listImages({ directory, startAt = 0, count = 50, sort = "newest" }) {
  const body = {
    directory,
    startAt,
    count,
    sort
  };

  const res = await fetch(`${API_BASE}/images`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });

  if (!res.ok) throw new Error(`Error while loading image list: ${res.status}`);
  return res.json();
}

export async function listDirectories(path = null) {
  const body = path ? { path } : {};

  const res = await fetch(`${API_BASE}/directories`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });

  if (!res.ok) throw new Error(`Error while loading directories: ${res.status}`);
  return res.json();
}

export async function getImage(id) {
  const res = await fetch(`${API_BASE}/image/${id}`);
  if (!res.ok) throw new Error(`Image not found: ${res.status}`);
  return res.blob();
}

export async function getStatus() {
  const res = await fetch(`${API_BASE}/status`);
  if (!res.ok) throw new Error(`Error while trying to get status: ${res.status}`);
  return res.json();
}