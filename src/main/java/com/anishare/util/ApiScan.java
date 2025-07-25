package com.anishare.util;

import java.util.List;

public class ApiScan {
    public static List<Class<?>> getClasses(String packageName) throws Exception {
        String path = packageName.replace('.', '/');
        java.net.URL url = Thread.currentThread().getContextClassLoader().getResource(path);
        java.io.File dir = new java.io.File(url.getFile());
        List<Class<?>> classes = new java.util.ArrayList<>();
        for (String file : dir.list()) {
            if (file.endsWith(".class")) {
                String className = packageName + '.' + file.substring(0, file.length() - 6);
                classes.add(Class.forName(className));
            }
        }
        return classes;
    }

}
