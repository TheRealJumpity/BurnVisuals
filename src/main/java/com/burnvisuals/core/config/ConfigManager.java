package com.burnvisuals.core.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

import com.burnvisuals.BurnVisualsMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;

/**
 * Saves and loads full BurnVisuals configurations to
 * {@code .minecraft/burnvisuals/configs/<name>.json}.
 *
 * <p>A config is a JSON object with one key per registered {@link ConfigSection}
 * (language, theme, modules, hud layout, waypoints ...). Sections that are
 * registered after a config was already loaded receive their data immediately,
 * so start-up order never loses settings.
 */
public final class ConfigManager {
    public static final int FORMAT_VERSION = 1;
    public static final String DEFAULT_NAME = "default";
    private static final int MAX_NAME_LENGTH = 32;

    private static final ConfigManager INSTANCE = new ConfigManager();

    public static ConfigManager get() {
        return INSTANCE;
    }

    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Map<String, ConfigSection> sections = new LinkedHashMap<>();
    private final Path rootDir;
    private final Path configsDir;
    private final Path activeFile;

    private String activeName = DEFAULT_NAME;
    private JsonObject lastLoaded;

    private ConfigManager() {
        this.rootDir = FabricLoader.getInstance().getGameDir().resolve("burnvisuals");
        this.configsDir = rootDir.resolve("configs");
        this.activeFile = rootDir.resolve("active.txt");
    }

    // =====================================================================
    // Lifecycle
    // =====================================================================

    /** Creates folders and writes the starter configs on first launch. */
    public void init() {
        try {
            Files.createDirectories(configsDir);
            Files.createDirectories(rootDir.resolve("sounds"));
        } catch (IOException e) {
            BurnVisualsMod.LOGGER.error("Could not create config folders under {}", rootDir, e);
            return;
        }
        DefaultConfigsGenerator.generateIfMissing(this);
        if (Files.exists(activeFile)) {
            try {
                String name = Files.readString(activeFile, StandardCharsets.UTF_8).trim();
                if (!name.isEmpty()) {
                    activeName = sanitize(name);
                }
            } catch (IOException e) {
                BurnVisualsMod.LOGGER.warn("Could not read {}", activeFile, e);
            }
        }
    }

    /** Registers a section. If a config has already been loaded its data is applied right away. */
    public void registerSection(ConfigSection section) {
        sections.put(section.sectionId(), section);
        if (lastLoaded != null && lastLoaded.has(section.sectionId()) && lastLoaded.get(section.sectionId()).isJsonObject()) {
            applySection(section, lastLoaded.getAsJsonObject(section.sectionId()));
        }
    }

    /** Loads the config that was active when the game last closed (or {@code default}). */
    public void loadActive() {
        if (!load(activeName) && !DEFAULT_NAME.equals(activeName)) {
            activeName = DEFAULT_NAME;
            load(DEFAULT_NAME);
        }
    }

    /** Saves the currently active config (called on game shutdown). */
    public void saveActive() {
        save(activeName);
    }

    // =====================================================================
    // Operations used by the Configs panel and the .config command
    // =====================================================================

    public String activeName() {
        return activeName;
    }

    public Path configsDirectory() {
        return configsDir;
    }

    public List<String> list() {
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(configsDir)) {
            return names;
        }
        try (Stream<Path> stream = Files.list(configsDir)) {
            stream.map(p -> p.getFileName().toString())
                    .filter(n -> n.toLowerCase(Locale.ROOT).endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5))
                    .forEach(names::add);
        } catch (IOException e) {
            BurnVisualsMod.LOGGER.error("Could not list configs", e);
        }
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    public boolean exists(String name) {
        return Files.exists(fileFor(sanitize(name)));
    }

    /** Writes the current state to {@code <name>.json} and marks it active. */
    public boolean save(String name) {
        String clean = sanitize(name);
        JsonObject root = snapshot(clean);
        if (!write(fileFor(clean), root)) {
            return false;
        }
        setActive(clean);
        return true;
    }

    /** Loads {@code <name>.json}, applies every section it contains and marks it active. */
    public boolean load(String name) {
        String clean = sanitize(name);
        Path file = fileFor(clean);
        if (!Files.exists(file)) {
            return false;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
                BurnVisualsMod.LOGGER.warn("Config {} is not a JSON object", file);
                return false;
            }
            JsonObject root = element.getAsJsonObject();
            lastLoaded = root;
            for (ConfigSection section : sections.values()) {
                if (root.has(section.sectionId()) && root.get(section.sectionId()).isJsonObject()) {
                    applySection(section, root.getAsJsonObject(section.sectionId()));
                }
            }
            setActive(clean);
            return true;
        } catch (IOException | RuntimeException e) {
            BurnVisualsMod.LOGGER.error("Failed to load config {}", file, e);
            return false;
        }
    }

    /** Creates a new config from the current state. Fails if the name is empty or already used. */
    public boolean create(String name) {
        String clean = sanitize(name);
        if (clean.isEmpty() || Files.exists(fileFor(clean))) {
            return false;
        }
        return write(fileFor(clean), snapshot(clean));
    }

    public boolean rename(String oldName, String newName) {
        String from = sanitize(oldName);
        String to = sanitize(newName);
        if (to.isEmpty() || from.equals(to) || !Files.exists(fileFor(from)) || Files.exists(fileFor(to))) {
            return false;
        }
        try {
            Files.move(fileFor(from), fileFor(to));
            if (activeName.equals(from)) {
                setActive(to);
            }
            return true;
        } catch (IOException e) {
            BurnVisualsMod.LOGGER.error("Could not rename config {} to {}", from, to, e);
            return false;
        }
    }

    public boolean delete(String name) {
        String clean = sanitize(name);
        try {
            boolean deleted = Files.deleteIfExists(fileFor(clean));
            if (deleted && activeName.equals(clean)) {
                setActive(DEFAULT_NAME);
            }
            return deleted;
        } catch (IOException e) {
            BurnVisualsMod.LOGGER.error("Could not delete config {}", clean, e);
            return false;
        }
    }

    /** Opens the configs folder in the system file manager. */
    public void openFolder() {
        try {
            Files.createDirectories(configsDir);
            Util.getPlatform().openPath(configsDir);
        } catch (IOException | RuntimeException e) {
            BurnVisualsMod.LOGGER.error("Could not open {}", configsDir, e);
        }
    }

    // =====================================================================
    // Internals
    // =====================================================================

    /** Writes a raw JSON config file (used by {@link DefaultConfigsGenerator}). */
    boolean writeRaw(String name, JsonObject root) {
        return write(fileFor(sanitize(name)), root);
    }

    private JsonObject snapshot(String name) {
        JsonObject root = new JsonObject();
        root.addProperty("version", FORMAT_VERSION);
        root.addProperty("name", name);
        for (ConfigSection section : sections.values()) {
            try {
                root.add(section.sectionId(), section.save());
            } catch (RuntimeException e) {
                BurnVisualsMod.LOGGER.error("Section {} failed to save", section.sectionId(), e);
            }
        }
        return root;
    }

    private void applySection(ConfigSection section, JsonObject json) {
        try {
            section.load(json);
        } catch (RuntimeException e) {
            BurnVisualsMod.LOGGER.error("Section {} failed to load", section.sectionId(), e);
        }
    }

    private boolean write(Path file, JsonObject root) {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                gson.toJson(root, writer);
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            BurnVisualsMod.LOGGER.error("Could not write config {}", file, e);
            return false;
        }
    }

    private void setActive(String name) {
        activeName = name;
        try {
            Files.createDirectories(rootDir);
            Files.writeString(activeFile, name, StandardCharsets.UTF_8);
        } catch (IOException e) {
            BurnVisualsMod.LOGGER.warn("Could not remember active config", e);
        }
    }

    private Path fileFor(String cleanName) {
        return configsDir.resolve(cleanName + ".json");
    }

    /** Keeps letters (any language), digits, space, dash and underscore; caps the length. */
    public static String sanitize(String name) {
        if (name == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < name.length() && builder.length() < MAX_NAME_LENGTH; i++) {
            char c = name.charAt(i);
            builder.append(Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_' ? c : '_');
        }
        String result = builder.toString().trim();
        while (result.startsWith(".")) {
            result = result.substring(1);
        }
        return result;
    }
}
