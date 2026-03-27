package com.mhd.interview.common.constant;

/**
 * Redis 相关常量
 *
 * @author zhao-hao-dong
 * @since 2025-07-02
 */
public interface RedisConstant {

    /**
     * Redis key 分隔符
     */
    String SEPARATOR = ":";

    /**
     * 验证码相关
     */
    interface CAPTCHA {
        /**
         * 验证码前缀
         */
        String PREFIX = "captcha";

        /**
         * 验证码key格式：captcha:uuid
         */
        static String getKey(String uuid) {
            return PREFIX + SEPARATOR + uuid;
        }
    }

    /**
     * 邮箱相关
     */
    interface EMAIL {
        /**
         * 邮箱前缀
         */
        String PREFIX = "email";

        /**
         * 邮箱key格式：email:uuid
         */
        static String getKey(String uuid) {
            return PREFIX + SEPARATOR + uuid;
        }
    }

    /**
     * 用户相关
     */
    interface USER {
        /**
         * 用户信息前缀
         */
        String PREFIX = "user";

        /**
         * 用户登录token前缀
         */
        String TOKEN_PREFIX = "token";

        /**
         * 用户信息key格式：user:userId
         */
        static String getUserKey(Long userId) {
            return PREFIX + SEPARATOR + userId;
        }

        /**
         * 用户token key格式：token:userId
         */
        static String getTokenKey(Long userId) {
            return TOKEN_PREFIX + SEPARATOR + userId;
        }
    }

    /**
     * 系统相关
     */
    interface SYSTEM {
        /**
         * 系统配置前缀
         */
        String PREFIX = "system";

        /**
         * 系统配置key格式：system:configKey
         */
        static String getConfigKey(String configKey) {
            return PREFIX + SEPARATOR + configKey;
        }
    }

    /**
     * 缓存相关
     */
    interface CACHE {
        /**
         * 缓存前缀
         */
        String PREFIX = "cache";

        /**
         * 通用缓存key格式：cache:module:key
         */
        static String getCacheKey(String module, String key) {
            return PREFIX + SEPARATOR + module + SEPARATOR + key;
        }
    }
}
