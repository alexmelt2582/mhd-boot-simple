import service from "@/utils/service";

export async function pageSystemLog(query) {
  return service({
    url: "api/system/log/page",
    method: "get",
    params: query || undefined
  });
}

export async function downloadSystemLog(query) {
  return service({
    url: "api/system/log/download",
    method: "get",
    params: query || undefined,
    responseType: "blob"
  });
}
