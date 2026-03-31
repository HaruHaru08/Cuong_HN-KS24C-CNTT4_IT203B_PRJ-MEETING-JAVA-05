package util;

import java.sql.Timestamp;
import java.util.Scanner;
import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String PHONE_REGEX = "^\\d{10,11}$";
    private static final String USERNAME_REGEX = "^[a-zA-Z][a-zA-Z0-9]*$";

    // Nhap chuoi bat buoc
    public static String getNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Loi - phai nhap du lieu");
        }
    }

    // Xac nhan lua chon y/n
    public static boolean getConfirmation(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y")) return true;
            if (input.equals("n")) return false;
            System.out.println("Loi - Chi duoc nhap y hoac n");
        }
    }

    // Nhap mat khau
    public static String getPasswordInput(String prompt) {
        return getNonEmptyString(prompt);
    }

    // Nhap chuoi tuy chon
    public static String getOptionalString(String prompt, String currentValue) {
        System.out.printf("%s [%s]: ", prompt, (currentValue != null ? currentValue : ""));
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    // Nhap so nguyen tuy chon
    public static int getOptionalInt(String prompt, int currentValue, int min, int max) {
        while (true) {
            System.out.printf("%s [%d]: ", prompt, currentValue);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return currentValue;
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
                System.out.printf("Loi - gia tri phai tu %d den %d\n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Loi - phai nhap so");
            }
        }
    }

    // Nhap so thuc tuy chon
    public static double getOptionalDouble(String prompt, double currentValue, double min) {
        while (true) {
            System.out.printf("%s [%.2f]: ", prompt, currentValue);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return currentValue;
            try {
                double value = Double.parseDouble(input);
                if (value >= min) return value;
                System.out.println("Loi - phai nhap so duong");
            } catch (NumberFormatException e) {
                System.out.println("Loi - phai nhap so");
            }
        }
    }

    // Nhap email tuy chon
    public static String getOptionalValidEmail(String prompt, String currentValue) {
        while (true) {
            String input = getOptionalString(prompt, currentValue);
            if (input.equals(currentValue)) return input;
            if (Pattern.matches(EMAIL_REGEX, input)) return input;
            System.out.println("Loi - Dinh dang email khong hop le");
        }
    }

    // Nhap so dien thoai tuy chon
    public static String getOptionalValidPhone(String prompt, String currentValue) {
        while (true) {
            String input = getOptionalString(prompt, currentValue);
            if (input.equals(currentValue)) return input;
            if (Pattern.matches(PHONE_REGEX, input)) return input;
            System.out.println("Loi - So dien thoai phai la 10-11 chu so");
        }
    }

    // Nhap so nguyen bat buoc
    public static int getSafeInt(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Loi - phai nhap du lieu");
                    continue;
                }
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
                System.out.println("Loi - gia tri khong hop le");
            } catch (NumberFormatException e) {
                System.out.println("Loi - phai nhap so");
            }
        }
    }

    // Nhap so thuc bat buoc
    public static double getSafeDouble(String prompt, double min) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Loi - phai nhap du lieu");
                    continue;
                }
                double value = Double.parseDouble(input);
                if (value >= min) return value;
                System.out.println("Loi - phai nhap so duong");
            } catch (NumberFormatException e) {
                System.out.println("Loi - phai nhap so");
            }
        }
    }

    // Nhap username hop le
    public static String getValidUsername(String prompt) {
        while (true) {
            String input = getNonEmptyString(prompt);
            if (Pattern.matches(USERNAME_REGEX, input)) return input;
            System.out.println("Loi - ten dang nhap phai bat dau bang chu cai");
        }
    }

    // Nhap email hop le
    public static String getValidEmail(String prompt) {
        while (true) {
            String email = getNonEmptyString(prompt);
            if (Pattern.matches(EMAIL_REGEX, email)) return email;
            System.out.println("Loi - Dinh dang email khong hop le");
        }
    }

    // Nhap so dien thoai hop le
    public static String getValidPhone(String prompt) {
        while (true) {
            String phone = getNonEmptyString(prompt);
            if (Pattern.matches(PHONE_REGEX, phone)) return phone;
            System.out.println("Loi - So dien thoai phai la 10-11 chu so");
        }
    }

    // Nhap thoi gian hop le
    public static Timestamp getValidTimestamp(String prompt) {
        while (true) {
            try {
                return Timestamp.valueOf(getNonEmptyString(prompt));
            } catch (IllegalArgumentException e) {
                System.out.println("Loi - Dinh dang ngay gio sai (yyyy-mm-dd hh:mm:ss)");
            }
        }
    }

    // Nhap thoi gian trong tuong lai
    public static Timestamp getFutureTimestamp(String prompt) {
        while (true) {
            try {
                Timestamp ts = Timestamp.valueOf(getNonEmptyString(prompt));
                if (ts.after(new Timestamp(System.currentTimeMillis()))) return ts;
                System.out.println("Loi - Thoi gian phai lon hon thoi gian thuc te hien tai");
            } catch (IllegalArgumentException e) {
                System.out.println("Loi - Dinh dang ngay gio sai (yyyy-mm-dd hh:mm:ss)");
            }
        }
    }
}

