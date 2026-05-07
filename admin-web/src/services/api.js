const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080/api";

let token = localStorage.getItem("admin_token") || "";
let loginPromise = null;

export async function adminLogin() {
  if (token) return token;
  if (loginPromise) return loginPromise;
  loginPromise = loginRequest();
  try {
    return await loginPromise;
  } finally {
    loginPromise = null;
  }
}

async function loginRequest() {
  const res = await fetch(`${API_BASE}/user/login`, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ code: "admin", nickname: "系统管理员" })
  });
  const body = await res.json();
  if (body.code !== 0) throw new Error(body.message || "管理员登录失败");
  token = body.data.token;
  localStorage.setItem("admin_token", token);
  localStorage.setItem("admin_user", JSON.stringify(body.data.user));
  return token;
}

export async function api(path, options = {}) {
  await adminLogin();
  const body = await request(path, options);
  if (body.code === 401) {
    clearAdminSession();
    await adminLogin();
    const retryBody = await request(path, options);
    if (retryBody.code !== 0) throw new Error(retryBody.message || "请求失败");
    return retryBody.data;
  }
  if (body.code !== 0) throw new Error(body.message || "请求失败");
  return body.data;
}

async function request(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, {
    method: options.method || "GET",
    headers: {
      "content-type": "application/json",
      Authorization: `Bearer ${token}`
    },
    body: options.body ? JSON.stringify(options.body) : undefined
  });
  return res.json();
}

export function clearAdminSession() {
  token = "";
  localStorage.removeItem("admin_token");
  localStorage.removeItem("admin_user");
}
