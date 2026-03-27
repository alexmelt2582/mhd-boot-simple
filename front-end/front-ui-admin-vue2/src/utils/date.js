import { format } from "date-fns";

/**
 * 格式化日期，当前默认格式方式是 "yyyy-MM-dd HH:mm:ss"
 * <p>
 * 如果传递的 datetime 为 undefined，则返回空字符串
 * @param datetime 日期
 * @param formatPattern 格式化方式
 * @returns {string} 格式化后的日期
 */
export function formatDate(datetime, formatPattern) {
  let defaultValue = "";
  if (datetime === undefined) {
    return defaultValue;
  }
  let pattern = formatPattern || "yyyy-MM-dd HH:mm:ss";
  // 假设从后端接收的时间是 ISO 8601 格式 "2025-03-06T12:34:56"
  const date = new Date(datetime);
  return format(date, pattern);
}

/**
 * 时间段问候语
 * @returns {string} 问候语
 */
export function getDayText() {
  // 获取当前时间
  let timeNow = new Date();
  // 获取当前小时
  let hours = timeNow.getHours();
  if (hours >= 6 && hours <= 10) return `早上好⛅，今天依旧是开心的一天！`;
  if (hours >= 10 && hours <= 14) return `中午好🌻，此刻吃饭、睡觉、打豆豆。`;
  if (hours >= 14 && hours <= 18) return `下午好🌞，尽情享受今天的美好时光。`;
  if (hours >= 18 && hours <= 24) return `晚上好🌇，注意早点休息哟！`;
  if (hours >= 0 && hours <= 6) return `凌晨好🌃，注意不要熬夜哟！`;
}
