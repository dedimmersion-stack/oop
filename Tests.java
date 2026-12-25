package checkers;

import checkers.ai.ComputerPlayer;
import checkers.controller.MoveRequest;
import checkers.model.Board;
import checkers.model.Color;
import checkers.model.King;
import checkers.model.Man;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.PieceFactory;
import checkers.rules.GameRules;
import checkers.rules.RussianCheckersRules;

import java.util.List;

/**
 * Автоматические проверки правил и архитектуры (запуск: java -cp out checkers.Tests).
 */
public class Tests {

    private static int passed = 0, failed = 0;
    private static final GameRules RULES = new RussianCheckersRules();

    public static void main(String[] args) {
        testInheritanceAndPolymorphism();
        testFactory();
        testInitialPosition();
        testSimpleMove();
        testMandatoryCapture();
        testBackwardCapture();
        testCaptureChain();
        testKingMoveAndCapture();
        testPromotionOnlyOnStop();
        testNoMovesLoses();
        testMoveRequestParsing();
        testAIDepthSearch();

        System.out.printf("%nРезультат: %d пройдено, %d провалено%n", passed, failed);
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------------

    private static void place(Board b, String cell, Piece p) {
        int[] rc = MoveRequest.cellToRC(cell);
        b.place(rc[0], rc[1], p);
    }

    private static void check(boolean cond, String name) {
        if (cond) {
            passed++;
            System.out.println("[OK]   " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static Move find(List<Move> ms, String from, String to) {
        int[] f = MoveRequest.cellToRC(from), t = MoveRequest.cellToRC(to);
        for (Move m : ms) {
            if (m.fromRow == f[0] && m.fromCol == f[1] && m.toRow == t[0] && m.toCol == t[1]) {
                return m;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    //  ООП-свойства: наследование, полиморфизм, фабрика
    // ------------------------------------------------------------------

    private static void testInheritanceAndPolymorphism() {
        Piece man = new Man(Color.WHITE);
        Piece king = new King(Color.WHITE);
        check(man instanceof Man && !(man instanceof King),
                "наследование: Man — потомок Piece, не King");
        check(king.isKing() && !man.isKing(),
                "полиморфизм: isKing() даёт разный результат без instanceof");
        check(man.movementDirections().size() == 2 && king.movementDirections().size() == 4,
                "полиморфизм: направления движения задаёт сама фигура");
        check(man.symbol() == 'W' && king.symbol() == 'D',
                "полиморфизм: символ рисует сама фигура");
    }

    private static void testFactory() {
        Piece a = PieceFactory.create(Color.BLACK, false);
        Piece b = PieceFactory.create(Color.BLACK, true);
        check(a instanceof Man && b instanceof King, "фабрика: правильный конкретный класс");
        Piece promoted = a.promoted();
        check(promoted instanceof King && promoted.getColor() == Color.BLACK,
                "превращение: Man.promoted() порождает King того же цвета");
        check(b.promoted() == b, "превращение: King.promoted() — пустая операция");
    }

    // ------------------------------------------------------------------
    //  Правила игры
    // ------------------------------------------------------------------

    private static void testInitialPosition() {
        Board b = new Board();
        check(b.countPieces(Color.WHITE) == 12, "начальная позиция: 12 белых");
        check(b.countPieces(Color.BLACK) == 12, "начальная позиция: 12 чёрных");
        check(b.getTurn() == Color.WHITE, "первыми ходят белые");
        check(RULES.legalMoves(b, Color.WHITE).size() == 7, "у белых 7 стартовых ходов");
    }

    private static void testSimpleMove() {
        Board b = Board.empty();
        place(b, "b2", new Man(Color.WHITE));
        List<Move> ms = RULES.legalMoves(b, Color.WHITE);
        check(ms.size() == 2, "простой ход: 2 варианта с b2");
        check(find(ms, "b2", "a3") != null && find(ms, "b2", "c3") != null,
                "простой ход: a3 и c3 доступны");
        check(find(ms, "b2", "c1") == null, "простой ход: назад нельзя");
        check(RULES.apply(b, find(ms, "b2", "c3")), "простой ход применён");
        check(b.pieceAt(5, 2) != null && b.pieceAt(6, 1) == null, "шашка переместилась на c3");
        check(b.getTurn() == Color.BLACK, "ход перешёл к чёрным");
    }

    private static void testMandatoryCapture() {
        Board b = Board.empty();
        place(b, "c3", new Man(Color.WHITE)); // row5,col2
        place(b, "d4", new Man(Color.BLACK)); // row4,col3
        place(b, "f2", new Man(Color.WHITE)); // row6,col5
        List<Move> ms = RULES.legalMoves(b, Color.WHITE);
        boolean onlyCaptures = ms.stream().allMatch(Move::isCapture);
        check(onlyCaptures && !ms.isEmpty(), "взятие обязательно: только боевые ходы");
        check(find(ms, "c3", "e5") != null, "бой c3xe5 доступен");
        check(find(ms, "f2", "g3") == null, "тихий ход f2-g3 запрещён при наличии боя");
    }

    private static void testBackwardCapture() {
        Board b = Board.empty();
        place(b, "d4", new Man(Color.WHITE)); // row4,col3
        place(b, "c3", new Man(Color.BLACK)); // row5,col2
        List<Move> ms = RULES.legalMoves(b, Color.WHITE);
        check(find(ms, "d4", "b2") != null, "бой назад по диагонали доступен (d4xb2)");

        Board b2 = Board.empty();
        place(b2, "e5", new Man(Color.BLACK)); // row3,col4
        place(b2, "d4", new Man(Color.WHITE)); // row4,col3
        List<Move> ms2 = RULES.legalMoves(b2, Color.BLACK);
        check(find(ms2, "e5", "c3") != null, "чёрные бьют назад (e5xc3)");
    }

    private static void testCaptureChain() {
        Board b = Board.empty();
        place(b, "a6", new Man(Color.WHITE)); // row5,col0
        place(b, "b7", new Man(Color.BLACK)); // row4,col1
        place(b, "d5", new Man(Color.BLACK)); // row2,col3
        List<Move> ms = RULES.legalMoves(b, Color.WHITE);
        Move first = find(ms, "a6", "c8");
        check(first != null, "цепочка: первый прыжок a6xc8 найден");
        check(RULES.apply(b, first), "цепочка: первый прыжок применён");
        check(b.isCaptureForced(), "цепочка: требуется продолжение боя");
        int[] f = b.getForcedFrom();
        check(f[0] == 0 && f[1] == 2, "цепочка: бьющая шашка зафиксирована на c8");
        List<Move> cont = RULES.legalMoves(b, Color.WHITE);
        check(cont.size() == 1 && cont.get(0).capturedPieces().size() == 1,
                "цепочка: единственное продолжение — бой через d5");
        check(RULES.apply(b, cont.get(0)), "цепочка: второй прыжок применён");
        check(!b.isCaptureForced(), "цепочка: бой завершён");
        check(b.pieceAt(0, 4) != null, "цепочка: шашка остановилась на e7");
        check(b.countPieces(Color.BLACK) == 0, "цепочка: обе чёрные шашки побиты");
        check(RULES.getWinner(b) == Color.WHITE, "цепочка: победа белых");
    }

    private static void testKingMoveAndCapture() {
        Board b = Board.empty();
        place(b, "a1", new King(Color.WHITE));
        place(b, "f6", new Man(Color.BLACK));
        List<Move> ms = RULES.legalMoves(b, Color.WHITE);
        check(find(ms, "a1", "h8") != null, "дамка ходит на любое расстояние (a1-h8)");

        Board b2 = Board.empty();
        place(b2, "a1", new King(Color.WHITE));
        place(b2, "e5", new Man(Color.BLACK));
        List<Move> ms2 = RULES.legalMoves(b2, Color.WHITE);
        check(find(ms2, "a1", "f6") != null, "дамка бьёт через дальнюю: приземление f6");
        check(find(ms2, "a1", "g7") != null, "дамка бьёт через дальнюю: приземление g7");
        check(find(ms2, "a1", "h8") != null, "дамка бьёт через дальнюю: приземление h8");
        check(ms2.stream().allMatch(Move::isCapture), "бой обязателен и для дамке");
    }

    private static void testPromotionOnlyOnStop() {
        Board b = Board.empty();
        place(b, "a7", new Man(Color.WHITE)); // row1,col0
        place(b, "b8", new Man(Color.BLACK)); // row0,col1
        List<Move> ms = RULES.legalMoves(b, Color.WHITE);
        check(find(ms, "a7", "c9") == null,
                "превращение: бой через b8 невозможен (нет посадочной клетки)");

        Board b2 = Board.empty();
        place(b2, "c7", new Man(Color.WHITE)); // row1,col2
        List<Move> ms2 = RULES.legalMoves(b2, Color.WHITE);
        Move quiet = find(ms2, "c7", "d8");
        check(quiet != null && RULES.apply(b2, quiet), "превращение: тихий выход на d8");
        Piece p = b2.pieceAt(0, 3);
        check(p != null && p.isKing() && p instanceof King,
                "превращение: на d8 вместо Man лежит объект King");
    }

    private static void testNoMovesLoses() {
        Board b = Board.empty();
        place(b, "a1", new Man(Color.WHITE)); // угол, ходить некуда
        place(b, "c3", new Man(Color.BLACK));
        check(RULES.legalMoves(b, Color.WHITE).isEmpty(), "мат: у белых нет ходов");
        check(RULES.getWinner(b) == Color.BLACK, "мат: побеждают чёрные");
    }

    // ------------------------------------------------------------------
    //  Command-объект ввода и ИИ
    // ------------------------------------------------------------------

    private static void testMoveRequestParsing() {
        MoveRequest ok = MoveRequest.parse(" e2-d3 ");
        check(ok.getKind() == MoveRequest.Kind.MOVE
                        && ok.getFrom()[0] == 6 && ok.getFrom()[1] == 1
                        && ok.getTo()[0] == 5 && ok.getTo()[1] == 2,
                "Command: разбор 'e2-d3'");
        check(MoveRequest.parse("a6xb8").getKind() == MoveRequest.Kind.MOVE,
                "Command: разбор боевого хода 'a6xb8'");
        check(MoveRequest.parse("list").getKind() == MoveRequest.Kind.LIST,
                "Command: команда 'list'");
        check(MoveRequest.parse("quit").getKind() == MoveRequest.Kind.QUIT,
                "Command: команда 'quit'");
        check(MoveRequest.parse("zzz").getKind() == MoveRequest.Kind.INVALID,
                "Command: мусорный ввод -> INVALID");
    }

    private static void testAIDepthSearch() {
        Board b = Board.empty();
        place(b, "c3", new Man(Color.WHITE));
        place(b, "d4", new Man(Color.BLACK)); // висит под боем
        place(b, "f2", new Man(Color.WHITE));
        ComputerPlayer ai = new ComputerPlayer("Тест-ИИ", 4);
        Move m = ai.chooseMove(b);
        check(m != null && m.isCapture(), "ИИ выбирает обязательное взятие");
        check(RULES.apply(b, m), "ИИ-ход легален");
    }
}
