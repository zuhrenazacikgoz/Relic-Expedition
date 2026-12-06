
public class ResultStore {

    public static boolean appendResult(String path, String name,
                                       int score, String outcome) {
        return false;
    }

    public static String[][] loadRecords(String path) {
        return new String[0][3];
    }

    public static int highestWinningScore(String[][] records) {
        return -1;
    }
}
