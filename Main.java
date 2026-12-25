package checkers;

import checkers.controller.ConsoleInput;
import checkers.controller.Game;
import checkers.view.ConsoleView;

/**
 * ТОЧКА ВХОДА консольного приложения «Русские шашки».
 * Единственная ответственность — выбрать режим и запустить партию;
 * вся остальная логика разнесена по классам ООП-архитектуры:
 *
 *  checkers.model      — Piece (абстрактный), Man, King (наследование),
 *                        Board, Move (value object), Color (enum), PieceFactory
 *  checkers.rules      — GameRules (интерфейс), RussianCheckersRules,
 *                        PositionEvaluator (стратегия)
 *  checkers.ai         — Player (интерфейс), ComputerPlayer (минимакс)
 *  checkers.view       — GameView (интерфейс), ConsoleView
 *  checkers.controller — Game (MVC-контроллер), HumanPlayer, MoveRequest
 *                        (Command), InputSource/ConsoleInput
 */
public final class Main {

    private Main() { }

    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        ConsoleInput input = new ConsoleInput();

        view.printWelcome();
        int mode = chooseMode(view, input);

        Game game = GameFactory.create(mode, view, input);
        game.play();

        view.printHistory(game.getBoard().getHistory());
    }

    private static int chooseMode(ConsoleView view, ConsoleInput input) {
        while (true) {
            view.message("Выберите режим:");
            view.message("  1 — два игрока");
            view.message("  2 — вы играете белыми против компьютера");
            view.message("  3 — вы играете чёрными против компьютера");
            view.message("  4 — демонстрация: компьютер против компьютера");
            input.printPrompt("Режим (1-4):");
            String line = input.readLine();
            if (line == null) return 4; // неинтерактивный запуск — демо
            switch (line.trim()) {
                case "1": case "2": case "3": case "4":
                    return Integer.parseInt(line.trim());
                default:
                    view.message("Некорректный ввод, попробуйте ещё раз.\n");
            }
        }
    }
}
