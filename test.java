import java.util.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

class Point {
    int x;
    BigInteger y;

    Point(int x, BigInteger y) {
        this.x = x;
        this.y = y;
    }
}

public class test {

    // Convert number from given base to decimal using BigInteger
    public static BigInteger convertFromBase(String value, int base) {
        if (value == null) return BigInteger.ZERO;
        String s = value.trim();
        if (s.isEmpty()) return BigInteger.ZERO;

        boolean negative = false;
        if (s.charAt(0) == '+' || s.charAt(0) == '-') {
            negative = s.charAt(0) == '-';
            s = s.substring(1);
            if (s.isEmpty()) return BigInteger.ZERO;
        }

        BigInteger result = BigInteger.ZERO;
        BigInteger b = BigInteger.valueOf(base);

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int digitValue;
            if (Character.isDigit(c)) {
                digitValue = c - '0';
            } else if (Character.isLetter(c)) {
                digitValue = Character.toLowerCase(c) - 'a' + 10;
            } else {
                throw new IllegalArgumentException("Invalid character '" + c + "' in value: " + value);
            }
            if (digitValue >= base || digitValue < 0) {
                throw new IllegalArgumentException("Digit '" + c + "' out of range for base " + base + " in value: " + value);
            }
            result = result.multiply(b).add(BigInteger.valueOf(digitValue));
        }

        return negative ? result.negate() : result;
    }

    // Lagrange interpolation to find the secret (value at x=0)
    // Uses BigDecimal with specified precision to reduce rounding issues for large integers.
    public static BigDecimal lagrangeInterpolation(List<Point> points, MathContext mc) {
        if (points == null || points.isEmpty()) return BigDecimal.ZERO;
        // Check for duplicate x-values
        Set<Integer> xs = new HashSet<>();
        for (Point p : points) {
            if (!xs.add(p.x)) {
                throw new IllegalArgumentException("Duplicate x-coordinate found: " + p.x);
            }
        }

        BigDecimal result = BigDecimal.ZERO;
        int n = points.size();

        for (int i = 0; i < n; i++) {
            int xi = points.get(i).x;
            BigDecimal yi = new BigDecimal(points.get(i).y);
            BigDecimal li = yi;

            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                int xj = points.get(j).x;
                BigDecimal numerator = BigDecimal.valueOf(-xj);
                BigDecimal denominator = BigDecimal.valueOf(xi - xj);
                // denominator should not be zero due to duplicate check
                li = li.multiply(numerator.divide(denominator, mc), mc);
            }
            result = result.add(li, mc);
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println("Sushant Secret Sharing Implementation");
        System.out.println("=====================================");

        // Test Case 1
        System.out.println("\n--- Test Case 1 ---");

        List<Point> points1 = new ArrayList<>();

        try {
            // Convert each point from its base to decimal (BigInteger)
            points1.add(new Point(1, convertFromBase("4", 10)));     // (1, 4)
            points1.add(new Point(2, convertFromBase("111", 2)));    // (2, 7)
            points1.add(new Point(3, convertFromBase("12", 10)));    // (3, 12)
            points1.add(new Point(6, convertFromBase("213", 4)));    // (6, 39)
        } catch (Exception ex) {
            System.err.println("Conversion error: " + ex.getMessage());
            return;
        }

        System.out.println("Converted points:");
        for (Point p : points1) {
            System.out.println("(" + p.x + ", " + p.y + ")");
        }

        // We need k=3 points minimum, use first 3
        List<Point> selectedPoints1 = new ArrayList<>(points1.subList(0, 3));

        System.out.println("\nUsing points for interpolation (k=3):");
        for (Point p : selectedPoints1) {
            System.out.println("(" + p.x + ", " + p.y + ")");
        }

        // Use high precision MathContext to reduce rounding errors
        MathContext mc = new MathContext(80, RoundingMode.HALF_UP);
        BigDecimal secret1 = lagrangeInterpolation(selectedPoints1, mc);
        System.out.println("\nSecret (approx): " + secret1);
        try {
            BigInteger secret1Int = secret1.setScale(0, RoundingMode.HALF_UP).toBigIntegerExact();
            System.out.println("Secret (integer exact): " + secret1Int);
        } catch (ArithmeticException ae) {
            // If not an exact integer within precision, print rounded integer
            System.out.println("Secret (rounded integer): " + secret1.setScale(0, RoundingMode.HALF_UP).toBigInteger());
        }

        // Verify with different combinations of 3 points
        System.out.println("\nVerification with different point combinations:");
        List<Point> combo1 = Arrays.asList(points1.get(0), points1.get(1), points1.get(2));
        System.out.println("Points (1,4), (2,7), (3,12): " + lagrangeInterpolation(combo1, mc));

        List<Point> combo2 = Arrays.asList(points1.get(0), points1.get(1), points1.get(3));
        System.out.println("Points (1,4), (2,7), (6,39): " + lagrangeInterpolation(combo2, mc));

        List<Point> combo3 = Arrays.asList(points1.get(0), points1.get(2), points1.get(3));
        System.out.println("Points (1,4), (3,12), (6,39): " + lagrangeInterpolation(combo3, mc));

        List<Point> combo4 = Arrays.asList(points1.get(1), points1.get(2), points1.get(3));
        System.out.println("Points (2,7), (3,12), (6,39): " + lagrangeInterpolation(combo4, mc));

        System.out.println("\n--- Test Case 2 ---");
        System.out.println("Note: Test Case 2 involves extremely large numbers.");
        System.out.println("The current implementation uses BigInteger and BigDecimal with high precision");
        System.out.println("which is more robust than double, but for exact rational arithmetic use a");
        System.out.println("proper rational/arbitrary-precision fraction library if exactness is required.");

        System.out.println("\nTest Case 2 structure (simplified conversion):");
        System.out.println("Points would be:");
        System.out.println("(1, base6_to_decimal('13444211440455345511'))");
        System.out.println("(2, base15_to_decimal('aed7015a346d635'))");
        System.out.println("(3, base15_to_decimal('6aeeb69631c227c'))");
        System.out.println("... and so on for 10 points total");
        System.out.println("Then use any 7 points (k=7) for Lagrange interpolation.");
    }
}
