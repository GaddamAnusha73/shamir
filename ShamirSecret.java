import java.nio.file.*;
import java.math.BigInteger;
import java.util.*;

public class ShamirSecret {
    public static void main(String[] args) throws Exception {
        // Read JSON file as string
        String content = new String(Files.readAllBytes(Paths.get("testcase.json")));

        // Extract n and k
        int n = extractInt(content, "\"n\":");
        int k = extractInt(content, "\"k\":");

        // Collect points
        List<BigInteger[]> points = new ArrayList<>();

        // Find all objects like "1": { "base": "10", "value": "4" }
        String[] parts = content.split("\\},");
        for (String part : parts) {
            part = part.trim();
            if (part.contains("\"keys\"")) continue;
            if (!part.contains("base")) continue;

            // Extract x (the number before :)
            int quote = part.indexOf("\"");
            int colon = part.indexOf(":");
            if (quote == -1 || colon == -1) continue;
            String xStr = part.substring(quote + 1, colon - 1).replaceAll("\"", "").trim();
            if (xStr.isEmpty()) continue;
            BigInteger x = new BigInteger(xStr);

            int base = extractInt(part, "\"base\":");
            String value = extractString(part, "\"value\":");

            BigInteger y = new BigInteger(value, base);
            points.add(new BigInteger[]{x, y});
        }

        // Use first k points only
        points = points.subList(0, k);

        // Interpolation to find constant term (f(0))
        BigInteger secret = lagrangeInterpolation(points);
        System.out.println(secret);
    }

    // Helper: extract int after a key
    private static int extractInt(String text, String key) {
        int idx = text.indexOf(key);
        if (idx == -1) return 0;
        String num = text.substring(idx + key.length()).split("[,}]")[0].trim();
        num = num.replaceAll("\"", ""); // strip quotes if present
        return Integer.parseInt(num);
    }

    // Helper: extract string after a key
    private static String extractString(String text, String key) {
        int idx = text.indexOf(key);
        if (idx == -1) return "";
        int start = text.indexOf("\"", idx + key.length()) + 1;
        int end = text.indexOf("\"", start);
        return text.substring(start, end);
    }

    // Lagrange interpolation at x=0 using BigInteger fractions
    public static BigInteger lagrangeInterpolation(List<BigInteger[]> pts) {
        BigInteger result = BigInteger.ZERO;
        int k = pts.size();

        for (int i = 0; i < k; i++) {
            BigInteger xi = pts.get(i)[0];
            BigInteger yi = pts.get(i)[1];

            // Use fraction (numerator/denominator)
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = pts.get(j)[0];
                    numerator = numerator.multiply(xj.negate());      // (0 - xj)
                    denominator = denominator.multiply(xi.subtract(xj)); // (xi - xj)
                }
            }

            // yi * numerator/denominator
            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        return result;
    }
}
