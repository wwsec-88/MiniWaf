package org.example.miniwaf.util;

import java.net.ServerSocket;

public class NetworkUtil {

    private NetworkUtil() {
        // 私有构造，防止实例化
    }

    /**
     * 判断端口是否可用（未被占用）
     * @param port 端口号
     * @return true 可用，false 不可用
     */
    public static boolean isPortAvailable(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setReuseAddress(true);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

