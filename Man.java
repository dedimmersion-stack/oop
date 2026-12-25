package checkers.model;

import java.util.ArrayList;
import java.util.List;

/**
 * КОНКРЕТНЫЙ КЛАСС «простая шашка» (наследник Piece).
 * Правила: ход вперёд на 1 клетку, бить может вперёд и назад (русские шашки).
 */
public class Man extends Piece {

    /** Направления простых ходов — только вперёд. */
    private static final List<int[]> FORWARD =
            List.of(new int[]{-1, -1}, new int[]{-1, 1});

    /** Направления взятия — все 4 диагонали. */
    private static final List<int[]> ALL_DIAGS =
            List.of(new int[]{-1, -1}, new int[]{-1, 1}, new int[]{1, -1}, new int[]{1, 1});

    public Man(Color color) {
        super(color);
    }

    /** Вперёд для белых — к row 0, для чёрных — к row 7. */
    private int forwardStep() {
        return color == Color.WHITE ? -1 : 1;
    }

    @Override
    public boolean isKing() {
        return false;
    }

    @Override
    public List<int[]> movementDirections() {
        return FORWARD;
    }

    @Override
    public List<Move> movesFrom(Board board, int fromRow, int fromCol) {
        List<Move> out = new ArrayList<>();
        for (int dc : new int[]{-1, 1}) {
            int nr = fromRow + forwardStep(), nc = fromCol + dc;
            if (board.inside(nr, nc) && board.pieceAt(nr, nc) == null) {
                out.add(Move.simple(fromRow, fromCol, nr, nc));
            }
        }
        return out;
    }

    @Override
    public List<Move> capturesFrom(Board board, int fromRow, int fromCol) {
        List<Move> out = new ArrayList<>();
        for (int[] d : ALL_DIAGS) {
            int vr = fromRow + d[0], vc = fromCol + d[1];   // клетка побиваемой
            int lr = fromRow + 2 * d[0], lc = fromCol + 2 * d[1]; // место приземления
            if (!board.inside(lr, lc)) continue;
            Piece victim = board.pieceAt(vr, vc);
            if (victim == null || victim.getColor() == color) continue;
            if (board.pieceAt(lr, lc) != null) continue;
            out.add(Move.capture(fromRow, fromCol, lr, lc, vr, vc));
        }
        return out;
    }

    /** ПРЕВРАЩЕНИЕ: простой объект порождает объект-потомок другого класса. */
    @Override
    public Piece promoted() {
        return new King(color);
    }

    @Override
    public char symbol() {
        return color == Color.WHITE ? 'W' : 'B';
    }
}
