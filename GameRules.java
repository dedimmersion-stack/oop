package checkers.rules;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;

import java.util.List;

/**
 * ИНТЕРФАС «правила игры» (абстракция + инверсия зависимостей):
 * клиентский код (Game, ИИ, view) зависит от этой абстракции,
 * а не от конкретной реализации. Реализацию можно заменить
 * (например, на международные шашки 10x10) без изменения остальных классов.
 */
public interface GameRules {

    /** Все легальные ходы стороны в текущей позиции (с учётом обязательности боя). */
    List<Move> legalMoves(Board board, Color color);

    /** Ходы одной конкретной шашки. */
    List<Move> movesFor(Board board, int row, int col);

    /**
     * Применяет ход к доске (мутирует её).
     * @return true, если ход легален и применён.
     */
    boolean apply(Board board, Move move);

    /** null — игра идёт; иначе цвет победителя. */
    Color getWinner(Board board);
}
