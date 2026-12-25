package checkers.ai;

import checkers.model.Board;
import checkers.model.Move;

/**
 * АБСТРАКЦИЯ «игрок» (интерфейс — инверсия зависимостей):
 * игровой цикл Game оперирует списком List<Player> и не знает,
 * человек это, компьютер или случайный бот.
 */
public interface Player {

    /** Выбрать ход для текущей очереди данной доски. null — пас/сдача. */
    Move chooseMove(Board board);

    /** Отображаемое имя участника. */
    String getName();
}
