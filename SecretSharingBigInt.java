import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.math.BigInteger;
import java.util.*;

class Point {
    int x;
    BigInteger y;

    Point(int x, BigInteger y) {
        this.x = x;
        this.y = y;
    }
}

public class SecretSharingBigInt {

    // Convert number from given base to BigInteger
    public static BigInteger convertFromBase(String value, int base) {
        return new BigInteger(value, base);
    }

    // Lagrange interpolation at x=0 with BigInteger rational arithmetic
    public static BigInteger lagrangeInterpolation(List<Point> points) {
        BigInteger resultNum = BigInteger.ZERO; // numerator
        BigInteger resultDen = BigInteger.ONE;  // denominator

        int n = points.size();

        for (int i = 0; i < n; i++) {
            BigInteger num = points.get(i).y;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < n; j++) {
                if (i != j) {
                    BigInteger xj = BigInteger.valueOf(points.get(j).x);
                    BigInteger xi = BigInteger.valueOf(points.get(i).x);

                    num = num.multiply(xj.negate()); // (0 - xj)
                    den = den.multiply(xi.subtract(xj));
                }
            }

            // accumulate: result += num/den
            resultNum = resultNum.multiply(den).add(num.multiply(resultDen));
            resultDen = resultDen.multiply(den);

            // reduce fraction (optional for efficiency)
            BigInteger gcd = resultNum.gcd(resultDen);
            if (!gcd.equals(BigInteger.ZERO)) {
                resultNum = resultNum.divide(gcd);
                resultDen = resultDen.divide(gcd);
            }
        }

        // final result = numerator / denominator
        return resultNum.divide(resultDen);
    }

    public static void main(String[] args) throws Exception {
        // Load JSON input (replace path with your file path)
        ObjectMapper mapper = new ObjectMapper();

        // Example: first test case JSON file
        JsonNode root = mapper.readTree(new File("testcase1.json"));

        int n = root.get("keys").get("n").asInt();
        int k = root.get("keys").get("k").asInt();

        List<Point> points = new ArrayList<>();

        Iterator<String> fieldNames = root.fieldNames();
        while (fieldNames.hasNext()) {
            String key = fieldNames.next();
            if (key.equals("keys")) continue;

            int x = Integer.parseInt(key);
            int base = root.get(key).get("base").asInt();
            String value = root.get(key).get("value").asText();

            BigInteger y = convertFromBase(value, base);
            points.add(new Point(x, y));
        }

        System.out.println("Total points read: " + points.size());
        for (Point p : points) {
            System.out.println("(" + p.x + ", " + p.y + ")");
        }

        // Pick first k points for interpolation
        List<Point> selectedPoints = points.subList(0, k);

        BigInteger secret = lagrangeInterpolation(selectedPoints);
        System.out.println("\nReconstructed Secret: " + secret);
    }
}
