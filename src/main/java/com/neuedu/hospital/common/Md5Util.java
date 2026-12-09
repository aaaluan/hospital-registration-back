package com.neuedu.hospital.common;

import org.apache.logging.log4j.message.Message;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * MD5 工具类。
 *
 * <p>密码一律使用「随机盐 + MD5」的方式存储：
 * 每个用户一个独立盐，就算两个人密码相同，库里的哈希也不同，
 * 常见密码的彩虹表也随之失效。</p>
 *
 * <p>说明：MD5 仍然属于弱哈希，生产环境应改用 BCrypt / Argon2。</p>
 */

public final class Md5Util {
    private Md5Util(){

    }

    /**
     * 计算字符串的 MD5 十六进制字符串（小写 32 位）。
     *
     * @param text 原文
     * @return 32 位小写十六进制；入参为 null 时返回 null
     */

    public static String md5(String text){
        if (text == null){
            return null;
        }
        try{
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length*2);
            for (byte b : bytes) {
                // byte 是带符号的，直接格式化负数会得到 ffffffxx，先 & 0xff 转成 0~255
                sb.append(String.format("%02x",b & 0xff));
            }
            return  sb.toString();
        } catch (NoSuchAlgorithmException e){
            throw new IllegalStateException("当前JDK不支持MD5",e);
        }
    }

    /**
     * 加盐哈希：md5(盐 + 明文)。
     *
     * <p>新增用户、修改密码、登录校验都必须走这一个入口，
     * 避免有人忘了加盐直接 md5(密码)，导致同一张表里两种算法混存。</p>
     *
     * @param salt 每个用户独立的随机盐
     * @param raw  明文密码
     * @return 32 位小写十六进制
     */

    public static String hash(String salt,String raw){
        return md5(salt+raw);
    }

    /**
     * 生成随机盐：16 位十六进制字符串。
     *
     * @return 16 位随机盐
     */

    public static String newSalt(){
        return UUID.randomUUID().toString().replace("-","").substring(0,16);
    }


}
