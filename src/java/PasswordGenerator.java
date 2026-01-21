 import java.security.SecureRandom;

    public class PasswordGenerator {

        // Set of characters to be included in the password
        static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
        static final String DIGITS = "0123456789";
        static final String SPECIAL = "@#$%!&*?";
        static final String ALL = UPPER + LOWER + DIGITS + SPECIAL;

        static SecureRandom random = new SecureRandom();

        public static String generatePassword(int length) {
            StringBuilder password = new StringBuilder(length);

            // Ensure the password has at least one of each required character type
            password.append(UPPER.charAt(random.nextInt(UPPER.length())));
            password.append(LOWER.charAt(random.nextInt(LOWER.length())));
            password.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
            password.append(SPECIAL.charAt(random.nextInt(SPECIAL.length())));

            // Fill the rest of the password length with random characters
            for (int i = 4; i < length; i++) {
                password.append(ALL.charAt(random.nextInt(ALL.length())));
            }

            // Shuffle the characters to avoid predictable positions
            return shuffleString(password.toString());
        }

        private static String shuffleString(String input) {
            char[] characters = input.toCharArray();
            for (int i = characters.length - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                char temp = characters[i];
                characters[i] = characters[j];
                characters[j] = temp;
            }
            return new String(characters);
        }

        public static void main(String[] args) {
            int passwordLength = 8; // You can change this length
            String password = generatePassword(passwordLength);
            System.out.println("Generated Password: " + password);
        }
    }
