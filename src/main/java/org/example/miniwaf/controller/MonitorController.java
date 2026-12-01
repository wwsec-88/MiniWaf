package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafSite;
import org.example.miniwaf.service.impl.WafService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.*;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {

    private final WafService wafService;

    public MonitorController(WafService wafService) {
        this.wafService = wafService;
    }

    @GetMapping("/host")
    public ApiResponse<Map<String, Object>> host() {
        Map<String, Object> data = new LinkedHashMap<>();
        try {
            OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
            com.sun.management.OperatingSystemMXBean sunOs = null;
            if (os instanceof com.sun.management.OperatingSystemMXBean) {
                sunOs = (com.sun.management.OperatingSystemMXBean) os;
            }

            // CPU
            Map<String, Object> cpu = new LinkedHashMap<>();
            cpu.put("availableProcessors", os.getAvailableProcessors());
            cpu.put("systemLoadAverage", os.getSystemLoadAverage());
            if (sunOs != null) {
                double sysCpuLoad = sunOs.getSystemCpuLoad();
                double procCpuLoad = sunOs.getProcessCpuLoad();
                cpu.put("systemCpuLoad", roundPct(sysCpuLoad));
                cpu.put("processCpuLoad", roundPct(procCpuLoad));
                cpu.put("idlePercent", Math.max(0, 100.0 - roundPct(sysCpuLoad)));
            }
            data.put("cpu", cpu);

            // Memory
            Map<String, Object> mem = new LinkedHashMap<>();
            if (sunOs != null) {
                long total = sunOs.getTotalPhysicalMemorySize();
                long free = sunOs.getFreePhysicalMemorySize();
                long used = Math.max(0, total - free);
                mem.put("total", total);
                mem.put("free", free);
                mem.put("used", used);
                mem.put("usedPercent", total > 0 ? ((double) used / total) : 0);
            }
            // JVM
            Map<String, Object> jvm = new LinkedHashMap<>();
            Runtime rt = Runtime.getRuntime();
            jvm.put("heapMax", rt.maxMemory());
            jvm.put("heapTotal", rt.totalMemory());
            jvm.put("heapFree", rt.freeMemory());
            jvm.put("heapUsed", Math.max(0, rt.totalMemory() - rt.freeMemory()));
            jvm.put("vmName", ManagementFactory.getRuntimeMXBean().getVmName());
            jvm.put("vmVersion", ManagementFactory.getRuntimeMXBean().getVmVersion());
            jvm.put("vmVendor", ManagementFactory.getRuntimeMXBean().getVmVendor());
            jvm.put("javaVersion", System.getProperty("java.version"));
            jvm.put("javaHome", System.getProperty("java.home"));
            jvm.put("userDir", System.getProperty("user.dir"));
            jvm.put("startTimeMs", ManagementFactory.getRuntimeMXBean().getStartTime());
            try {
                // 过滤 JVM 启动参数中的敏感配置（如 -Dspring.datasource.password=xxx），防止凭据泄露
                StringBuilder args = new StringBuilder();
                for (String arg : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
                    String lower = arg.toLowerCase();
                    if (lower.contains("password") || lower.contains("secret") || lower.contains("credential")
                            || lower.contains("token") || lower.contains("api-key") || lower.contains("apikey")) {
                        int eq = arg.indexOf('=');
                        args.append(eq > 0 ? arg.substring(0, eq + 1) + "******" : "******").append(' ');
                    } else {
                        args.append(arg).append(' ');
                    }
                }
                jvm.put("inputArgs", args.toString().trim());
            } catch (Exception ignored) {}

            data.put("memory", mem);
            data.put("jvm", jvm);

            // Disks
            List<Map<String, Object>> disks = new ArrayList<>();
            File[] roots = File.listRoots();
            if (roots != null) {
                for (File r : roots) {
                    try {
                        long total = r.getTotalSpace();
                        long free = r.getFreeSpace();
                        long usable = r.getUsableSpace();
                        long used = Math.max(0, total - free);
                        Map<String, Object> d = new LinkedHashMap<>();
                        d.put("path", r.getPath());
                        d.put("total", total);
                        d.put("free", free);
                        d.put("usable", usable);
                        d.put("used", used);
                        d.put("usedPercent", total > 0 ? ((double) used / total) : 0);
                        disks.add(d);
                    } catch (Exception ignored) {}
                }
            }
            data.put("disks", disks);

            // OS & process
            Map<String, Object> sys = new LinkedHashMap<>();
            sys.put("osName", System.getProperty("os.name"));
            sys.put("osArch", System.getProperty("os.arch"));
            sys.put("osVersion", System.getProperty("os.version"));
            sys.put("pid", getPid());
            sys.put("uptimeMs", ManagementFactory.getRuntimeMXBean().getUptime());
            try {
                java.net.InetAddress local = java.net.InetAddress.getLocalHost();
                sys.put("hostname", local.getHostName());
            } catch (Exception ignored) {}
            data.put("system", sys);

        } catch (Exception e) {
            // ignore, return partial data
        }

        return ApiResponse.success(data);
    }

    @GetMapping("/sites")
    public ApiResponse<List<WafSite>> sites() {
        List<WafSite> list = wafService.getWafLists();
        return ApiResponse.success(list);
    }

    private double roundPct(double v) {
        if (v < 0 || Double.isNaN(v)) return 0;
        return Math.round(v * 1000.0) / 10.0; // 0.0-100.0, 1 decimal
    }

    private long getPid() {
        try {
            String jvmName = ManagementFactory.getRuntimeMXBean().getName();
            int idx = jvmName.indexOf('@');
            if (idx > 0) {
                return Long.parseLong(jvmName.substring(0, idx));
            }
        } catch (Exception ignored) {}
        return -1;
    }
}


