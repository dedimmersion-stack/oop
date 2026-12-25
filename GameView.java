package checkers.view;

import checkers.model.Board;
import checkers.model.Move;

/**
 * ИНТЕРФАС представления (абстракция уровня View): игровой цикл общается
 * только с ним. Реализации: консольная (ConsoleView) — по желанию можно
 * добавить Swing/JavaFX, не меняя ни строки в контроллере.
 */
public interface GameView {

    /** Показать доску (опционально подсветкой клетки). */
    void showBoard(Board board, Integer highlightR, Integer highlightC);

    /** Сообщение игроку (подсказка, ошибка, статус). */
    void message(String text);

    /** Зарегистрированный ход исполнителя. */
    void moveMade(String playerName, Move move);

    /** Итог партии. */
    void gameOver(String text);
}
