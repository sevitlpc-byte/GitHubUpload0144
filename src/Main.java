import java.io.File;
import java.util.Scanner;

public class Main {
    private static final String RESULTS_PATH = "data/results.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Expedition game = new Expedition();

        printIntro();

        boolean running = true;
        while (running) {
            System.out.println("\n1) New Game");
            System.out.println("2) Exit");
            System.out.print("Choice: ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            if ("1".equals(choice)) {
                int rows = readDimension(scanner, "Rows (5-12): ");
                int cols = readDimension(scanner, "Cols (5-12): ");

                if (!game.startNewGame(rows, cols)) {
                    System.out.println("Invalid dimensions. Use 5 to 12.");
                    continue;
                }

                playSession(scanner, game);
            } else if ("2".equals(choice)) {
                running = false;
            } else {
                System.out.println("Invalid choice.");
            }
        }

        scanner.close();
    }

    private static void printIntro() {
        System.out.println("Relic Expedition");
        System.out.println("Collect 3 relics (R) and reach exit (X) while managing energy.");
        System.out.println("Symbols: S=Start, X=Exit, R=Relic, H=Hazard (-2 energy), C=Cache (+5 energy), .=Empty, @=Player");
    }

    private static int readDimension(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 5;
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static void playSession(Scanner scanner, Expedition game) {
        while ("ACTIVE".equals(game.getStatus())) {
            System.out.println("\n" + game.renderMap());
            System.out.println("Pos: (" + game.getRow() + "," + game.getColumn() + ") | Energy: "
                    + game.getEnergy() + "/" + game.getMaxEnergy() + " | Relics: "
                    + game.getCollectedRelics() + "/" + game.getRequiredRelics() + " | Moves: "
                    + game.getMoves() + " | Status: " + game.getStatus() + " | Score: " + game.getScore());
            System.out.print("Command (U/D/L/R/status/map/help/quit): ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine();
            String result = game.execute(input);
            System.out.println("Result: " + result);
        }

        String finalStatus = game.getStatus();
        int finalScore = game.getScore();
        System.out.println("\nGame Over | Status: " + finalStatus + " | Score: " + finalScore);

        if ("VICTORY".equals(finalStatus) || "DEFEAT".equals(finalStatus) || "ABANDONED".equals(finalStatus)) {
            handleEndOfGameSave(scanner, finalScore, finalStatus);
        }
    }

    private static void handleEndOfGameSave(Scanner scanner, int score, String outcome) {
        String playerName = "";
        while (true) {
            System.out.print("Enter player name (1-20 ASCII letters, digits, _, -): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            playerName = scanner.nextLine().trim();
            if (isValidPlayerName(playerName)) {
                break;
            }
            System.out.println("Invalid name.");
        }

        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        boolean saved = ResultStore.appendResult(RESULTS_PATH, playerName, score, outcome);
        if (!saved) {
            System.out.println("Failed to save result.");
            return;
        }

        System.out.println("Result saved.");
        String[][] records = ResultStore.loadRecords(RESULTS_PATH);
        int bestVictory = ResultStore.highestWinningScore(records);
        if (bestVictory < 0) {
            System.out.println("No winning record available.");
        } else {
            System.out.println("Highest winning score: " + bestVictory);
        }
    }

    private static boolean isValidPlayerName(String name) {
        if (name == null || name.length() < 1 || name.length() > 20) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char ch = name.charAt(i);
            boolean ok = (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')
                    || (ch >= '0' && ch <= '9') || ch == '_' || ch == '-';
            if (!ok) {
                return false;
            }
        }
        return true;
    }
}