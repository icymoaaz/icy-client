package com.icyclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("icyclient.json");

    private static class Data {
        Module fps = new Module("fps", 0.01, 0.02);
        Module coords = new Module("coords", 0.01, 0.12);
    }

    private static Data data = new Data();

    public static List<Module> modules() {
        return List.of(data.fps, data.coords);
    }

    public static Module fps() {
        return data.fps;
    }

    public static Module coords() {
        return data.coords;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
                if (loaded != null && loaded.fps != null && loaded.coords != null) data = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Icy Client] Could not read config: " + e.getMessage());
        }
        data.fps.id = "fps";
        data.coords.id = "coords";
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[Icy Client] Could not save config: " + e.getMessage());
        }
    }

    public static void reset(Module module) {
        Data fresh = new Data();
        if (module.id.equals("fps")) data.fps = fresh.fps;
        else data.coords = fresh.coords;
    }
}
