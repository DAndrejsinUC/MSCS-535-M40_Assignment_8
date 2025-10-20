import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SecureFileReader {

    // Maximum file size (e.g., 1 MB)
    private static final long MAX_FILE_SIZE = 1_000_000;

    public static void main(String[] args) {
        String filePath = "example.txt"; // Replace with your test file path
        String content = readFileSafely(filePath);
        if (content != null) {
            System.out.println(content);
        }
    }

    public static String readFileSafely(String filePath) {
        try {
            // Validate file path to prevent directory traversal
            Path path = Paths.get(filePath).normalize();
            if (!path.startsWith(Paths.get("").toAbsolutePath())) {
                throw new SecurityException("Invalid file path.");
            }

            File file = path.toFile();

            // Enforce least privilege – only read files
            if (!file.exists() || !file.canRead()) {
                throw new SecurityException("File not readable or does not exist.");
            }

            // Enforce maximum file size
            if (file.length() > MAX_FILE_SIZE) {
                throw new SecurityException("File too large to process safely.");
            }

            // Safe reading with try-with-resources
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append(System.lineSeparator());
                }
            }
            return content.toString();

        } catch (InvalidPathException e) {
            System.err.println("Error: Invalid file path.");
        } catch (SecurityException e) {
            System.err.println("Security Error: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O Error occurred while reading the file.");
        } catch (Exception e) {
            System.err.println("Unexpected error occurred.");
        }
        return null; // Fail safely
    }
}
