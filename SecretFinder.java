import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

public class SecretFinder {
    static class Point {
        BigInteger x;
        BigInteger y;
        Point(BigInteger x, BigInteger y) {
            this.x = x; this.y = y;
        }
    }

    public static void main(String[] args) {
        try {
            String jsonText = new String(Files.readAllBytes(Paths.get("input.json")), "UTF-8");
            JsonObject root = JsonParser.parseString(jsonText).getAsJsonObject();

            // Read n and k
            JsonObject keys = root.getAsJsonObject("keys");
            int n = keys.get("n").getAsInt();
            int k = keys.get("k").getAsInt();

            // Store decoded points
            List<Point> points = new ArrayList<>();

            // Read first k roots
            for (int idx = 1; idx <= n && points.size() < k; idx++) {
                if (!root.has(String.valueOf(idx))) continue;
                JsonObject obj = root.getAsJsonObject(String.valueOf(idx));
                int base = obj.get("base").getAsInt();
                String value = obj.get("value").getAsString();

                BigInteger x = BigInteger.valueOf(idx);
                BigInteger y = new BigInteger(value, base); // decode using base

                points.add(new Point(x, y));
            }

            if (points.size() < k) {
                System.err.println("Not enough points to interpolate.");
                return;
            }

            // Lagrange interpolation to find f(0)
            BigInteger secret = lagrangeAtZero(points);

            // Output only C value
            System.out.println(secret);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static BigInteger lagrangeAtZero(List<Point> points) {
        BigInteger result = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {
            BigInteger xi = points.get(i).x;
            BigInteger yi = points.get(i).y;

            // Compute Li(0)
            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger xj = points.get(j).x;
                num = num.multiply(xj.negate()); // (0 - xj)
                den = den.multiply(xi.subtract(xj)); // (xi - xj)
            }

            // yi * num/den
            BigInteger term = yi.multiply(num).divide(den);
            result = result.add(term);
        }

        return result;
    }
}
