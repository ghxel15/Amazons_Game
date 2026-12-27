public class AllTests {

    public static void main(String[] args)
            throws Exception {

        System.out.println("\n===== BOARD TEST =====");
        BoardTest.main(args);

        System.out.println("\n===== VALIDATOR TEST =====");
        ValidatorTest.main(args);

        System.out.println("\n===== TURN PHASE TEST =====");
        TurnPhaseTest.main(args);

        System.out.println("\n===== MOVE HISTORY TEST =====");
        MoveHistoryTest.main(args);

        System.out.println("\n===== TERRITORY TEST =====");
        TerritoryAnalyzerTest.main(args);

        System.out.println("\n===== RANDOM AI TEST =====");
        RandomAITest.main(args);

        System.out.println("\n===== HEURISTIC AI TEST =====");
        HeuristicAITest.main(args);

        System.out.println("\n===== MINIMAX AI TEST =====");
        MinimaxAITest.main(args);

        System.out.println("\n===== SAVE LOAD TEST =====");
        SaveLoadTest.main(args);

        System.out.println("\n===== GAME PERSISTENCE TEST =====");
        GamePersistenceTest.main(args);

        System.out.println("\n===== GAME OVER TEST =====");
        GameOverTest.main(args);

        System.out.println("\n===== DESIGN EVALUATION =====");
        DesignEvaluationTest.main(args);

        System.out.println("\n============================");
        System.out.println("ALL 12 TEST SUITES PASSED");
        System.out.println("============================");
    }
}