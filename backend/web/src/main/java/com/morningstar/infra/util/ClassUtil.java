package com.morningstar.infra.util;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

@Slf4j
public class ClassUtil {
    private static final String ROOT_CLASS_FILE_NAME = "Root.class";

    public static List<Class<?>> loadClassesByPackageName(String packageName) {
        String packagePath = packageName.replace('.', '/');

        // NOTE: 下面一系列繁琐的操作都是为了解决自测中会先查找到test-classes而不是classes下的字节码文件

        // 将路径转换为URL
        URL rootClassUrl = Thread.currentThread().getContextClassLoader().getResource(packagePath + "/" + ROOT_CLASS_FILE_NAME);
        if (rootClassUrl == null) {
            throw new IllegalStateException(String.format("%s不存在，或其路径下没有Root类", packageName));
        }

        List<String> classNameList;
        if (rootClassUrl.getProtocol().equals("file")) {
            try {
                // 根据root文件找到主classpath上的路径
                File directory = new File(rootClassUrl.toURI()).getParentFile();
                // 遍历目录，找到所有的字节码名
                classNameList = Arrays
                        .stream(Objects.requireNonNull(directory.listFiles((dir, name) -> name.endsWith(".class"))))
                        .map((file) -> packageName + '.' + file.getName().replace(".class", ""))
                        .toList();
            } catch (URISyntaxException e) {
                throw new IllegalStateException("无法解析类路径文件: " + rootClassUrl, e);
            }
        } else {
            classNameList = new ArrayList<>();

            String jarPath = rootClassUrl.getPath().substring("file://".length(), rootClassUrl.getPath().indexOf("!"));

            try (JarFile jarFile = new JarFile(jarPath)) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String entryName = entry.getName();

                    if (entryName.contains(packagePath) && entryName.endsWith(".class")) {
                        String shortClassName = entryName.substring(("BOOT-INF/classes/" + packagePath).length() + 1, entryName.length() - ".class".length());
                        classNameList.add(packageName + '.' + shortClassName);
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException("无法解析类路径资源: " + jarPath, e);
            }
        }

        // 读取字节码名为Class<?>
        return classNameList.stream()
                .map(className -> {
                    try {
                        return Class.forName(className);
                    } catch (ClassNotFoundException e) {
                        throw new IllegalStateException("无法加载类: " + className, e);
                    }
                })
                .collect(Collectors.toList());
    }

    public static <T> Map<Class<? extends T>, T> loadInstancesByPackageName(Class<T> parentClass, String packageName) {
        List<Class<?>> classes = loadClassesByPackageName(packageName);
        Map<Class<? extends T>, T> instances = new HashMap<>();
        for (Class<?> clazz : classes) {
            // 检查是否是指定父类的子类
            if (parentClass.isAssignableFrom(clazz)) {
                // 安全向下转型 asSubclass 替代裸强转
                Class<? extends T> subClazz = clazz.asSubclass(parentClass);
                // 创建类的实例【如果没有空参构造会报错】
                T instance;
                try {
                    instance = subClazz.getDeclaredConstructor().newInstance();
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                         NoSuchMethodException e) {
                    throw new IllegalStateException("无法通过无参构造创建类的实例: " + subClazz.getName(), e);
                }
                // 将实例添加到Map中
                instances.put(subClazz, instance);
            }
        }
        return instances;
    }
}