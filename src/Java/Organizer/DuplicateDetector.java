package organizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class DuplicateDetector {
    static Optional<Path> findMatch(Path candidate, List<Path> savedScreenshots) throws IOException {
        // Different sizes rule out a match. For equal sizes, mismatch returns -1 when all bytes match.
        long size = Files.size(candidate);
        for (Path saved : savedScreenshots) {
            try {
                if (Files.size(saved) == size && Files.mismatch(candidate, saved) == -1) {
                    return Optional.of(saved);
                }
            } catch (NoSuchFileException exception) {
                // A saved copy can disappear between listing the folder and comparing its contents.
                if (!Files.notExists(saved)) {
                    throw exception;
                }
            }
        }
        return Optional.empty();
    }
}
