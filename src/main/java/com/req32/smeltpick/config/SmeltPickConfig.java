package com.req32.smeltpick.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 配置：config/smeltpick.json
 *
 * <p>{@code enableMiningSmelt}：熔炼附魔的挖矿开关，默认 true。
 * 关掉以后镐子上的熔炼附魔一律失效，挖矿掉原矿、挖原木掉原木，想囤木头时用。</p>
 *
 * <p>{@code enableCookKill}：火烧附魔的开关，默认 true。
 * 关掉以后拿带火烧附魔的剑/斧砍家畜，掉的是生肉而不是熟肉。</p>
 *
 * <p>{@code useBlastFurnace}：
 * false（默认）= 熔炉模式，查 Smelting 配方；
 * true = 高炉模式，先查 Blasting 配方，只有在 {@code smeltpick:furnace_fallback}
 * 标签里的物品才回退到熔炉。</p>
 *
 * <p>客户端和服务端读的是同一个文件（单人游戏同进程，改完立即生效）。
 * 专用服务器上需要自己有一份配置，客户端界面改的是客户端本地的。</p>
 */
public final class SmeltPickConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static SmeltPickConfig instance;

    /** 熔炼附魔的挖矿总开关 */
    public boolean enableMiningSmelt = true;

    /** 火烧附魔总开关 */
    public boolean enableCookKill = true;

    /** false = 熔炉（默认），true = 高炉 */
    public boolean useBlastFurnace = false;

    private SmeltPickConfig() {
    }

    public static SmeltPickConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    /** 恢复内置默认值，并立刻覆盖硬盘上的配置文件 */
    public static void reset() {
        instance = new SmeltPickConfig();
        instance.save();
    }

    /** 重新从硬盘读取（服务端启动、或外部手改文件后调用） */
    public static void reload() {
        instance = load();
    }

    public static Path filePath() {
        return FMLPaths.CONFIGDIR.get().resolve("smeltpick.json");
    }

    public static boolean blastMode() {
        return get().useBlastFurnace;
    }

    public static boolean miningSmeltEnabled() {
        return get().enableMiningSmelt;
    }

    public static boolean cookKillEnabled() {
        return get().enableCookKill;
    }

    private static SmeltPickConfig load() {
        SmeltPickConfig cfg = new SmeltPickConfig();
        Path path = filePath();
        if (!Files.isRegularFile(path)) {
            // 首次启动：把默认配置落地，方便玩家直接看/手改
            cfg.save();
            return cfg;
        }
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(text);
            if (!root.isJsonObject()) {
                return cfg;
            }
            JsonObject obj = root.getAsJsonObject();
            // 老版本配置文件里没有新字段，缺哪个就留默认值，不报错也不重置别的项
            cfg.enableMiningSmelt = readBool(obj, "enableMiningSmelt", cfg.enableMiningSmelt);
            cfg.enableCookKill = readBool(obj, "enableCookKill", cfg.enableCookKill);
            cfg.useBlastFurnace = readBool(obj, "useBlastFurnace", cfg.useBlastFurnace);
        } catch (Exception ignored) {
            // 文件坏了就用默认值，别因为一个 JSON 崩游戏
        }
        return cfg;
    }

    private static boolean readBool(JsonObject obj, String key, boolean fallback) {
        JsonElement e = obj.get(key);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean()) {
            return fallback;
        }
        return e.getAsBoolean();
    }

    public void save() {
        Path path = filePath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
