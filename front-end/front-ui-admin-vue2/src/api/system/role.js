import service from "@/utils/service";

export async function pageSystemRole(query) {
  return service({
    url: "api/system/role/page",
    method: "get",
    params: query || undefined
  });
}

export async function listAllSystemRole() {
  return service({
    url: "api/system/role/list",
    method: "get"
  });
}

export async function getSystemRole(id) {
  return service({
    url: "api/system/role/get?id=" + id,
    method: "get"
  });
}

export async function addSystemRole(data) {
  return service({
    url: "api/system/role/create",
    method: "post",
    data
  });
}

export async function updateSystemRole(data) {
  return service({
    url: "api/system/role/update",
    method: "put",
    data: data
  });
}

export async function delSystemRole(ids) {
  return service({
    url: "api/system/role/delete",
    method: "delete",
    data: ids
  });
}

export async function assignRoleMenu(data) {
  return service({
    url: "api/system/role/assign-role-menu",
    method: "post",
    data: data
  });
}
