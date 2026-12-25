package checkers.controller;

import java.util.Scanner;

/**
 * АБСТРАКЦИЯ источника пользовательского ввода (интерфейс + инверсия
 * зависимостей): HumanPlayer не знает, откуда приходит строка — из консоли,
 * из тестовой «заглушки» или из сетевого потока.
 */
public interface InputSource {

    /** Следующая строка ввода (или null, если ввод исчерпан). */
    String readLine();
}
