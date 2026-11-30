package organizer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import javax.imageio.stream.ImageInputStream;

class ScreenshotImporter {
    private final Path folder;

    ScreenshotImporter(Path folder) {
        this.folder = folder;
    }

    List<Path> listScreenshots() throws IOException {
        try (var files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .filter(file -> imageFormat(file.getFileName().toString()) != null)
                    .sorted(Comparator.comparing(file -> file.getFileName().toString(),
                            String.CASE_INSENSITIVE_ORDER))
                    .toList();
        } catch (NoSuchFileException exception) {
            return List.of();
        } catch (UncheckedIOException exception) {
            throw exception.getCause();
        }
    }

    // If the import is skipped, return the matching screenshot already in the collection.
    Optional<Path> importScreenshot(Path source) throws IOException {
        String filename = source.getFileName().toString();
        String format = imageFormat(filename);
        if (format == null || !Files.isRegularFile(source)) {
            throw new IOException("Choose a PNG or JPEG file.");
        }

        int extensionStart = filename.lastIndexOf('.');
        String extension = filename.substring(extensionStart);
        Files.createDirectories(folder);
        // Use a temporary extension so the gallery only sees fully checked imports.
        Path temporaryCopy = Files.createTempFile(folder, "import-", ".tmp");
        try {
            Files.copy(source, temporaryCopy, StandardCopyOption.REPLACE_EXISTING);
            validateImage(temporaryCopy, format);
            Optional<Path> duplicate = DuplicateDetector.findMatch(temporaryCopy, listScreenshots());
            if (duplicate.isEmpty()) {
                saveCopy(temporaryCopy, filename.substring(0, extensionStart), extension);
            }
            return duplicate;
        } finally {
            Files.deleteIfExists(temporaryCopy);
        }
    }

    private static String imageFormat(String filename) {
        int extensionStart = filename.lastIndexOf('.');
        if (extensionStart < 0) {
            return null;
        }

        return switch (filename.substring(extensionStart).toLowerCase(Locale.ROOT)) {
            case ".png" -> "PNG";
            case ".jpg", ".jpeg" -> "JPEG";
            default -> null;
        };
    }

    private void validateImage(Path file, String format) throws IOException {
        try (ImageInputStream input = new FileImageInputStream(file.toFile())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IOException("The file is not a readable image.");
            }

            ImageReader reader = readers.next();
            try {
                if (!format.equalsIgnoreCase(reader.getFormatName())) {
                    throw new IOException("The image format does not match its file extension.");
                }
                reader.setInput(input);
                reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (IllegalArgumentException exception) {
            throw new IOException("The file is not a readable image.", exception);
        }
    }

    private void saveCopy(Path temporaryCopy, String name, String extension) throws IOException {
        Path destination = folder.resolve(name + extension);
        int suffix = 2;
        while (true) {
            try {
                Files.move(temporaryCopy, destination);
                return;
            } catch (FileAlreadyExistsException exception) {
                destination = folder.resolve(name + "-" + suffix + extension);
                suffix++;
            }
        }
    }
}
