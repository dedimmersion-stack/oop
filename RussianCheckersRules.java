package checkers.rules;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * РЕАЛИЗАЦИЯ правил русских шашек (8x8).
 *
 * Правила:
 *  - Простая шашка ходит по диагонали вперёд на одну клетку.
 *  - Бить можно как вперёд, так и назад (на любую из 4 диагоналей).
 *  - Дамка ходит и бьёт на любое число свободных клеток по диагонали.
 *  - Взятие обязательно; цепочка взятий продолжается той же шашкой.
 *  - Превращение в дамку — только если шашка ОСТАНОВИЛАСЬ на последней горизонтали;
 *    но продолжение боя через неё считается уже дамкой.
 *
 * ООП: геометрия прыжков делегирована фигурам (полиморфизм вместо ветвлений
 * «если дамка»); здесь остаётся общая механика: обязательность боя, применение
 * хода, определение победителя.
 */
public class RussianCheckersRules implements GameRules {

    @Override
    public List<Move> movesFor(Board board, int row, int col) {
        Piece p = board.pieceAt(row, col);
        if (p == null || p.getColor() != board.getTurn()) {
            return List.of();
        }
        List<Move> result = new ArrayList<>();
        for (Move m : legalMoves(board, board.getTurn())) {
            if (m.fromRow == row && m.fromCol == col) result.add(m);
        }
        return result;
    }

    @Override
    public List<Move> legalMoves(Board board, Color color) {
        List<Move> captures = new ArrayList<>();

        if (board.isCaptureForced()) {
            // Продолжение цепочки: бить может только зафиксированная шашка.
            int[] f = board.getForcedFrom();
            Piece p = board.pieceAt(f[0], f[1]);
            captures.addAll(effectivePiece(p, f[0]).capturesFrom(board, f[0], f[1]));
            return captures;
        }

        board.forEachPiece(color, (p, r, c) -> {
            captures.addAll(p.capturesFrom(board, r, c));
            return false;
        });
        if (!captures.isEmpty()) return captures; // взятие обязательно

        List<Move> simple = new ArrayList<>();
        board.forEachPiece(color, (p, r, c) -> {
            simple.addAll(p.movesFrom(board, r, c));
            return false;
        });
        return simple;
    }

    /**
     * Фигура «в действующем виде»: простая шашка, стоящая на последней
     * горизонтали, в середине цепочки бьёт уже как дамка.
     * Полиморфный вызов promoted(): Man -> новый King, King -> сам себя.
     */
    private Piece effectivePiece(Piece p, int row) {
        return (!p.isKing() && isPromotionRow(p.getColor(), row)) ? p.promoted() : p;
    }

    @Override
    public boolean apply(Board board, Move move) {
        List<Move> legal = legalMoves(board, board.getTurn());
        Move matched = null;
        for (Move m : legal) {
            if (sameMove(m, move)) {
                matched = m;
                break;
            }
        }
        if (matched == null) return false;

        Piece p = board.pieceAt(matched.fromRow, matched.fromCol);
        boolean continuing = board.isCaptureForced();
        boolean wasSimple = !p.isKing();

        // Снять побитую шашку этого прыжка.
        if (matched.isCapture()) {
            int[] victim = matched.capturedPieces().get(0);
            board.remove(victim[0], victim[1]);
        }

        board.remove(matched.fromRow, matched.fromCol);
        board.place(matched.toRow, matched.toCol, p);

        // Обязательное продолжение боя?
        board.setForcedFrom(null);
        if (matched.isCapture()
                && !effectivePiece(p, matched.toRow).capturesFrom(
                        board, matched.toRow, matched.toCol).isEmpty()) {
            board.setForcedFrom(new int[]{matched.toRow, matched.toCol});
        }

        // Превращение в дамку: остановилась (бой завершён) на последней горизонтали.
        if (wasSimple && !board.isCaptureForced()
                && isPromotionRow(p.getColor(), matched.toRow)) {
            board.place(matched.toRow, matched.toCol, p.promoted());
        }

        board.addHistory("Ход " + board.getMoveNumber()
                + (continuing ? "+" : "") + ": " + matched.notation());

        if (!board.isCaptureForced()) {
            board.nextTurn();
            board.incrementMoveNumber();
        }
        return true;
    }

    private boolean isPromotionRow(Color color, int row) {
        return (color == Color.WHITE && row == 0) || (color == Color.BLACK && row == Board.SIZE - 1);
    }

    /** Совпадение хода по началу и концу прыжка. */
    public static boolean sameMove(Move a, Move b) {
        return a.fromRow == b.fromRow && a.fromCol == b.fromCol
                && a.toRow == b.toRow && a.toCol == b.toCol;
    }

    @Override
    public Color getWinner(Board board) {
        // Победа считается только при завершённой очереди: иначе в середине
        // цепочки взятий «исчезнувшая» шашка даст ложный результат.
        if (!board.isCaptureForced()) {
            if (board.countPieces(Color.WHITE) == 0) return Color.BLACK;
            if (board.countPieces(Color.BLACK) == 0) return Color.WHITE;
            if (legalMoves(board, board.getTurn()).isEmpty()) {
                return board.getTurn().opposite();
            }
        }
        return null;
    }
}
