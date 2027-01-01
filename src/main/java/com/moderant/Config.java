package com.moderant;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    public boolean enabled = true;
    public boolean percent = true;
    public Corner corner = Corner.TOP_LEFT;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("moderant.json");

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.corner != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); } catch (Exception ignored) {}
    }
}
