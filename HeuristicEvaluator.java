package checkers.ai;

import checkers.rules.PositionEvaluator;
import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Piece;

/**
 * РЕАЛИЗАЦИЯ Стратегии оценки: материал + продвижение + центр.
 * Значения подобраны так, чтобы дамка стоила заметно дороже простой шашки.
 */
public class HeuristicEvaluator implements PositionEvaluator {

    private static final int MAN_VALUE = 12;
    private static final int KING_VALUE = 32;

    @Override
    public int evaluate(Board board, Color color) {
        final int[] score = {0};
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Piece p = board.pieceAt(r, c);
                if (p == null) continue;
                int v = p.isKing() ? KING_VALUE : MAN_VALUE;
                if (!p.isKing()) {
                    // Поощрение продвижения простых шашек к полю превращения.
                    int advance = (p.getColor() == Color.WHITE) ? (Board.SIZE - 1 - r) : r;
                    v += advance;
                }
                if (c >= 2 && c <= 5 && r >= 2 && r <= 5) v += 1; // центр чуть ценнее
                score[0] += (p.getColor() == color) ? v : -v;
            }
        }
        return score[0];
    }
}
