package checkers.ai;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.rules.GameRules;
import checkers.rules.PositionEvaluator;
import checkers.rules.RussianCheckersRules;

import java.util.List;
import java.util.Random;

/**
 * КОМПЬЮТЕРНЫЙ ИГРОК — реализация интерфейса Player (подстановка вместо
 * HumanPlayer без изменения игрового цикла — полиморфизм).
 * Алгоритм: минимакс (negamax) с альфа-бета отсечением.
 *
 * DI (внедрение зависимостей через конструктор): правила и оценщик приходят
 * извне — класс не привязан к конкретной реализации GameRules/Strategy.
 */
public class ComputerPlayer implements Player {

    private static final int WIN = 10000;

    private final String name;
    private final int depth;
    private final GameRules rules;
    private final PositionEvaluator evaluator;
    private final Random random = new Random();

    public ComputerPlayer(String name, int depth) {
        this(name, depth, new RussianCheckersRules(), new HeuristicEvaluator());
    }

    public ComputerPlayer(String name, int depth, GameRules rules, PositionEvaluator evaluator) {
        this.name = name;
        this.depth = depth;
        this.rules = rules;
        this.evaluator = evaluator;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Move chooseMove(Board board) {
        Board pos = rolloutForced(board);

        List<Move> moves = rules.legalMoves(pos, pos.getTurn());
        if (moves.isEmpty()) return null;

        Color me = pos.getTurn();
        int bestScore = Integer.MIN_VALUE;
        Move best = null;
        // Небольшой случайный сдвиг порядка — чтобы партии не повторялись.
        int start = random.nextInt(moves.size());
        for (int k = 0; k < moves.size(); k++) {
            Move m = moves.get((start + k) % moves.size());
            Board next = pos.copy();
            if (!rules.apply(next, m)) continue;
            next = rolloutForced(next);
            int score = -negamax(next, depth - 1, Integer.MIN_VALUE + 1,
                    Integer.MAX_VALUE - 1, me);
            if (score > bestScore) {
                bestScore = score;
                best = m;
            }
        }
        return best;
    }

    /** Рекурсивный negamax: возвращает оценку с точки зрения цвета color. */
    private int negamax(Board board, int d, int alpha, int beta, Color color) {
        Color winner = rules.getWinner(board);
        if (winner != null) return winner == color ? WIN : -WIN;
        if (d <= 0) return evaluator.evaluate(board, color);

        List<Move> moves = rules.legalMoves(board, board.getTurn());
        if (moves.isEmpty()) return -WIN;

        for (Move m : moves) {
            Board next = board.copy();
            if (!rules.apply(next, m)) continue;
            next = rolloutForced(next);
            int score = -negamax(next, d - 1, -beta, -alpha, color);
            alpha = Math.max(alpha, score);
            if (alpha >= beta) break; // альфа-бета отсечение
        }
        return alpha;
    }

    /**
     * Проигрывает все обязательные продолжения взятия (жадно выбирая лучший
     * прыжок по оценке), чтобы поиск работал над завершёнными позициями.
     */
    private Board rolloutForced(Board board) {
        Board b = board;
        while (b.isCaptureForced()) {
            List<Move> cont = rules.legalMoves(b, b.getTurn());
            if (cont.isEmpty()) break;
            Move pick = cont.get(0);
            int bestDelta = Integer.MIN_VALUE;
            Color side = b.getTurn();
            for (Move m : cont) {
                Board t = b.copy();
                if (!rules.apply(t, m)) continue;
                int delta = evaluator.evaluate(t, side) - evaluator.evaluate(b, side);
                if (delta > bestDelta) {
                    bestDelta = delta;
                    pick = m;
                }
            }
            b = b.copy();
            if (!rules.apply(b, pick)) break;
        }
        return b;
    }
}
