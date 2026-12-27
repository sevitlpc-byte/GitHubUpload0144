import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

public class ResultStore {

    public static boolean appendResult(String path, String name, int score, String outcome) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        if (!isValidName(name) || score < 0 || !isValidOutcome(outcome)) {
            return false;
        }

        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            return false;
        }

        try {
            boolean needsLeadingNewline = false;
            if (file.exists()) {
                if (!file.isFile() || !file.canWrite()) {
                    return false;
                }
                long len = file.length();
                if (len > 0) {
                    try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                        raf.seek(len - 1);
                        int lastByte = raf.read();
                        if (lastByte != '\n') {
                            needsLeadingNewline = true;
                        }
                    }
                }
            }

            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(file, true), StandardCharsets.UTF_8)) {
                if (needsLeadingNewline) {
                    writer.write('\n');
                }
                writer.write(name + " " + score + " " + outcome + "\n");
                writer.flush();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static String[][] loadRecords(String path) {
        if (path == null || path.trim().isEmpty()) {
            return new String[0][3];
        }

        File file = new File(path);
        if (!file.exists() || !file.isFile() || !file.canRead()) {
            return new String[0][3];
        }

        String[][] temp = new String[50][3];
        int validCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null && validCount < 50) {
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(" ", -1);
                if (parts.length != 3) {
                    continue;
                }
                String name = parts[0];
                String scoreStr = parts[1];
                String outcome = parts[2];

                if (!isValidName(name) || !isValidScoreToken(scoreStr) || !isValidOutcome(outcome)) {
                    continue;
                }

                temp[validCount][0] = name;
                temp[validCount][1] = scoreStr;
                temp[validCount][2] = outcome;
                validCount++;
            }
        } catch (IOException e) {
            return new String[0][3];
        }

        String[][] result = new String[validCount][3];
        for (int i = 0; i < validCount; i++) {
            result[i][0] = temp[i][0];
            result[i][1] = temp[i][1];
            result[i][2] = temp[i][2];
        }
        return result;
    }

    public static int highestWinningScore(String[][] records) {
        int best = -1;
        for (int i = 0; i < records.length; i++) {
            String[] row = records[i];
            if (row == null || row.length < 3) {
                continue;
            }
            if ("VICTORY".equals(row[2])) {
                int val = Integer.parseInt(row[1]);
                if (val > best) {
                    best = val;
                }
            }
        }
        return best;
    }

    private static boolean isValidName(String name) {
        if (name == null || name.length() < 1 || name.length() > 20) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char ch = name.charAt(i);
            boolean isAsciiLetter = (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z');
            boolean isDigit = (ch >= '0' && ch <= '9');
            if (!isAsciiLetter && !isDigit && ch != '_' && ch != '-') {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidScoreToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        try {
            Integer.parseInt(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isValidOutcome(String outcome) {
        return "VICTORY".equals(outcome) || "DEFEAT".equals(outcome) || "ABANDONED".equals(outcome);
    }
}
