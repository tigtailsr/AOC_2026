import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello and welcome to AOC 2026!");

        day2();
    }

    private static void day1() {
        List<String> lines = readFile("./input/d1.txt");
        lines.forEach(System.out::println);

        HashMap<String, Integer> map = new HashMap<>();
        lines.forEach(line -> {
            if (map.containsKey(line)) {
                map.put(line, map.get(line) + 1);
            } else {
                map.put(line, 1);
            }
        });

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
        System.out.println(list);
        System.out.println(parse(list.get(0)) * parse(list.get(1)) * parse(list.get(2)));
        int length = list.size();
        System.out.println(parse(list.get(length-1)) * parse(list.get(length-2)) * parse(list.get(length-3)));
    }

    private static void day2() {
        List<String> lines = readFile("./input/d2.txt");

        HashMap<String, Integer> m = new HashMap<>();
        m.put("r", 1);
        m.put("o", 2);
        m.put("y", 3);
        m.put("g", 4);
        m.put("b", 5);
        m.put("v", 6);
        int sum = 0;
        int pos = 1;

        String[] chars = lines.getFirst().split("");
        List<Integer> ints = Arrays.stream(chars).map(m::get).toList();
        System.out.println(ints);

        for (int i:  ints) {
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

        System.out.printf("Distance: %d%n", sum);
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