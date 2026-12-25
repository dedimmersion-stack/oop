package checkers.model;

/**
 * ФАБРИКА фигур (паттерн Factory Method в простейшем виде):
 * весь мир создаёт шашки только через PieceFactory.create(...),
 * не зная конкретных классов Man/King — инкапсуляция выбора реализации.
 */
public final class PieceFactory {

    private PieceFactory() { }

    public static Piece create(Color color, boolean king) {
        return king ? new King(color) : new Man(color);
    }
}
