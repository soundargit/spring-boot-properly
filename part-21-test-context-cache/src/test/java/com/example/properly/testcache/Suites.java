package com.example.properly.testcache;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Starts SuiteRunner in a fresh JVM, so every suite begins with an empty context cache. */
final class Suites {

    static List<String> run(String suitePackage) throws Exception {
        Process p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), SuiteRunner.class.getName(),
                "com.example.properly.testcache.suites." + suitePackage)
                .redirectErrorStream(true).start();
        List<String> lines = new ArrayList<>();
        String lastStats = null;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.startsWith("=== ")) lines.add(line);
                if (line.contains("cache statistics")) lastStats = line.replaceAll(".*(Spring test ApplicationContext)", "$1").replaceAll("DefaultContextCache@[0-9a-f]+", "DefaultContextCache");
            }
        }
        if (lastStats != null) lines.add("=== last cache log line: " + lastStats);
        p.waitFor();
        lines.forEach(System.out::println);
        return lines;
    }

    static String summary(List<String> lines) {
        return lines.stream().filter(l -> l.startsWith("=== suite ")).findFirst().orElseThrow();
    }

    static int contextsStarted(List<String> lines) {
        String s = summary(lines);
        return Integer.parseInt(s.replaceAll(".*failed; (\\d+) context\\(s\\) started.*", "$1"));
    }

    static int failed(List<String> lines) {
        String s = summary(lines);
        return Integer.parseInt(s.replaceAll(".*tests, (\\d+) failed.*", "$1"));
    }
}
