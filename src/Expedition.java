
import java.util.Random;
import java.util.Locale;

public class Expedition {

    private char[][] map;
    private int row;
    private int column;
    private int energy;
    private int maxEnergy;
    private int collectedRelics;
    private int requiredRelics;
    private int moves;
    private String status;

    public Expedition() {
        map = new char[0][0];
        row = -1;
        column = -1;
        energy = 0;
        maxEnergy = 0;
        collectedRelics = 0;
        requiredRelics = 0;
        moves = 0;
        status = "NOT_STARTED";
    }

    public boolean startNewGame(int rows, int cols) {

        if (rows < 5 || rows > 12 ||
                cols < 5 || cols > 12) {
            return false;
        }

        char[][] newMap = new char[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                newMap[i][j] = '.';
            }
        }

        Random random = new Random(System.currentTimeMillis());

        newMap[0][0] = 'S';

        int exitRow;
        int exitCol;

        do {
            exitRow = random.nextInt(rows);
            exitCol = random.nextInt(cols);
        } while (exitRow == 0 && exitCol == 0);

        newMap[exitRow][exitCol] = 'X';

        placeTiles(newMap, 'R', 3, random);
        placeTiles(newMap, 'H', 3, random);
        placeTiles(newMap, 'C', 1, random);

        map = newMap;

        row = 0;
        column = 0;
        maxEnergy = 4 * rows * cols;
        energy = maxEnergy;
        collectedRelics = 0;
        requiredRelics = 3;
        moves = 0;
        status = "ACTIVE";

        return true;
    }

    private void placeTiles(char[][] map, char tile,
                            int count, Random random) {

        int rows = map.length;
        int cols = map[0].length;
        int placed = 0;

        while (placed < count) {

            int r = random.nextInt(rows);
            int c = random.nextInt(cols);

            if (map[r][c] == '.') {
                map[r][c] = tile;
                placed++;
            }
        }
    }

    public char[][] getMap() {

        char[][] copy = new char[map.length][];

        for (int i = 0; i < map.length; i++) {
            copy[i] = map[i].clone();
        }

        return copy;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics() {
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }

    public String getStatus() {
        return status;
    }

    public int getScore() {
        return (100 * collectedRelics) + (5 * energy);
    }

    public String move(String direction) {

        if (!status.equals("ACTIVE")) {
            return "NOT_ACTIVE";
        }

        if (direction == null) {
            return "INVALID_COMMAND";
        }

        int newRow = row;
        int newColumn = column;

        switch (direction) {
            case "U":
                newRow--;
                break;

            case "D":
                newRow++;
                break;

            case "L":
                newColumn--;
                break;

            case "R":
                newColumn++;
                break;

            default:
                return "INVALID_COMMAND";
        }

        if (newRow < 0 || newRow >= map.length ||
                newColumn < 0 || newColumn >= map[0].length) {
            return "BLOCKED";
        }

        row = newRow;
        column = newColumn;
        moves++;

        energy--;

        if (energy == 0) {
            status = "DEFEAT";
            return "DEFEAT";
        }

        char destination = map[row][column];

        if (destination == 'R') {
            collectedRelics++;
            map[row][column] = '.';
        }


        else if (destination == 'H') {
            energy -= 2;

            if (energy < 0) {
                energy = 0;
            }

            if (energy == 0) {
                status = "DEFEAT";
                return "DEFEAT";
            }
        }

        else if (destination == 'C') {
            energy += 5;

            if (energy > maxEnergy) {
                energy = maxEnergy;
            }

            map[row][column] = '.';
        }

        else if (destination == 'X') {

            if (collectedRelics == requiredRelics) {
                status = "VICTORY";
                return "VICTORY";
            }

            else {
                status = "ABANDONED";
                return "ABANDONED";

            }
        }

        return "MOVED";
    }

    public String execute(String command) {

        if (command == null) {
            return "INVALID_COMMAND";
        }

        String input = command.trim().toLowerCase(Locale.ROOT);

        if (input.isEmpty() || input.contains(" ")) {
            return "INVALID_COMMAND";
        }

        switch (input) {

            case "u":
                return move("U");

            case "d":
                return move("D");

            case "l":
                return move("L");

            case "r":
                return move("R");

            case "status":
                return getStatus();

            case "map":
                return renderMap();

            case "help":
                return "U D L R status map help quit";

            case "quit":
                if (status.equals("ACTIVE")) {
                    status = "ABANDONED";
                    return "QUIT";
                }
                return "NOT_ACTIVE";

            default:
                return "INVALID_COMMAND";
        }
    }

    public String renderMap() {


        if (map.length == 0) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < map.length; i++) {

            for (int j = 0; j < map[i].length; j++) {

                if (i == row && j == column) {
                    result.append('@');
                } else {
                    result.append(map[i][j]);
                }


                if (j < map[i].length - 1) {
                    result.append(' ');
                }
            }


            if (i < map.length - 1) {
                result.append('\n');
            }
        }

        return result.toString();
    }
}
