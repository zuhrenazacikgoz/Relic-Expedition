
import java.util.Scanner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        System.out.println("================================");
        System.out.println("       RELIC EXPEDITION");
        System.out.println("================================");

        while (running) {

            System.out.println("\nMAIN MENU");
            System.out.println("1. New Game");
            System.out.println("2. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {

                Expedition game = new Expedition();

                int rows;
                int cols;

                while (true) {

                    System.out.print("Enter number of rows (5-12): ");
                    String rowInput = scanner.nextLine().trim();

                    System.out.print("Enter number of columns (5-12): ");
                    String colInput = scanner.nextLine().trim();

                    try {
                        rows = Integer.parseInt(rowInput);
                        cols = Integer.parseInt(colInput);
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter valid numbers.");
                        continue;
                    }

                    if (game.startNewGame(rows, cols)) {
                        break;
                    }

                    System.out.println("Invalid dimensions. Try again.");
                }

                System.out.println("\nGame started!");
                System.out.println("Collect all 3 relics and reach the exit.");
                System.out.println("\nSymbols:");
                System.out.println("S = Start");
                System.out.println("X = Exit");
                System.out.println("R = Relic");
                System.out.println("H = Hazard");
                System.out.println("C = Supply Cache");
                System.out.println("@ = Player");
                System.out.println(". = Empty");

                boolean playing = true;

                while (playing &&
                        game.getStatus().equals("ACTIVE")) {

                    System.out.println("\n" + game.renderMap());

                    System.out.println("\nEnergy: "
                            + game.getEnergy() + "/" + game.getMaxEnergy());

                    System.out.println("Relics: "
                            + game.getCollectedRelics() + "/"
                            + game.getRequiredRelics());

                    System.out.println("Moves: " + game.getMoves());

                    System.out.println("Score: " + game.getScore());

                    System.out.println("\nCommands: U D L R status map help quit");
                    System.out.print("Enter command: ");

                    String command = scanner.nextLine();

                    String result = game.execute(command);

                    switch (result) {

                        case "MOVED":
                            System.out.println("Movement successful!");
                            break;

                        case "BLOCKED":
                            System.out.println("You cannot move outside the map.");
                            break;

                        case "INVALID_COMMAND":
                            System.out.println("Invalid command. Try again.");
                            break;

                        case "VICTORY":
                            System.out.println("Congratulations! You collected all relics and won!");
                            break;

                        case "DEFEAT":
                            System.out.println("Game over! You ran out of energy.");
                            break;

                        case "ABANDONED":
                            System.out.println("You reached the exit without collecting all relics.");
                            break;

                        case "QUIT":
                            System.out.println("You abandoned the expedition.");
                            break;

                        case "NOT_ACTIVE":
                            System.out.println("There is no active game.");
                            break;

                        case "ACTIVE":
                            System.out.println("Game status: ACTIVE");
                            break;

                        default:
                            System.out.println(result);
                            break;
                    }

                    if (!game.getStatus().equals("ACTIVE")) {
                        playing = false;
                    }
                }

                System.out.println("\n========== GAME RESULT ==========");
                System.out.println("Final status: " + game.getStatus());
                System.out.println("Collected relics: "
                        + game.getCollectedRelics() + "/"
                        + game.getRequiredRelics());
                System.out.println("Total moves: " + game.getMoves());
                System.out.println("Remaining energy: " + game.getEnergy());
                System.out.println("Final score: " + game.getScore());

                System.out.print("Enter your name: ");
                String playerName;

                while (true) {
                    playerName = scanner.nextLine().trim();

                    if (playerName.matches("[A-Za-z0-9_-]{1,20}")) {
                        break;
                    }

                    System.out.println("Invalid name! Use 1-20 letters, numbers, _ or -.");
                    System.out.print("Enter your name again: ");
                }

                try {
                    Files.createDirectories(Paths.get("data"));
                } catch (IOException e) {
                    System.out.println("Could not create data directory.");
                }

                boolean saved = ResultStore.appendResult(
                        "data/results.txt",
                        playerName,
                        game.getScore(),
                        game.getStatus()
                );


                if (saved) {
                    System.out.println("Result saved successfully!");
                } else {
                    System.out.println("Could not save your result.");
                }


                String[][] records = ResultStore.loadRecords("data/results.txt");

                int highestScore = ResultStore.highestWinningScore(records);

                if (highestScore == -1) {
                    System.out.println("No winning record available.");
                } else {
                    System.out.println("Highest winning score: " + highestScore);
                }

                System.out.println("=================================");

            }

            else if (choice.equals("2")) {

                System.out.println("Thank you for playing Relic Expedition!");
                running = false;

            }

            else {
                System.out.println("Invalid option. Please choose 1 or 2.");
            }
        }

        scanner.close();
    }
}
