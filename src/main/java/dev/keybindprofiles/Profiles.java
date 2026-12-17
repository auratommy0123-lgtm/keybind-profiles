package dev.keybindprofiles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class Profiles {
    public static final String DEFAULT = "Default";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("keybindprofiles");

    private static Path file(String name) {
        return DIR.resolve(name + ".json");
    }

    public static List<String> list() {
        List<String> names = new ArrayList<>();
        try (Stream<Path> files = Files.list(DIR)) {
            files.map(p -> p.getFileName().toString())
                .filter(n -> n.endsWith(".json"))
                .map(n -> n.substring(0, n.length() - 5))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(names::add);
        } catch (IOException ignored) {
        }
        names.remove(DEFAULT);
        names.add(0, DEFAULT);
        return names;
    }

    public static boolean exists(String name) {
        return Files.exists(file(name));
    }

    /** The profile last loaded or saved. */
    public static String active() {
        try {
            String name = Files.readString(DIR.resolve("active.txt")).trim();
            return list().contains(name) ? name : DEFAULT;
        } catch (IOException e) {
            return DEFAULT;
        }
    }

    public static void setActive(String name) {
        try {
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve("active.txt"), name);
        } catch (IOException ignored) {
        }
    }

    public static boolean save(String name, boolean vanillaDefaults) {
        JsonObject keys = new JsonObject();
        for (KeyMapping key : Minecraft.getInstance().options.keyMappings) {
            keys.addProperty(key.getName(),
                vanillaDefaults ? key.getDefaultKey().getName() : key.saveString());
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("keys", keys);
        try {
            Files.createDirectories(DIR);
            Files.writeString(file(name), GSON.toJson(root));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Binds missing from the file stay as they are; unknown entries are ignored. */
    public static boolean load(String name) {
        try {
            JsonObject keys = GSON.fromJson(Files.readString(file(name)), JsonObject.class)
                .getAsJsonObject("keys");
            Minecraft client = Minecraft.getInstance();
            // Parse everything first so a bad file changes nothing.
            List<Runnable> changes = new ArrayList<>();
            for (KeyMapping key : client.options.keyMappings) {
                if (!keys.has(key.getName())) continue;
                InputConstants.Key input = InputConstants.getKey(keys.get(key.getName()).getAsString());
                changes.add(() -> key.setKey(input));
            }
            changes.forEach(Runnable::run);
            KeyMapping.resetMapping();
            client.options.save();
            setActive(name);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    public static boolean delete(String name) {
        if (DEFAULT.equals(name)) return false;
        try {
            Files.deleteIfExists(file(name));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Returns an error message, or null if the name is fine. */
    public static String validate(String name) {
        if (name.isEmpty()) return "Enter a name";
        if (name.matches(".*[\\\\/:*?\"<>|\\p{Cntrl}].*") || name.startsWith(".") || name.endsWith("."))
            return "That name has characters a file can't use";
        if (name.matches("(?i)(con|prn|aux|nul|com[0-9]|lpt[0-9])(\\..*)?"))
            return "Windows reserves that name";
        if (list().stream().anyMatch(name::equalsIgnoreCase)) return "That profile already exists";
        return null;
    }
}
