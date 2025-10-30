package passwordgen;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class PasswordGenerator {
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%&*()-_=+[]{};:,.<>?";

    private final SecureRandom random = new SecureRandom();

    public enum Strength {
        VERY_WEAK, WEAK, MEDIUM, STRONG, VERY_STRONG
    }

    public String generate(int length, boolean useLower, boolean useUpper, boolean useDigits, boolean useSymbols) {
        if (length <= 0) return "";

        StringBuilder pool = new StringBuilder();
        if (useLower) pool.append(LOWER);
        if (useUpper) pool.append(UPPER);
        if (useDigits) pool.append(DIGITS);
        if (useSymbols) pool.append(SYMBOLS);

        if (pool.length() == 0) {
            // If no character sets chosen, default to all
            pool.append(LOWER).append(UPPER).append(DIGITS);
        }

        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int idx = random.nextInt(pool.length());
            password.append(pool.charAt(idx));
        }

        // Ensure at least one of each selected type is present when length allows
        List<Character> required = new ArrayList<>();
        if (useLower && length > 0) required.add(LOWER.charAt(random.nextInt(LOWER.length())));
        if (useUpper && length > 0) required.add(UPPER.charAt(random.nextInt(UPPER.length())));
        if (useDigits && length > 0) required.add(DIGITS.charAt(random.nextInt(DIGITS.length())));
        if (useSymbols && length > 0) required.add(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));

        // Replace the first(required.size()) characters with required ones to guarantee inclusion
        for (int i = 0; i < required.size() && i < password.length(); i++) {
            password.setCharAt(i, required.get(i));
        }

        return password.toString();
    }

    public Strength assessStrength(String password) {
        if (password == null || password.isEmpty()) return Strength.VERY_WEAK;
        int length = password.length();
        int score = 0;
        if (length >= 8) score++;
        if (length >= 12) score++;

        boolean hasLower = false, hasUpper = false, hasDigit = false, hasSymbol = false;
        for (char c : password.toCharArray()) {
            if (LOWER.indexOf(c) >= 0) hasLower = true;
            else if (UPPER.indexOf(c) >= 0) hasUpper = true;
            else if (DIGITS.indexOf(c) >= 0) hasDigit = true;
            else hasSymbol = true;
        }
        int types = 0;
        if (hasLower) types++;
        if (hasUpper) types++;
        if (hasDigit) types++;
        if (hasSymbol) types++;

        score += Math.max(0, types - 1);

        if (score <= 0) return Strength.VERY_WEAK;
        if (score == 1) return Strength.WEAK;
        if (score == 2) return Strength.MEDIUM;
        if (score == 3) return Strength.STRONG;
        return Strength.VERY_STRONG;
    }
}

