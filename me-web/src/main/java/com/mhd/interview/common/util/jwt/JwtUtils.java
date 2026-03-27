package com.mhd.interview.common.util.jwt;

import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.string.StringUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * jjwt工具类
 *
 * @author zhao-hao-dong
 **/
public class JwtUtils {
    private JwtUtils() {
    }

    /**
     * 利用jwt生成token信息.
     *
     * @param claims          数据声明（Claim）其实就是一个Map，比如我们想放入用户名，
     *                        可以简单的创建一个Map然后put进去
     * @param tokenExpireTime token 过期时间
     * @param secret          用于进行签名的秘钥 这个秘钥还会进行一次base64解码，所以最好长一点
     */
    public static String generateToken(Map<String, Object> claims, LocalDateTime tokenExpireTime, String secret) throws Exception {
        Date date = DateUtils.localDateTimeToDate(tokenExpireTime);
        secret = handleSecret(secret);
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);
        // 设置过期的时间
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(date) //设置过期的时间
                .signWith(key) // 设置key
                .compact();
    }


    /**
     * 利用jwt解析token信息.
     *
     * @param token  要解析的token信息
     * @param secret 用于进行签名的秘钥
     */
    public static Optional<Claims> getClaimsFromToken(String token, String secret) throws Exception {
        secret = handleSecret(secret);
        Claims claims;
        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(secret)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return Optional.of(claims);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * 验证token是否过期
     *
     * @param token  要解析的token信息
     * @param secret 用于进行签名的秘钥
     * @return true 表示过期，false表示不过期，如果没有设置过期时间，则也不认为过期
     */
    public static boolean isExpired(String token, String secret) throws Exception {
        Optional<Claims> claims = getClaimsFromToken(token, secret);
        if (claims.isPresent()) {
            Date expiration = claims.get().getExpiration();
            return expiration.after(new Date());
        }
        return false;
    }

    /**
     * 获取token中的参数值
     *
     * @param token  要解析的token信息
     * @param secret 用于进行签名的秘钥
     */
    public static Map<String, Object> extractInfo(String token, String secret) throws Exception {
        Optional<Claims> claims = getClaimsFromToken(token, secret);
        if (claims.isPresent()) {
            Map<String, Object> info = new HashMap<>(16);
            Set<String> keySet = claims.get().keySet();
            //通过迭代，提取token中的参数信息
            for (String key : keySet) {
                Object value = claims.get().get(key);
                info.put(key, value);
            }
            return info;
        }
        return null;
    }

    private static String handleSecret(String secret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] secretBytes = digest.digest(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return StringUtils.bytesToHexStr(secretBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws Exception {
        String secret = "bishe-system";
        Map<String, Object> map = new HashMap<>(16);
        map.put("userId", 123);
        map.put("userName", "java");
        String token = generateToken(map, DateUtils.getAfterHoursDate(1), secret);
        System.out.println("生成token:" + token);
        boolean flag = isExpired(token, secret);
        System.out.println("token是否有效:" + flag);
        Map<String, Object> resultMap = extractInfo(token, secret);
        System.out.println("从token获取参数值:" + resultMap);
    }
}
