package checkers;

import checkers.ai.ComputerPlayer;
import checkers.ai.Player;
import checkers.controller.ConsoleInput;
import checkers.controller.Game;
import checkers.controller.HumanPlayer;
import checkers.model.Board;
import checkers.rules.GameRules;
import checkers.rules.RussianCheckersRules;
import checkers.view.ConsoleView;

/**
 * ФАБИКА партии (паттерн Factory): собирает объект Game из конкретных
 * реализаций по выбранному режиму. main() остаётся крошечным — весь «wire-up»
 * зависимостей инкапсулирован здесь (Single Responsibility).
 */
public final class GameFactory {

    private static final int AI_DEPTH = 4;

    private GameFactory() { }

    /** mode: 1 = PvP, 2 = человек(белые) vs ИИ, 3 = человек(чёрные) vs ИИ, 4 = ИИ vs ИИ. */
    public static Game create(int mode, ConsoleView view, ConsoleInput input) {
        Board board = new Board();
        GameRules rules = new RussianCheckersRules();

        Player white;
        Player black;
        switch (mode) {
            case 2 -> {
                white = new HumanPlayer("Вы (белые)", rules, input, view);
                black = new ComputerPlayer("Компьютер (чёрные)", AI_DEPTH, rules,
                        new checkers.ai.HeuristicEvaluator());
            }
            case 3 -> {
                white = new ComputerPlayer("Компьютер (белые)", AI_DEPTH, rules,
                        new checkers.ai.HeuristicEvaluator());
                black = new HumanPlayer("Вы (чёрные)", rules, input, view);
            }
            case 4 -> {
                white = new ComputerPlayer("Белые (ИИ)", AI_DEPTH, rules,
                        new checkers.ai.HeuristicEvaluator());
                black = new ComputerPlayer("Чёрные (ИИ)", AI_DEPTH, rules,
                        new checkers.ai.HeuristicEvaluator());
            }
            default -> {
                white = new HumanPlayer("Игрок 1 (белые)", rules, input, view);
                black = new HumanPlayer("Игрок 2 (чёрные)", rules, input, view);
            }
        }
        return new Game(board, rules, white, black, view);
    }
}
