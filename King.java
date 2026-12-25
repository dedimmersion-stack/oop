package checkers.model;

import java.util.ArrayList;
import java.util.List;

/**
 * КОНКРЕТНЫЙ КЛАСС «дамка» (второй наследник Piece — полиморфизм:
 * тот же интерфейс, другая реализация правил).
 * Правила: ход и бой на любое число клеток по любой из 4 диагоналей.
 */
public class King extends Piece {

    private static final List<int[]> ALL_DIAGS =
            List.of(new int[]{-1, -1}, new int[]{-1, 1}, new int[]{1, -1}, new int[]{1, 1});

    public King(Color color) {
        super(color);
    }

    @Override
    public boolean isKing() {
        return true;
    }

    @Override
    public List<int[]> movementDirections() {
        return ALL_DIAGS;
    }

    @Override
    public List<Move> movesFrom(Board board, int fromRow, int fromCol) {
        List<Move> out = new ArrayList<>();
        for (int[] d : ALL_DIAGS) {
            int nr = fromRow + d[0], nc = fromCol + d[1];
            while (board.inside(nr, nc) && board.pieceAt(nr, nc) == null) {
                out.add(Move.simple(fromRow, fromCol, nr, nc));
                nr += d[0];
                nc += d[1];
            }
        }
        return out;
    }

    @Override
    public List<Move> capturesFrom(Board board, int fromRow, int fromCol) {
        List<Move> out = new ArrayList<>();
        for (int[] d : ALL_DIAGS) {
            // Идём по лучу до первой занятой клетки.
            int i = 1;
            while (board.inside(fromRow + d[0] * i, fromCol + d[1] * i)
                    && board.pieceAt(fromRow + d[0] * i, fromCol + d[1] * i) == null) {
                i++;
            }
            int vr = fromRow + d[0] * i, vc = fromCol + d[1] * i;
            if (!board.inside(vr, vc)) continue;
            Piece victim = board.pieceAt(vr, vc);
            if (victim.getColor() == color) continue;
            // «Вылет» за битуемую — на любую свободную клетку луча.
            int j = i + 1;
            while (board.inside(fromRow + d[0] * j, fromCol + d[1] * j)
                    && board.pieceAt(fromRow + d[0] * j, fromCol + d[1] * j) == null) {
                out.add(Move.capture(fromRow, fromCol,
                        fromRow + d[0] * j, fromCol + d[1] * j, vr, vc));
                j++;
            }
        }
        return out;
    }

    /** Дамка остаётся дамкой (паттерн «пустая операция» вместо if в вызывающем коде). */
    @Override
    public Piece promoted() {
        return this;
    }

    @Override
    public char symbol() {
        return color == Color.WHITE ? 'D' : 'K';
    }
}
