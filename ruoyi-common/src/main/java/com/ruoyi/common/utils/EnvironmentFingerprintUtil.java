package com.ruoyi.common.utils;

import com.ruoyi.common.utils.sign.Md5Utils;
import com.ruoyi.common.utils.StringUtils;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;

/**
 * 环境标识生成工具类
 * 用于生成服务端部署环境的唯一标识
 */
public class EnvironmentFingerprintUtil {

    /**
     * 生成服务端环境唯一标识
     * 组合：MAC地址 + 主机名 + 系统架构
     * 考虑极端情况：如无法获取MAC地址，使用UUID作为降级方案
     */
    public static String generateEnvironmentHash() {
        try {
            StringBuilder rawFingerprint = new StringBuilder();
            
            // 1. 获取MAC地址（优先使用非回环网卡）
            String macAddress = getMacAddress();
            if (StringUtils.isNotEmpty(macAddress)) {
                rawFingerprint.append(macAddress);
            }
            
            // 2. 获取主机名
            String hostname = InetAddress.getLocalHost().getHostName();
            rawFingerprint.append("_")
                         .append(hostname);
            
            // 3. 获取系统架构
            String osArch = System.getProperty("os.arch");
            rawFingerprint.append("_")
                         .append(osArch);
            
            // 4. 生成MD5哈希
            return Md5Utils.hash(rawFingerprint.toString());
        } catch (Exception e) {
            // 降级方案：使用UUID
            return UUID.randomUUID().toString().replace("-", "");
        }
    }

    /**
     * 获取MAC地址
     * 优先获取非回环网卡的MAC地址
     * 对网络接口进行排序，确保每次遍历的顺序相同
     */
    private static String getMacAddress() {
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            List<NetworkInterface> validInterfaces = new ArrayList<>();
            
            // 收集所有有效的网络接口
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface ni = networkInterfaces.nextElement();
                
                // 跳过回环网卡和虚拟网卡
                if (ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                
                // 跳过未启用的网卡
                if (!ni.isUp()) {
                    continue;
                }
                
                byte[] mac = ni.getHardwareAddress();
                if (mac != null && mac.length > 0) {
                    validInterfaces.add(ni);
                }
            }
            
            // 对网络接口进行排序，确保每次遍历的顺序相同
            validInterfaces.sort((o1, o2) -> {
                try {
                    return o1.getName().compareTo(o2.getName());
                } catch (Exception e) {
                    return 0;
                }
            });
            
            // 选择第一个有效的网络接口
            if (!validInterfaces.isEmpty()) {
                NetworkInterface ni = validInterfaces.get(0);
                byte[] mac = ni.getHardwareAddress();
                if (mac != null && mac.length > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        sb.append(String.format("%02X", mac[i]));
                        if (i < mac.length - 1) {
                            sb.append(":");
                        }
                    }
                    return sb.toString();
                }
            }
        } catch (SocketException e) {
            // 获取MAC地址失败，返回空
        }
        return null;
    }

    /**
     * 获取简化版环境标识（用于日志和显示）
     */
    public static String getSimpleEnvironmentId() {
        String fullHash = generateEnvironmentHash();
        return fullHash.substring(0, 8); // 取前8位作为简化标识
    }
}
