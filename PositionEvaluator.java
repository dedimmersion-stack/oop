package checkers.rules;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;

/**
 * СТРАТЕГИЯ (паттерн Strategy): оценка позиции вынесена из алгоритма поиска
 * в отдельный объект с единым контрактом. Поменяв реализацию — меняем стиль
 * игры компьютера, не трогая минимакс.
 */
public interface PositionEvaluator {

    /** Оценка с точки зрения цвета color (большее — лучше для него). */
    int evaluate(Board board, Color color);
}
