import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello and welcome to AOC 2026!");

//        day1();
//        day2();
        day3();
    }

    /**
     * answers: 261880080, 80366627
     */
    private static void day1() {
        System.out.println("--- Day 1 ---");

        List<String> lines = readFile("./input/d1.txt");
//        lines.forEach(System.out::println);

        HashMap<String, Integer> map = histogram(lines);

        LinkedHashMap<String, Integer> linkedMap = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        System.out.println(linkedMap);

        ArrayList<String> list = new ArrayList<>(linkedMap.keySet());
//        System.out.println(list);
        System.out.println(parse(list.get(0)) * parse(list.get(1)) * parse(list.get(2)));
        int length = list.size();
        System.out.println(parse(list.get(length - 1)) * parse(list.get(length - 2)) * parse(list.get(length - 3)));
    }

    /**
     * Answers: 3411, 5623
     */
    private static void day2() {
        System.out.println("--- Day 2 ---");

        List<String> lines = readFile("./input/d2.txt");

        HashMap<String, Integer> codeMap = new HashMap<>();
        codeMap.put("r", 1);
        codeMap.put("o", 2);
        codeMap.put("dy", 3);
        codeMap.put("g", 4);
        codeMap.put("b", 5);
        codeMap.put("v", 6);

        String[] chars = lines.getFirst().split("");
        int distance = getDistance(chars, codeMap);

        System.out.printf("Distance: %d%n", distance);

        String[] stepOrder = {"r", "v", "b", "g", "dy", "o"};

        HashMap<String, Integer> map = histogram(Arrays.stream(chars).toList());
        System.out.println("hist: " + map);

        String[] orderedChars = reorderSteps(stepOrder, map);
//        System.out.printf("orderedChars: %s%n", Arrays.toString(orderedChars));

        int dist2 = getDistance(orderedChars, codeMap);
        System.out.printf("Distance: %d%n", dist2);
    }

    /**
     * answers: 52?, 1785
     */
    private static void day3() {
        System.out.println("--- Day 3 ---");

        List<String> lines = readFile("./input/d3.txt");
        lines.forEach(System.out::println);

        // for each starting #, find the transform to another # that is to the left and below it
        // check for a # by rotating the transform

        int countOfSquares = 0;

        for (int l = 0; l < lines.size() - 1; l++) {
            String topLine = lines.get(l);

            int pos = topLine.indexOf("#");
            while (pos != -1 && pos < topLine.length() - 1) {
                Point p0 = new Point(pos, l);
//                System.out.printf("Found p0 at %s%n", p0);

                // go down till we find a # in same column or to the left
                for (int d = l + 1; d < lines.size(); d++) {
                    String btmLine = lines.get(d);
                    Point p1 = new Point(btmLine.indexOf("#"), d);

                    while (p1.x != -1 && p1.x <= p0.x) {
                        Transform t = new Transform(p1.x - p0.x, p1.y - p0.y);
//                        System.out.printf("t: %s%n", t);
                        if (checkTransform(lines, p0, t)) {
                            Transform tr1 = rotateTransform(t);
                            if (checkTransform(lines, p1, tr1)) {
                                Point p2 = p1.transform(tr1);
                                Transform tr2 = rotateTransform(tr1);
                                if (checkTransform(lines, p2, tr2)) {
                                    countOfSquares++;
                                }
                            }
                        }
                        p1 = new Point(btmLine.indexOf("#", p1.x + 1), d);
                    }
                }

                pos = topLine.indexOf("#", pos + 1);
            }
        }
        System.out.println("countOfSquares: " + countOfSquares);
    }

    private record Transform(int dx, int dy) {
    }

    private record Point(int x, int y) {
        Point transform(Transform t) {
            return new Point(x + t.dx, y + t.dy);
        }
    }

    private static Transform rotateTransform(Transform t) {
        return new Transform(t.dy, -t.dx);
    }

    private static boolean checkTransform(List<String> lines, Point p, Transform t) {
        Point toTest = p.transform(t);
        boolean result = toTest.x >= 0
                && toTest.x < lines.getFirst().length()
                && toTest.y >= 0
                && toTest.y < lines.size()
                && lines.get(toTest.y).charAt(toTest.x) == '#';
//        System.out.printf("checkTransform: %s = %s %n", toTest, result);
        return result;
    }

    private static int getDistance(String[] chars, HashMap<String, Integer> m) {
        int sum = 0;
        int pos = 1;
        List<Integer> ints = Arrays.stream(chars).map(m::get).toList();
        System.out.println("ints: " + ints);

        for (int i : ints) {
//            System.out.printf("i:%d, pos:%d%n", i, pos);
            int dist;
            if (i > pos) {
                dist = i - pos;
            } else if (i == pos) {
                dist = 6;
            } else { // p < pos
                dist = (6 - pos) + i;
            }
            sum += dist;
//            System.out.printf("dist: %d, newPos: %d, sum: %d%n", dist, i, sum);
            pos = i;
        }
        return sum;
    }

    private static String[] reorderSteps(String[] stepOrder, HashMap<String, Integer> map) {
        List<String> result = new ArrayList<>();

        for (String step : stepOrder) {
            if (map.containsKey(step)) {
                String[] buf = new String[map.get(step)];
                Arrays.fill(buf, step);
                result.addAll(Arrays.asList(buf));
//                System.out.println(Arrays.toString(buf));
            }
        }

        return result.toArray(String[]::new);
    }

    private static HashMap<String, Integer> histogram(List<String> lines) {
        HashMap<String, Integer> map = new HashMap<>();
        lines.forEach(line -> {
            if (map.containsKey(line)) {
                map.put(line, map.get(line) + 1);
            } else {
                map.put(line, 1);
            }
        });
        return map;
    }

    private static Integer parse(String s) {
        return Integer.parseInt(s);
    }

    private static List<String> readFile(String fileName) {
        try {
            return Files.readAllLines(Path.of(fileName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}