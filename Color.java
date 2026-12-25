package checkers.model;

/**
 * Цвет шашки (ENUM — инкапсуляция конечного набора значений).
 */
public enum Color {
    WHITE, BLACK;

    /** Инверсия цвета — поведение принадлежит данным, а не размазано по классам. */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    public String ruName() {
        return this == WHITE ? "белые" : "чёрные";
    }
}
