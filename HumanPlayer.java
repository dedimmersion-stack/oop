package checkers.controller;

import checkers.ai.Player;
import checkers.model.Board;
import checkers.model.Move;
import checkers.rules.GameRules;
import checkers.view.ConsoleView;

import java.util.List;

/**
 * ЧЕЛОВЕК — вторая реализация интерфейса Player (полиморфизм: для класса Game
 * человек и компьютер взаимозаменяемы).
 * Ввод и правила приходят извне (конструкторное внедрение зависимостей).
 */
public class HumanPlayer implements Player {

    private final String name;
    private final GameRules rules;
    private final InputSource input;
    private final ConsoleView view;

    public HumanPlayer(String name, GameRules rules, InputSource input, ConsoleView view) {
        this.name = name;
        this.rules = rules;
        this.input = input;
        this.view = view;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Move chooseMove(Board board) {
        List<Move> legal = rules.legalMoves(board, board.getTurn());

        if (board.isCaptureForced()) {
            int[] f = board.getForcedFrom();
            view.message(String.format("%nОбязательное продолжение боя! "
                    + "Бейте шашкой с %s.", Move.cellName(f[0], f[1])));
        }

        while (true) {
            view.message("");
            view.message(view.colorPrompt(board.getTurn()).toString());
            String line = input.readLine();
            if (line == null) return null; // ввод исчерпан

            MoveRequest req = MoveRequest.parse(line);
            switch (req.getKind()) {
                case QUIT -> {
                    view.message("Вы сдались. Победитель: "
                            + board.getTurn().opposite().ruName());
                    return null;
                }
                case LIST -> view.printMoveList(legal);
                case INVALID -> view.message(
                        "Не понял. Пример: c3-b4 или a6xb8 (пробелы не важны).");
                case MOVE -> {
                    List<Move> candidates = req.match(legal);
                    if (candidates.isEmpty()) {
                        view.message("Такого хода нет (помните: взятие обязательно!). "
                                + "Введите 'list'.");
                        continue;
                    }
                    return candidates.get(0);
                }
            }
        }
    }
}
