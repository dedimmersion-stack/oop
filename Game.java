package checkers.controller;

import checkers.ai.Player;
import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.rules.GameRules;
import checkers.view.GameView;

/**
 * МОДЕЛЬ MVC «Контроллер»: игровой цикл партии.
 * Композиция (а не наследование): Game СОСТОИТ ИЗ доски, правил, двух
 * игроков и представления — все зависимости внедряются через конструктор
 * (инверсия зависимостей, Open/Closed: добавь новую реализацию Player или
 * GameView — партия заработает по-новому без правки этого класса).
 */
public class Game {

    /** Лимит ходов для авто-партий (в шашках возможны вечные перестрелки). */
    public static final int MAX_PLY = 200;

    private final Board board;
    private final GameRules rules;
    private final Player whitePlayer;
    private final Player blackPlayer;
    private final GameView view;

    public Game(Board board, GameRules rules, Player whitePlayer,
                Player blackPlayer, GameView view) {
        this.board = board;
        this.rules = rules;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.view = view;
    }

    public Board getBoard() {
        return board;
    }

    public GameRules getRules() {
        return rules;
    }

    private Player playerFor(Color color) {
        return color == Color.WHITE ? whitePlayer : blackPlayer;
    }

    /** Запускает партию до победы или лимита ходов. @return текст итога. */
    public String play() {
        while (true) {
            view.showBoard(board, null, null);

            Color winner = rules.getWinner(board);
            if (winner != null) {
                String text = "Игра окончена. Победитель: " + winner.ruName() + "!";
                view.gameOver(text);
                return text;
            }
            if (board.getMoveNumber() > MAX_PLY) {
                String text = "Достигнут лимит ходов (" + MAX_PLY
                        + "). Присуждается ничья.";
                view.gameOver(text);
                return text;
            }

            Player current = playerFor(board.getTurn());
            Move move = current.chooseMove(board);
            if (move == null || !rules.apply(board, move)) {
                String text = current.getName() + " не может сделать ход — побеждает "
                        + board.getTurn().opposite().ruName() + ".";
                view.gameOver(text);
                return text;
            }
            view.moveMade(current.getName(), move);
        }
    }
}
