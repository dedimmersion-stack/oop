package checkers.model;

import java.util.List;

/**
 * АБСТРАКТНЫЙ КЛАСС «фигура» — верх уровня иерархии наследования.
 *
 * ООП-принципы:
 *  - Абстракция: потомки обязаны реализовать {@link #movesFrom} и {@link #capturesFrom},
 *    не зная ничего о доске целиком — только свои правила перемещения.
 *  - Инкапсуляция: цвет неизменяем (final), состояние поля — через методы.
 *  - Полиморфизм: вызывающий код работает со списком направлений
 *    {@link #movementDirections()}, не различая простую шашку и дамку.
 */
public abstract class Piece {

    protected final Color color;
    protected int row = -1;
    protected int col = -1;

    protected Piece(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /** Пакетно-защищённая установка позиции — менять координаты может только Board. */
    void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Является ли фигура дамкой (вместо проверки instanceof — виртуальный метод). */
    public abstract boolean isKing();

    /** Направления, в которых фигура вообще способна двигаться/бить (полиморфизм). */
    public abstract List<int[]> movementDirections();

    /** Все простые (не боевые) ходы из клетки (fromRow, fromCol). */
    public abstract List<Move> movesFrom(Board board, int fromRow, int fromCol);

    /** Все одиночные прыжки-взятия из клетки (отбор кандидатов + рекурсия цепочки — в RulesEngine). */
    public abstract List<Move> capturesFrom(Board board, int fromRow, int fromCol);

    /** Превращение в дамку (метод шаблона: у дамки — пустая операция). */
    public Piece promoted() {
        return this;
    }

    /** Символ для консольного представления. */
    public abstract char symbol();

    @Override
    public String toString() {
        return (color == Color.WHITE ? "Белая" : "Чёрная")
                + (isKing() ? " дамка" : " шашка");
    }
}
