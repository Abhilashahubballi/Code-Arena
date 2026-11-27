package com.codearena.judge;

import java.util.LinkedHashMap;
import java.util.Map;

/** Supported languages -> Judge0 CE language ids (v1.13.x). Java must declare `public class Main`. */
public final class Languages {
    public record Lang(String key, String label, int judge0Id) {}
    private static final Map<String, Lang> ALL = new LinkedHashMap<>();
    static {
        add("python", "Python 3", 71);
        add("cpp", "C++ (GCC)", 54);
        add("java", "Java (class Main)", 62);
        add("c", "C (GCC)", 50);
        add("javascript", "JavaScript (Node)", 63);
        add("go", "Go", 60);
    }
    private static void add(String k, String l, int id) { ALL.put(k, new Lang(k, l, id)); }
    public static Lang get(String key) { return key == null ? null : ALL.get(key); }
    public static Iterable<Lang> all() { return ALL.values(); }
    private Languages() {}
}
