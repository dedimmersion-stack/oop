package checkers.view;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;

import java.io.PrintStream;

/**
 * КОНСОЛЬНОЕ представление доски — реализация интерфейса GameView.
 * Наследует контракт «показать партию» и подставляет его конкретной средой
 * вывода (System.out / любой PrintStream — легко перенаправить в файл).
 */
public class ConsoleView implements GameView {

    private final PrintStream out;

    public ConsoleView() {
        this(System.out);
    }

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    @Override
    public void showBoard(Board board, Integer highlightR, Integer highlightC) {
        out.println("    a   b   c   d   e   f   g   h");
        out.println("  +---+---+---+---+---+---+---+---+");
        for (int r = 0; r < Board.SIZE; r++) {
            StringBuilder sb = new StringBuilder();
            sb.append(8 - r).append(' ');
            for (int c = 0; c < Board.SIZE; c++) {
                Piece p = board.pieceAt(r, c);
                char ch;
                if (p != null) {
                    ch = p.symbol(); // полиморфный выбор символа самой фигурой
                } else if (highlightR != null && highlightR == r
                        && highlightC != null && highlightC == c) {
                    ch = '*';
                } else {
                    ch = board.isDarkCell(r, c) ? '.' : ' ';
                }
                sb.append('|').append(ch);
            }
            sb.append("| ").append(8 - r);
            out.println(sb);
            out.println("  +---+---+---+---+---+---+---+---+");
        }
        out.println("    a   b   c   d   e   f   g   h");
        out.printf("  W/B — простые, D/K — дамки. Ход: %s%n", board.getTurn().ruName());
    }

    @Override
    public void message(String text) {
        out.println(text);
    }

    @Override
    public void moveMade(String playerName, Move move) {
        out.printf("%s сыграл(а): %s%n", playerName, move.notation());
    }

    @Override
    public void gameOver(String text) {
        out.println("\n" + text);
    }

    /** Печать списка доступных ходов (специфично для консоли — вне интерфейса). */
    public void printMoveList(java.util.List<Move> legal) {
        if (legal.isEmpty()) {
            out.println("Легальных ходов нет.");
            return;
        }
        out.println("Доступные ходы:");
        int i = 1;
        StringBuilder sb = new StringBuilder("  ");
        for (Move m : legal) {
            sb.append(String.format("%2d) %-14s", i++, m.notation()));
            if (i % 5 == 1) sb.append('\n').append("  ");
        }
        out.println(sb);
    }

    public void printWelcome() {
        out.println("======================================");
        out.println("        РУССКИЕ ШАШКИ (консоль)       ");
        out.println("======================================");
        out.println("Обозначения на доске:");
        out.println("  W — белая шашка   D — белая дамка");
        out.println("  B — чёрная шашка  K — чёрная дамка");
        out.println("Поля: файлы a-h (слева направо), горизонтали 1-8 (снизу вверх).");
        out.println("Белые ходят первыми. Взятие обязательно!");
        out.println();
    }

    public void printHistory(java.util.List<String> history) {
        out.println("\n--- История партии ---");
        for (String h : history) out.println(h);
    }

    public ColorPrompt colorPrompt(Color turn) {
        return new ColorPrompt(turn);
    }

    /** Маленький value-объект приглашения к ходу. */
    public static final class ColorPrompt {
        private final Color turn;

        ColorPrompt(Color turn) {
            this.turn = turn;
        }

        @Override
        public String toString() {
            return "Ваш ход (" + turn.ruName()
                    + "). Формат: e2-d3, 'list' — список ходов, 'quit' — выход.";
        }
    }
}
