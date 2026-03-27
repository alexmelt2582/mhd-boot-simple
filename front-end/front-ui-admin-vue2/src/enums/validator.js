import { isValidEmail } from "@/utils/validate";

export const usernameValidator = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入用户名"));
  } else if (value.length < 4 || value.length > 16) {
    callback(new Error("用户名长度必须在4到16个字符之间"));
  } else if (!/^[a-zA-Z0-9_\u4e00-\u9fa5-]{4,16}$/.test(value)) {
    callback(new Error("用户名只能包含字母、数字、下划线、减号或汉字"));
  } else {
    callback();
  }
};

export const passwordValidator = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入密码"));
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error("密码长度必须在6到20个字符之间"));
  } else if (!/^[a-zA-Z0-9_-]{6,16}$/.test(value)) {
    callback(new Error("密码只能包含字母、数字、下划线或减号"));
  } else {
    callback();
  }
};

export const emailValidator = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入邮箱地址"));
  } else if (!isValidEmail(value)) {
    callback(new Error("请输入有效的邮箱地址"));
  } else {
    callback();
  }
};

export const phoneValidator = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入手机号码"));
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error("请输入有效的手机号码"));
  } else {
    callback();
  }
};
