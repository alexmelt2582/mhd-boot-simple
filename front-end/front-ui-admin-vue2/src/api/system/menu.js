import service from "@/utils/service";

export async function buildSystemMenu() {
  return service({
    url: "api/system/menu/build",
    method: "get"
  });
}

export async function listAllSystemMenu() {
  return service({
    url: "api/system/menu/listAll",
    method: "get"
  });
}

export async function getSystemMenu(id) {
  return service({
    url: "api/system/menu/get?id=" + id,
    method: "get"
  });
}

export async function addSystemMenu(data) {
  return service({
    url: "api/system/menu/create",
    method: "post",
    data
  });
}

export async function updateSystemMenu(data) {
  return service({
    url: "api/system/menu/update",
    method: "put",
    data: data
  });
}

export async function delSystemMenu(ids) {
  return service({
    url: "api/system/menu/delete",
    method: "delete",
    data: ids
  });
}

export async function listSystemMenuByRole(roleId) {
  return service({
    url: "api/system/menu/listByRole?roleId=" + roleId,
    method: "get"
  });
}

export async function listSystemMenuChild(parentId) {
  return service({
    url: "api/system/menu/listChild?parentId=" + parentId,
    method: "get"
  });
}
