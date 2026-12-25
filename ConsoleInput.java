package checkers.controller;

import java.io.PrintStream;
import java.util.Scanner;

/** Консольный источник ввода — реализация интерфейса InputSource. */
public class ConsoleInput implements InputSource {

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleInput() {
        this(System.in, System.out);
    }

    public ConsoleInput(java.io.InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    @Override
    public String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    public void printPrompt(String prompt) {
        out.print(prompt + " ");
        out.flush();
    }
}
