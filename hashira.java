import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class hashira {

    public static void main(String[] args) {
        // Process both test cases
        processFile("test_case1.json", "Test Case 1");
        processFile("test_case2.json", "Test Case 2");
    }

    private static void processFile(String fileName, String label) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(fileName)));
            content = content.replaceAll("\\s+", ""); // remove whitespace

            // Extract n and k
            int n = getIntValue(content, "\"n\":");
            int k = getIntValue(content, "\"k\":");

            // Decode roots
            List<BigInteger> roots = new ArrayList<>();
            for (int i = 1; i <= n; i++) {
                String key = "\"" + i + "\":";
                if (content.contains(key)) {
                    int base = getIntValue(content, key + "{\"base\":\"", "\"");
                    String value = getStringValue(content, "\"value\":\"", "\"", content.indexOf(key));
                    BigInteger root = new BigInteger(value, base);
                    roots.add(root);
                }
            }

            // Take first k roots
            List<BigInteger> selectedRoots = roots.subList(0, k);

            // Compute constant term = (-1)^k * product of roots
            BigInteger constant = BigInteger.ONE;
            for (BigInteger r : selectedRoots) {
                constant = constant.multiply(r);
            }
            if (k % 2 != 0) {
                constant = constant.negate();
            }

            // Print results
            System.out.println("\n" + label + ":");
            System.out.println("Constant term (c): " + constant);

        } catch (IOException e) {
            System.out.println("Error reading file: " + fileName);
        }
    }

    // Extract integer value after a key
    private static int getIntValue(String content, String key) {
        int start = content.indexOf(key) + key.length();
        StringBuilder sb = new StringBuilder();
        while (start < content.length() && Character.isDigit(content.charAt(start))) {
            sb.append(content.charAt(start));
            start++;
        }
        return Integer.parseInt(sb.toString());
    }

    // Extract integer where value ends with a symbol (for base)
    private static int getIntValue(String content, String key, String endSymbol) {
        int start = content.indexOf(key) + key.length();
        int end = content.indexOf(endSymbol, start);
        return Integer.parseInt(content.substring(start, end));
    }

    // Extract string value (for "value")
    private static String getStringValue(String content, String startKey, String endKey, int fromIndex) {
        int start = content.indexOf(startKey, fromIndex) + startKey.length();
        int end = content.indexOf(endKey, start);
        return content.substring(start, end);
    }
}
