package com.github.arrivedbog593.borderlesswindow.distance;

import com.github.arrivedbog593.borderlesswindow.config.BorderlessConfigFile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The player's list of entities and blocks that no distance slider hides
 * (see DistanceState), edited in AlwaysDrawnScreen. They are drawn as far
 * as Minecraft itself would.
 * <p>
 * An entry is an id, "minecraft:ghast", or a pattern where * stands for
 * any text: "create:*" is everything from a mod. No mod name means
 * Minecraft, as in commands. Blocks go by the block's own id
 * ("minecraft:oak_sign"). Particles are not covered.
 * <p>
 * Entries that match nothing are kept: the mod they belong to may only be
 * missing for now.
 */
public final class AlwaysDrawnList {

    /** What a list covers in the game as it is loaded now. */
    public record Matches(Set<EntityType<?>> entities, Set<Block> blocks, List<String> unknown) {
    }

    private static final Pattern SEPARATORS = Pattern.compile("[\\s,;]+");

    private static List<String> entries = List.of();

    /**
     * Resolved on first use rather than in init(), which runs before other
     * mods have registered their content; null until then.
     */
    private static Matches matches = null;

    private AlwaysDrawnList() {
    }

    /** Called once at startup with the entries loaded from disk. */
    public static void init(Collection<String> loaded) {
        entries = parse(String.join(" ", loaded));
        matches = null;
    }

    public static List<String> getEntries() {
        return entries;
    }

    public static void set(List<String> newEntries) {
        entries = List.copyOf(newEntries);
        matches = null;
        BorderlessConfigFile.saveCurrent();
    }

    public static boolean contains(Entity entity) {
        return !entries.isEmpty() && current().entities().contains(entity.getType());
    }

    public static boolean contains(BlockEntity blockEntity) {
        return !entries.isEmpty() && current().blocks().contains(blockEntity.getBlockState().getBlock());
    }

    /** Splits typed text on spaces, commas and line breaks; no repeats. */
    public static List<String> parse(String text) {
        Set<String> parsed = new LinkedHashSet<>();
        for (String entry : SEPARATORS.split(text.toLowerCase(Locale.ROOT))) {
            if (!entry.isEmpty()) {
                parsed.add(entry.indexOf(':') < 0 ? "minecraft:" + entry : entry);
            }
        }
        return List.copyOf(parsed);
    }

    /** What the entries match, among entities and blocks with a block entity. */
    public static Matches resolve(List<String> entries) {
        Set<EntityType<?>> entities = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<Block> blocks = Collections.newSetFromMap(new IdentityHashMap<>());
        List<String> unknown = new ArrayList<>();
        for (String entry : entries) {
            boolean found = entry.indexOf('*') < 0
                    ? addExact(entry, entities, blocks)
                    : addPattern(entry, entities, blocks);
            if (!found) {
                unknown.add(entry);
            }
        }
        return new Matches(entities, blocks, unknown);
    }

    private static Matches current() {
        if (matches == null) {
            matches = resolve(entries);
        }
        return matches;
    }

    /** True if the id exists, even if an earlier entry already covered it. */
    private static boolean addExact(String entry, Set<EntityType<?>> entities, Set<Block> blocks) {
        ResourceLocation id = ResourceLocation.tryParse(entry);
        if (id == null) {
            return false;
        }
        boolean found = false;
        if (BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            entities.add(BuiltInRegistries.ENTITY_TYPE.get(id));
            found = true;
        }
        Block block = BuiltInRegistries.BLOCK.containsKey(id) ? BuiltInRegistries.BLOCK.get(id) : null;
        if (block instanceof EntityBlock) {
            blocks.add(block);
            found = true;
        }
        return found;
    }

    private static boolean addPattern(String entry, Set<EntityType<?>> entities, Set<Block> blocks) {
        // Everything literal except the asterisks.
        Pattern pattern = Pattern.compile(Pattern.quote(entry).replace("*", "\\E.*\\Q"));
        boolean found = false;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (pattern.matcher(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()).matches()) {
                entities.add(type);
                found = true;
            }
        }
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof EntityBlock
                    && pattern.matcher(BuiltInRegistries.BLOCK.getKey(block).toString()).matches()) {
                blocks.add(block);
                found = true;
            }
        }
        return found;
    }
}
