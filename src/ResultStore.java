
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.io.RandomAccessFile;

public class ResultStore {

    public static boolean appendResult(String path, String name,
                                       int score, String outcome) {


        if (path == null || path.trim().isEmpty()) {
            return false;
        }


        if (name == null || !name.matches("[A-Za-z0-9_-]{1,20}")) {
            return false;
        }

        if (score < 0) {
            return false;
        }

        if (outcome == null ||
                !(outcome.equals("VICTORY") ||
                        outcome.equals("DEFEAT") ||
                        outcome.equals("ABANDONED"))) {
            return false;
        }

        try {
            Path filePath = Paths.get(path);

            boolean needsNewLine = false;

            if (Files.exists(filePath) && Files.size(filePath) > 0) {
                try (RandomAccessFile file =
                             new RandomAccessFile(filePath.toFile(), "r")) {

                    file.seek(file.length() - 1);
                    needsNewLine = file.read() != '\n';
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                if (needsNewLine) {
                    writer.newLine();
                }

                writer.write(name + "|" + score + "|" + outcome);
                writer.newLine();
            }

            return true;

        } catch (IOException | RuntimeException e) {
            return false;
        }
    }


    public static String[][] loadRecords(String path) {

        String[][] records = new String[50][3];
        int count = 0;

        if (path == null || path.trim().isEmpty()) {
            return new String[0][3];
        }

        try (java.io.BufferedReader reader =
                     java.nio.file.Files.newBufferedReader(
                             java.nio.file.Paths.get(path),
                             java.nio.charset.StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null && count < 50) {

                String[] parts = line.split("\\|", -1);

                if (parts.length != 3) {
                    continue;
                }

                if (!parts[0].matches("[A-Za-z0-9_-]{1,20}")) {
                    continue;
                }

                if (!parts[1].matches("[0-9]+")) {
                    continue;
                }

                if (!(parts[2].equals("VICTORY") ||
                        parts[2].equals("DEFEAT") ||
                        parts[2].equals("ABANDONED"))) {
                    continue;
                }

                try {
                    Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    continue;
                }

                records[count][0] = parts[0];
                records[count][1] = parts[1];
                records[count][2] = parts[2];

                count++;
            }

        } catch (java.io.IOException | RuntimeException e) {
            return new String[0][3];
        }

        String[][] result = new String[count][3];

        for (int i = 0; i < count; i++) {
            result[i] = records[i];
        }

        return result;
    }



    public static int highestWinningScore(String[][] records) {

        int highestScore = -1;

        for (int i = 0; i < records.length; i++) {

            if (records[i][2].equals("VICTORY")) {

                int score = Integer.parseInt(records[i][1]);

                if (score > highestScore) {
                    highestScore = score;
                }
            }
        }

        return highestScore;
    }

}
