import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or

// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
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
        codeMap.put("y", 3);
        codeMap.put("g", 4);
        codeMap.put("b", 5);
        codeMap.put("v", 6);

        String[] chars = lines.getFirst().split("");
        int distance = getDistance(chars, codeMap);

        System.out.printf("Distance: %d%n", distance);

        String[] stepOrder = {"r", "v", "b", "g", "y", "o"};

        HashMap<String, Integer> map = histogram(Arrays.stream(chars).toList());
        System.out.println("hist: " + map);

        String[] orderedChars = reorderSteps(stepOrder, map);
//        System.out.printf("orderedChars: %s%n", Arrays.toString(orderedChars));

        int dist2 = getDistance(orderedChars, codeMap);
        System.out.printf("Distance: %d%n", dist2);
    }

    /**
     * answers:
     */
    private static void day3() {
        System.out.println("--- Day 1 ---");

        List<String> lines = readFile("./input/d3.txt");
        lines.forEach(System.out::println);

        // for each #, it could be a top left
        //   go down till find a #, could be btm left
        //     store the number we went down as H
        //   go right by H, check for a #, could be btm right
        //   go up H and check for #

        int countOfSquares = 0;

        for (int l = 0; l < lines.size() - 1; l++) {
            String topLine = lines.get(l);

            int pos = topLine.indexOf("#");
            while (pos != -1 && pos < topLine.length() - 1) {
//                System.out.printf("Found top left at l:%d, p:%d%n", l, pos);

                // go down till we find a #
                for (int d = l + 1; d < lines.size(); d++) {
                    String btmLine = lines.get(d);
                    if (btmLine.charAt(pos) == '#') {
                        int sideLength = d - l;
//                        System.out.printf("Found btm left at l:%d, p:%d%n", d, pos);
                        if ((pos + sideLength) < btmLine.length() && btmLine.charAt(pos + sideLength) == '#') {
//                            System.out.printf("Found btm right at l:%d, p:%d%n", d, pos + sideLength);
                            if (topLine.charAt(pos + sideLength) == '#') {
//                                System.out.printf("Found top right at l:%d, p:%d%n", l, pos + sideLength);
                                countOfSquares++;
                            }
                        }
                    }
                }

                pos = topLine.indexOf("#", pos + 1);
            }
        }
        System.out.println("countOfSquares: " + countOfSquares);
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