package com.playymcmc007.uselessthings.client.model;

import net.minecraft.client.model.geom.builders.CubeListBuilder;

/**
 * 临时探针：反射列出 CubeListBuilder 全部方法，确认是否支持 per-face UV。
 * 结果写入 build/uvprobe.txt，随后删除本文件。
 */
final class UvProbe {
    private UvProbe() {
    }

    static {
        StringBuilder sb = new StringBuilder();
        try {
            for (java.lang.reflect.Method m : CubeListBuilder.class.getDeclaredMethods()) {
                sb.append(m.getReturnType().getSimpleName()).append(' ')
                        .append(m.getName()).append('(');
                Class<?>[] ps = m.getParameterTypes();
                for (int i = 0; i < ps.length; i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(ps[i].getSimpleName());
                }
                sb.append(")\n");
            }
            java.nio.file.Files.writeString(
                    java.nio.file.Paths.get("build/uvprobe.txt"), sb.toString());
        } catch (Throwable t) {
            try {
                java.nio.file.Files.writeString(
                        java.nio.file.Paths.get("build/uvprobe.txt"), "ERR " + t);
            } catch (Throwable ignored) {
                // ignore
            }
        }
    }

    static void touch() {
    }
}
