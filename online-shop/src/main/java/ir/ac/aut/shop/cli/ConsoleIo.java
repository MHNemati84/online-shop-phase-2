package ir.ac.aut.shop.cli;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * لایه تعامل با کاربر از طریق ترمینال؛ دریافت ورودی و نمایش خروجی.
 */
public class ConsoleIo {

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleIo() {
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        this.out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    }

    public String readLine(String prompt) {
        printLine(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("پایان ورودی ترمینال");
        }
        return scanner.nextLine().trim();
    }

    /**
     * EFFECTS: ورودی غیرخالی کاربر را دریافت می‌کند تا زمانی که مقدار معتبر وارد شود.
     */
    public String readNonEmptyLine(String prompt) {
        String input = readLine(prompt);
        while (input.isBlank()) {
            printError("مقدار واردشده نمی‌تواند خالی باشد؛ دوباره تلاش کنید.");
            input = readLine(prompt);
        }
        return input;
    }

    /**
     * EFFECTS: عدد صحیح کاربر را دریافت می‌کند تا زمانی که عدد معتبر وارد شود.
     */
    public int readInt(String prompt) {
        String input = readNonEmptyLine(prompt);
        while (!isInteger(input)) {
            printError("عدد واردشده معتبر نیست؛ دوباره تلاش کنید.");
            input = readNonEmptyLine(prompt);
        }
        return Integer.parseInt(input);
    }

    public int readPositiveInt(String prompt) {
        int value = readInt(prompt);
        while (value <= 0) {
            printError("عدد باید مثبت باشد؛ دوباره تلاش کنید.");
            value = readInt(prompt);
        }
        return value;
    }

    /**
     * EFFECTS: پاسخ بله/خیر کاربر را به صورت منطقی برمی‌گرداند.
     */
    public boolean confirm(String question) {
        String input = readNonEmptyLine(question + " (بله/خیر)");
        while (!isYes(input) && !isNo(input)) {
            printError("پاسخ باید «بله» یا «خیر» باشد؛ دوباره تلاش کنید.");
            input = readNonEmptyLine(question + " (بله/خیر)");
        }
        return isYes(input);
    }

    public void printLine(String text) {
        out.println(text);
    }

    public void printError(String message) {
        out.println("خطا: " + message);
    }

    public void printSeparator() {
        out.println("------------------------------------------------------------");
    }

    private boolean isInteger(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private boolean isYes(String input) {
        return input.equals("بله") || input.equalsIgnoreCase("y")
                || input.equalsIgnoreCase("yes") || input.equals("۱") || input.equals("1");
    }

    private boolean isNo(String input) {
        return input.equals("خیر") || input.equalsIgnoreCase("n")
                || input.equalsIgnoreCase("no") || input.equals("۰") || input.equals("0");
    }
}
