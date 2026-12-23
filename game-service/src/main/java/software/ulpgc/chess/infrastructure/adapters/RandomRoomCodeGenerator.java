package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.RoomCodeGenerator;

import java.security.SecureRandom;

public class RandomRoomCodeGenerator implements RoomCodeGenerator {
    private static final String SYMBOLS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 6;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String next() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) code.append(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));
        return code.toString();
    }
}