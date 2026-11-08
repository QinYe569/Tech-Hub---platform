package com.techshare.utils;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * MD5 加密工具：用户密码存储用
 */
public class Md5Util {

    /**
     * 对明文做 MD5 加密（加盐可在此扩展）
     */
    public static String md5(String plainText) {
        return DigestUtils.md5DigestAsHex(plainText.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 校验明文与密文是否一致
     */
    public static boolean matches(String plainText, String encrypted) {
        return md5(plainText).equalsIgnoreCase(encrypted);
    }
}
