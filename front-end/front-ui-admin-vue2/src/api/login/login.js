import service from "@/utils/service";

export async function login(user) {
  return service({
    url: "api/auth/login",
    method: "post",
    data: user
  });
}

export async function logout() {
  return service({
    url: "api/auth/logout",
    method: "delete"
  });
}

export async function getCodeImg() {
  return service({
    url: "api/auth/code",
    method: "get"
  });
}

export async function getLoginInfo() {
  return service({
    url: "api/auth/info",
    method: "get"
  });
}
