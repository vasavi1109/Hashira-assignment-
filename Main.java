import java.io.*;
import java.util.*;

public class Main {

    // Convert string number in given base to decimal
    public static long convertToDecimal(String value, int base) {
        return Long.parseLong(value, base);
    }

    // Compute constant c using Lagrange interpolation at x = 0
    public static double computeConstant(Map<Integer, Long> points, int k) {
        List<Integer> xs = new ArrayList<>();
        List<Long> ys = new ArrayList<>();
        int count = 0;

        for (Map.Entry<Integer, Long> entry : points.entrySet()) {
            if (count == k) break; // only first k points
            xs.add(entry.getKey());
            ys.add(entry.getValue());
            count++;
        }

        double c = 0.0;
        for (int i = 0; i < k; i++) {
            double term = ys.get(i);
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    term *= (0.0 - xs.get(j)) / (xs.get(i) - xs.get(j));
                }
            }
            c += term;
        }
        return c;
    }

    public static void main(String[] args) {
        try {
            // Step 1: Read JSON file into a single string
            BufferedReader br = new BufferedReader(new FileReader("input.json"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
            br.close();
            String jsonInput = sb.toString();

            // Step 2: Extract n and k
            int n = Integer.parseInt(jsonInput.replaceAll(".*\"n\": (\\d+).*", "$1"));
            int k = Integer.parseInt(jsonInput.replaceAll(".*\"k\": (\\d+).*", "$1"));

            // Step 3: Extract points (x, y)
            Map<Integer, Long> points = new LinkedHashMap<>();
            String[] parts = jsonInput.split("},");
            for (String part : parts) {
                if (part.contains("\"keys\"")) continue; // skip keys

                String keyMatch = part.replaceAll(".*\"(\\d+)\":.*", "$1");
                if (!keyMatch.matches("\\d+")) continue;
                int x = Integer.parseInt(keyMatch);

                String baseMatch = part.replaceAll(".*\"base\": \"(\\d+)\".*", "$1");
                String valueMatch = part.replaceAll(".*\"value\": \"([^\"]+)\".*", "$1");

                int base = Integer.parseInt(baseMatch);
                long y = convertToDecimal(valueMatch, base);

                points.put(x, y);
            }

            // Step 4: Compute constant c
            double c = computeConstant(points, k);

            // Step 5: Print only c
            System.out.println(Math.round(c));

        } catch (FileNotFoundException e) {
            System.out.println("Error: input.json file not found!");
        } catch (IOException e) {
            System.out.println("Error reading the file.");
        }
    }
}
