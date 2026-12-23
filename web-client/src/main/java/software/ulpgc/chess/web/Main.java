package software.ulpgc.chess.web;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class Main {

    static void main() {
        Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH)).start(port());
    }

    private static int port() {
        return Integer.parseInt(System.getenv().getOrDefault("WEB_PORT", "8081"));
    }
}