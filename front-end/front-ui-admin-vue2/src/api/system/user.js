import service from "@/utils/service";

export async function pageSystemUser(query) {
  return service({
    url: "api/system/user/page",
    method: "get",
    params: query || undefined
  });
}

export async function getSystemUser(id) {
  return service({
    url: "api/system/user/get?id=" + id,
    method: "get"
  });
}

export async function addSystemUser(data) {
  return service({
    url: "api/system/user/create",
    method: "post",
    data
  });
}

export async function updateSystemUser(data) {
  return service({
    url: "api/system/user/update",
    method: "put",
    data: data
  });
}

export async function delSystemUser(ids) {
  return service({
    url: "api/system/user/delete",
    method: "delete",
    data: ids
  });
}

export async function updatePass(data) {
  return service({
    url: "api/system/user/updatePass",
    method: "post",
    data: data
  });
}

export async function changeUserStatus(data) {
  return service({
    url: "api/system/user/status",
    method: "post",
    data
  });
}

export async function resetPwd(ids) {
  return service({
    url: "api/system/user/resetPwd",
    method: "post",
    data: ids
  });
}

export async function updateAvatar(data) {
  return service({
    url: "api/system/user/avatar",
    method: "post",
    data: data
  });
}
