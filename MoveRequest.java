package checkers.controller;

import checkers.model.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * КОМАНДА (паттерн Command): ход, введённый пользователем, сначала
 * превращается в объект-намерение, который затем парсер/контроллер
 * проверяет и исполняет. Инкапсуляция «запроса» позволяет хранить
 * историю попыток, отменять ввод и т.п.
 */
public final class MoveRequest {

    public enum Kind { MOVE, LIST, QUIT, INVALID }

    private final Kind kind;
    private final int[] from; // [row, col] или null
    private final int[] to;   // [row, col] или null
    private final String rawText;

    private MoveRequest(Kind kind, int[] from, int[] to, String rawText) {
        this.kind = kind;
        this.from = from;
        this.to = to;
        this.rawText = rawText;
    }

    public static MoveRequest of(Kind kind, int[] from, int[] to, String raw) {
        return new MoveRequest(kind, from, to, raw);
    }

    public Kind getKind() {
        return kind;
    }

    public int[] getFrom() {
        return from == null ? null : from.clone();
    }

    public int[] getTo() {
        return to == null ? null : to.clone();
    }

    public String getRawText() {
        return rawText;
    }

    /**
     * Разбирает строку вида "e2-d3" / "a6xb8" / "c3 b4".
     * Статический метод-фабрика: синтаксис ввода инкапсулирован здесь.
     */
    public static MoveRequest parse(String input) {
        String s = input == null ? "" : input.trim().toLowerCase();
        if (s.isEmpty()) return of(Kind.INVALID, null, null, input);
        if (s.equals("list") || s.equals("список")) return of(Kind.LIST, null, null, input);
        if (s.equals("quit") || s.equals("exit") || s.equals("сдать")) {
            return of(Kind.QUIT, null, null, input);
        }

        String cleaned = s.replaceAll("\\s+", "");
        String[] parts = cleaned.split("[-x:]");
        if (parts.length != 2) return of(Kind.INVALID, null, null, input);

        int[] from = cellToRC(parts[0]);
        int[] to = cellToRC(parts[1]);
        if (from == null || to == null) return of(Kind.INVALID, null, null, input);
        return of(Kind.MOVE, from, to, input);
    }

    /** Шахматное имя клетки -> (row, col). row 0 — верхняя горизонталь (8). */
    public static int[] cellToRC(String cell) {
        if (cell == null || cell.length() != 2) return null;
        char file = cell.charAt(0);
        char rank = cell.charAt(1);
        if (file < 'a' || file > 'h' || rank < '1' || rank > '8') return null;
        return new int[]{8 - (rank - '0'), file - 'a'};
    }

    /** Ходы, подходящие под запрос (по началу и концу прыжка). */
    public List<Move> match(List<Move> legal) {
        List<Move> out = new ArrayList<>();
        if (kind != Kind.MOVE) return out;
        for (Move m : legal) {
            if (m.fromRow == from[0] && m.fromCol == from[1]
                    && m.toRow == to[0] && m.toCol == to[1]) {
                out.add(m);
            }
        }
        return out;
    }

    @Override
    public String toString() {
        return kind + (kind == Kind.MOVE
                ? " " + java.util.Arrays.toString(from) + "->" + java.util.Arrays.toString(to)
                : "");
    }
}
