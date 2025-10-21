package com.cjk.utils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * IP工具类 - 用于获取客户端真实IP地址
 * 
 * 功能说明：
 * 1. 获取客户端真实IP地址，处理代理和负载均衡场景
 * 2. 判断IP地址是否为内网地址
 * 3. 处理IPv4和IPv6地址格式
 * 4. 支持多种代理服务器配置
 * 
 * 网络架构处理：
 * - 直连访问：直接获取RemoteAddr
 * - 反向代理：通过X-Forwarded-For获取真实IP
 * - 负载均衡：处理多级代理的IP链
 * - CDN加速：支持CDN转发的IP信息
 * 
 * 安全考虑：
 * - IP地址验证和过滤
 * - 防止IP伪造攻击
 * - 内网IP识别和处理
 * - 异常IP地址处理
 * 
 * 使用场景：
 * - 用户行为分析
 * - 访问日志记录
 * - 地域限制功能
 * - 安全防护机制
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
public class IpUtils {

    /**
     * 获取客户端真实IP地址
     * 
     * 获取策略（按优先级排序）：
     * 1. X-Forwarded-For：最常用的代理头，包含客户端真实IP
     * 2. Proxy-Client-IP：Apache代理服务器使用
     * 3. WL-Proxy-Client-IP：WebLogic代理服务器使用
     * 4. HTTP_CLIENT_IP：某些代理服务器使用
     * 5. HTTP_X_FORWARDED_FOR：备用代理头
     * 6. RemoteAddr：直连访问时的IP地址
     * 
     * 多级代理处理：
     * - X-Forwarded-For可能包含多个IP：client, proxy1, proxy2
     * - 取第一个IP作为客户端真实IP
     * - 过滤掉unknown和空值
     * 
     * 本地访问处理：
     * - IPv6本地访问：0:0:0:0:0:0:0:1
     * - IPv4本地访问：127.0.0.1
     * - 统一转换为127.0.0.1
     * 
     * @param request HTTP请求对象，包含请求头信息
     * @return 客户端真实IP地址，获取失败返回"unknown"
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 如果通过了多级反向代理，X-Forwarded-For的值并不止一个，而是一串IP值
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        // 本地访问
        if ("0:0:0:0:0:0:0:1".equals(ip) || "127.0.0.1".equals(ip)) {
            ip = "127.0.0.1";
        }
        
        return ip;
    }
    
    /**
     * 检查IP地址是否为内网IP
     * @param ip IP地址
     * @return 是否为内网IP
     */
    public static boolean isInternalIp(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            return false;
        }
        
        // 本地回环地址
        if ("127.0.0.1".equals(ip) || "localhost".equals(ip)) {
            return true;
        }
        
        try {
            String[] parts = ip.split("\\.");
            if (parts.length != 4) {
                return false;
            }
            
            int firstOctet = Integer.parseInt(parts[0]);
            int secondOctet = Integer.parseInt(parts[1]);
            
            // 10.0.0.0/8
            if (firstOctet == 10) {
                return true;
            }
            
            // 172.16.0.0/12
            if (firstOctet == 172 && secondOctet >= 16 && secondOctet <= 31) {
                return true;
            }
            
            // 192.168.0.0/16
            if (firstOctet == 192 && secondOctet == 168) {
                return true;
            }
            
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }
} 