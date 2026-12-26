package net.kdt.pojavlaunch.customcontrols;

import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class LauncherControlBridge {
    public static final int PORT = 25591;

    private static volatile Socket activeSocket;
    private static volatile PrintWriter activeWriter;
    private static volatile Thread serverThread;

    public static synchronized void start() {
        if (serverThread != null) return;
        serverThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(PORT, 1, InetAddress.getByName("127.0.0.1"))) {
                while (true) {
                    Socket socket = serverSocket.accept();
                    synchronized (LauncherControlBridge.class) {
                        if (activeSocket != null) {
                            try { activeSocket.close(); } catch (Throwable ignored) { }
                        }
                        activeSocket = socket;
                        try {
                            activeWriter = new PrintWriter(socket.getOutputStream(), true);
                        } catch (Throwable t) {
                            activeWriter = null;
                        }
                    }
                    // Keep reading until the mod disconnects.
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                        while (reader.readLine() != null) {
                        }
                    } catch (Throwable ignored) {
                    }
                    synchronized (LauncherControlBridge.class) {
                        if (activeSocket == socket) {
                            activeSocket = null;
                            activeWriter = null;
                        }
                    }
                    try { socket.close(); } catch (Throwable ignored) { }
                }
            } catch (Throwable t) {
                Log.e("LauncherControlBridge", "Bridge stopped", t);
            }
        }, "LauncherControlBridge");
        serverThread.setDaemon(true);
        serverThread.start();
    }

    public static void sendAction(String actionId, boolean down) {
        if (actionId == null || actionId.trim().isEmpty()) return;
        PrintWriter writer;
        synchronized (LauncherControlBridge.class) {
            writer = activeWriter;
        }
        if (writer != null) {
            writer.println("PRESS " + actionId.trim() + " " + (down ? "1" : "0"));
        }
    }

    public static boolean isConnected() {
        synchronized (LauncherControlBridge.class) {
            return activeWriter != null;
        }
    }
}