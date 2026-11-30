package organizer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class ScreenshotMetadata {
    private final Gson gson = new GsonBuilder().setStrictness(Strictness.STRICT).setPrettyPrinting().create();
    private final Path file;
    private final boolean available;
    private Map<String, List<String>> tagsByFilename;

    ScreenshotMetadata(Path file) {
        this.file = file;
        Map<String, List<String>> loaded = null;
        try {
            loaded = load();
        } catch (IOException exception) {
            // Leave unreadable metadata alone so it can be recovered.
        }
        available = loaded != null;
        tagsByFilename = available ? loaded : Map.of();
    }

    boolean isAvailable() {
        return available;
    }

    List<String> tagsFor(Path screenshot) {
        return tagsByFilename.getOrDefault(screenshot.getFileName().toString(), List.of());
    }

    void includeScreenshots(List<Path> screenshots) throws IOException {
        if (!available) {
            return;
        }
        Map<String, List<String>> updated = new LinkedHashMap<>(tagsByFilename);
        for (Path screenshot : screenshots) {
            // Register files already on disk without resetting their saved tags.
            updated.putIfAbsent(screenshot.getFileName().toString(), List.of());
        }
        if (!updated.equals(tagsByFilename)) {
            save(updated);
        }
    }

    void saveTags(Path screenshot, List<String> tags) throws IOException {
        Map<String, List<String>> updated = new LinkedHashMap<>(tagsByFilename);
        updated.put(screenshot.getFileName().toString(), List.copyOf(tags));
        save(updated);
    }

    int addTag(List<Path> screenshots, String tag) throws IOException {
        // Prepare all changes before saving so the whole selection is updated together.
        Map<String, List<String>> updated = new LinkedHashMap<>(tagsByFilename);
        int added = 0;
        for (Path screenshot : screenshots) {
            String filename = screenshot.getFileName().toString();
            List<String> existing = updated.getOrDefault(filename, List.of());
            if (existing.stream().noneMatch(tag::equalsIgnoreCase)) {
                List<String> tags = new ArrayList<>(existing);
                tags.add(tag);
                updated.put(filename, List.copyOf(tags));
                added++;
            }
        }
        if (added > 0) {
            save(updated);
        }
        return added;
    }

    private Map<String, List<String>> load() throws IOException {
        Map<String, List<String>> loaded = new LinkedHashMap<>();
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject collection = gson.fromJson(reader, JsonObject.class);
            if (collection == null) {
                throw new IOException("The collection file is empty.");
            }
            for (var entry : collection.entrySet()) {
                if (!entry.getValue().isJsonArray()) {
                    throw new IOException("Each filename needs a list of tags.");
                }
                List<String> tags = new ArrayList<>();
                for (JsonElement tag : entry.getValue().getAsJsonArray()) {
                    if (!tag.isJsonPrimitive() || !tag.getAsJsonPrimitive().isString()) {
                        throw new IOException("Each tag must be text.");
                    }
                    tags.add(tag.getAsString());
                }
                loaded.put(entry.getKey(), List.copyOf(tags));
            }
        } catch (NoSuchFileException exception) {
            return loaded;
        } catch (JsonParseException exception) {
            throw new IOException("Could not read the collection file.", exception);
        }
        return loaded;
    }

    private void save(Map<String, List<String>> updated) throws IOException {
        if (!available) {
            throw new IOException("Could not load the collection file.");
        }

        // Write a complete replacement beside the old file before moving it into place.
        Path temporaryFile = Files.createTempFile(file.getParent(), "collection-", ".tmp");
        try {
            Files.writeString(temporaryFile, gson.toJson(updated));
            try {
                Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
            tagsByFilename = updated;
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
