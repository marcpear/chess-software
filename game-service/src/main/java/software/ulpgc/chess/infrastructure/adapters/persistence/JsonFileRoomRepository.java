package software.ulpgc.chess.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class JsonFileRoomRepository implements RoomRepository {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String EXTENSION = ".json";

    private final Path folder;

    public JsonFileRoomRepository(Path folder) {
        this.folder = folder;
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void save(Room room) {
        Path temporary = folder.resolve(room.code() + ".tmp");
        try {
            Files.writeString(temporary, GSON.toJson(StoredRoom.of(room)));
            Files.move(temporary, fileOf(room.code()), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Optional<Room> findByCode(String code) {
        if (!code.matches("[A-Z0-9]+") || !Files.exists(fileOf(code))) return Optional.empty();
        return Optional.of(read(fileOf(code)));
    }

    @Override
    public List<Room> findWaiting() {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.toString().endsWith(EXTENSION))
                    .map(this::read)
                    .filter(room -> room.status() == RoomStatus.WAITING)
                    .sorted(Comparator.comparing(Room::createdAt))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Room read(Path file) {
        try {
            return GSON.fromJson(Files.readString(file), StoredRoom.class).toRoom();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path fileOf(String code) {
        return folder.resolve(code + EXTENSION);
    }
}