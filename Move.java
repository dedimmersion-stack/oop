package checkers.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * НЕИЗМЕНЯЕМЫЙ ОБЪЕКТ-ЗНАЧЕНИЕ «ход» (value object).
 * Инкапсуляция: поля final, списки наружу не отдаются; объекты создаются
 * через статические фабрики (абстракция над деталями конструирования).
 */
public final class Move {

    public final int fromRow;
    public final int fromCol;
    public final int toRow;
    public final int toCol;
    /** Координаты побитой шашки (одна за один прыжок) либо пуст список. */
    private final List<int[]> captured;

    private Move(int fromRow, int fromCol, int toRow, int toCol, List<int[]> captured) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.captured = Collections.unmodifiableList(captured);
    }

    public static Move simple(int fr, int fc, int tr, int tc) {
        return new Move(fr, fc, tr, tc, new ArrayList<>());
    }

    public static Move capture(int fr, int fc, int tr, int tc, int vr, int vc) {
        List<int[]> caps = new ArrayList<>();
        caps.add(new int[]{vr, vc});
        return new Move(fr, fc, tr, tc, caps);
    }

    public boolean isCapture() {
        return !captured.isEmpty();
    }

    public List<int[]> capturedPieces() {
        return captured;
    }

    /** Человекочитаемая нотация: a6-b4 или c3xe5. */
    public String notation() {
        return cellName(fromRow, fromCol) + (isCapture() ? "x" : "-") + cellName(toRow, toCol);
    }

    public static String cellName(int row, int col) {
        return "" + (char) ('a' + col) + (8 - row);
    }

    @Override
    public String toString() {
        return notation();
    }
}
