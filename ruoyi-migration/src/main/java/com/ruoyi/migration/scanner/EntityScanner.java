package com.ruoyi.migration.scanner;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 实体类扫描器
 * 
 * @author ruoyi
 */
public class EntityScanner {
    /**
     * 扫描指定包路径下的所有类
     * 
     * @param basePackage 基础包路径
     * @return 类列表
     * @throws IOException IO异常
     * @throws ClassNotFoundException 类未找到异常
     */
    public static List<Class<?>> scan(String basePackage) throws IOException, ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();
        String packagePath = basePackage.replace(".", "/");
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Enumeration<URL> resources = classLoader.getResources(packagePath);

        while (resources.hasMoreElements()) {
            URL resource = resources.nextElement();
            String protocol = resource.getProtocol();

            if ("file".equals(protocol)) {
                scanFile(new File(resource.getFile()), basePackage, classes);
            } else if ("jar".equals(protocol)) {
                scanJar(resource, packagePath, classes);
            }
        }

        return classes;
    }

    /**
     * 扫描文件系统中的类
     * 
     * @param file 文件
     * @param packageName 包名
     * @param classes 类列表
     * @throws ClassNotFoundException 类未找到异常
     */
    private static void scanFile(File file, String packageName, List<Class<?>> classes) throws ClassNotFoundException {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isDirectory()) {
                        scanFile(f, packageName + "." + f.getName(), classes);
                    } else if (f.getName().endsWith(".class")) {
                        String className = packageName + "." + f.getName().substring(0, f.getName().length() - 6);
                        Class<?> clazz = Class.forName(className);
                        classes.add(clazz);
                    }
                }
            }
        }
    }

    /**
     * 扫描JAR包中的类
     * 
     * @param url URL
     * @param packagePath 包路径
     * @param classes 类列表
     * @throws IOException IO异常
     * @throws ClassNotFoundException 类未找到异常
     */
    private static void scanJar(URL url, String packagePath, List<Class<?>> classes) throws IOException, ClassNotFoundException {
        JarURLConnection jarURLConnection = (JarURLConnection) url.openConnection();
        JarFile jarFile = jarURLConnection.getJarFile();
        Enumeration<JarEntry> entries = jarFile.entries();

        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();

            if (name.startsWith(packagePath) && name.endsWith(".class")) {
                String className = name.replace("/", ".").substring(0, name.length() - 6);
                Class<?> clazz = Class.forName(className);
                classes.add(clazz);
            }
        }
    }
}
