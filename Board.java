package checkers.model;

import java.util.ArrayList;
import java.util.List;

/**
 * КЛАСС-КОНТЕКСТ «доска» — только состояние и базовые операции над ним.
 * Инкапсуляция: массив клеток приватный, наружу — pieceAt/inside и т.п.
 * Правила игры намеренно НЕ здесь (см. RulesEngine) — разделение ответственности.
 */
public class Board {

    public static final int SIZE = 8;

    private final Piece[][] cells = new Piece[SIZE][SIZE];
    private Color turn = Color.WHITE;
    private int moveNumber = 1;
    private final List<String> history = new ArrayList<>();
    /** Координаты шашки с незавершённой цепочкой взятий (или null). */
    private int[] forcedFrom = null;

    /** @param setup если true — выполняется начальная расстановка (обычная партия). */
    public Board(boolean setup) {
        if (setup) reset();
    }

    public Board() {
        this(true);
    }

    /** Расстановка: чёрные сверху (rows 0-2), белые снизу (rows 5-7) на тёмных полях. */
    public void reset() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                cells[r][c] = null;
            }
        }
        for (int r = 0; r < 3; r++) {
            for (int c = (r % 2 == 0) ? 1 : 0; c < SIZE; c += 2) {
                place(r, c, PieceFactory.create(Color.BLACK, false));
            }
        }
        for (int r = 5; r < SIZE; r++) {
            for (int c = (r % 2 == 0) ? 1 : 0; c < SIZE; c += 2) {
                place(r, c, PieceFactory.create(Color.WHITE, false));
            }
        }
        turn = Color.WHITE;
        moveNumber = 1;
        history.clear();
        forcedFrom = null;
    }

    /** Глубокая копия позиции (паттерн Прототип — для перебора в ИИ без порчи оригинала). */
    public Board copy() {
        Board b = new Board(false);
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = cells[r][c];
                if (p != null) {
                    b.place(r, c, PieceFactory.create(p.getColor(), p.isKing()));
                }
            }
        }
        b.turn = turn;
        b.moveNumber = moveNumber;
        b.forcedFrom = (forcedFrom == null) ? null : forcedFrom.clone();
        return b;
    }

    /** Пустая доска (для композиций в тестах и демонстрациях). */
    public static Board empty() {
        return new Board(false);
    }

    public Piece pieceAt(int row, int col) {
        return cells[row][col];
    }

    /** Установка фигуры (используется расстановкой, копией и тестами). */
    public void place(int row, int col, Piece p) {
        cells[row][col] = p;
        if (p != null) p.setPosition(row, col);
    }

    public void remove(int row, int col) {
        cells[row][col] = null;
    }

    public boolean inside(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    public boolean isDarkCell(int row, int col) {
        return (row + col) % 2 == 1;
    }

    /** Перебор всех фигур заданного цвета — паттерн Посетитель (коллекция по доске). */
    public interface PieceVisitor {
        /** @return true, чтобы прервать перебор. */
        boolean visit(Piece p, int row, int col);
    }

    public void forEachPiece(Color color, PieceVisitor v) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = cells[r][c];
                if (p != null && p.getColor() == color) {
                    if (v.visit(p, r, c)) return;
                }
            }
        }
    }

    public int countPieces(Color color) {
        final int[] n = {0};
        forEachPiece(color, (p, r, c) -> { n[0]++; return false; });
        return n[0];
    }

    // ---- Состояние очереди ходов (изменяется только через Game/RulesEngine) ----

    public Color getTurn() {
        return turn;
    }

    public void nextTurn() {
        turn = turn.opposite();
    }

    public int getMoveNumber() {
        return moveNumber;
    }

    public void incrementMoveNumber() {
        moveNumber++;
    }

    public List<String> getHistory() {
        return history;
    }

    public void addHistory(String entry) {
        history.add(entry);
    }

    public boolean isCaptureForced() {
        return forcedFrom != null;
    }

    public int[] getForcedFrom() {
        return forcedFrom;
    }

    public void setForcedFrom(int[] rc) {
        forcedFrom = rc;
    }
}
