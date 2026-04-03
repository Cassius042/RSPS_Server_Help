package com.zenyte.tools.wikia;

import com.google.common.io.Files;
import com.zenyte.game.parser.impl.NPCCombatDefinitionsLoader;
import com.zenyte.game.world.entity.npc.OldNPCCombatDefinitions;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import mgi.Indice;
import mgi.types.config.npcs.NPCDefinitions;
import mgi.utilities.CollectionUtils;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

public final class NPCCombatDefinitionsExtractor {

    private static final Logger log = LoggerFactory.getLogger(NPCCombatDefinitionsExtractor.class);

    private static final Int2ObjectMap<String> requiredNpcs =
            new Int2ObjectOpenHashMap<>();

    private static final Int2ObjectMap<OldNPCCombatDefinitions> dumpedDefinitions =
            new Int2ObjectOpenHashMap<>();

    public static void main(final String... args) {
        try {
            System.out.println("Archiving the existing combat definitions.");
            File archiveDir = new File("data/npcs/archive");
            if (!archiveDir.exists()) {
                archiveDir.mkdirs();
            }
            Files.copy(new File("data/npcs/combatDefinitions.json"),
                    new File("data/npcs/archive/combatdefinitions"
                            + LocalDateTime.now().toString().replaceAll(":", ".") + ".json"));
            System.out.println("Successfully archived the existing combat definitions.");
        } catch (final IOException e1) {
            System.err.println("Failure to archive existing combat definitions! Aborting.");
            e1.printStackTrace();
            return;
        }
        //Game.load();
        //CacheUtil.loadCache();
        NPCCombatDefinitionsLoader.loadCombatDefinitions();
        for (int i = 0; i < CollectionUtils.getIndiceSize(Indice.NPC_DEFINITIONS); i++) {
            final NPCDefinitions defs = NPCDefinitions.get(i);
            if (!defs.containsOption("Attack")) continue;
            if (NPCCombatDefinitionsLoader.get(i) != null) continue;
            requiredNpcs.put(i, defs.getName());
        }
        System.err.println("Attempting to dump " + requiredNpcs.size() + " npcs.");
        for (final Int2ObjectMap.Entry<String> entry : requiredNpcs.int2ObjectEntrySet()) {
            final int key = entry.getIntKey();
            if (dumpedDefinitions.containsKey(key)) {
                NPCCombatDefinitionsLoader.DEFINITIONS.put(key, dumpedDefinitions.get(key));
                return;
            }
            final OldNPCCombatDefinitions defs = new OldNPCCombatDefinitions(key);
            defs.setAttackAnim(null);
            defs.setBlockAnim(null);
            defs.setDeathAnim(null);
            extract(key, entry.getValue(), defs);
            dumpedDefinitions.put(key, defs);
            NPCCombatDefinitionsLoader.DEFINITIONS.put(key, defs);
        }

        NPCCombatDefinitionsLoader.save();
        System.err.println("Finished updating NPC definitions.");
    }

    public static void extract(final int id, final String name, final OldNPCCombatDefinitions defs) {
        try {
            final long startTime = System.currentTimeMillis();

            final String formattedName = name.replace(' ', '_');
            final URL url = new URI("https://oldschoolrunescape.wikia.com/wiki/" + formattedName).toURL();

            final Document doc = Jsoup.connect(url.toString()).get();

            final Element table = doc.select("table[class=wikitable infobox]").first();
            if (table == null) return;
            final Elements rows = table.select("tr");

            for (final Element row : rows) {
                String key = row.select("th")
                        .text()
                        .replace(" ", "");
                Object value = row.select("td")
                        .text()
                        .replace(" ", "");

                final String keyTrimmed = key.trim();
                if (keyTrimmed.isEmpty()) continue;

                if (key.contains("Combat info")) continue;

                if (keyTrimmed.contains("Attack Styles")) {
                    value = row.nextElementSibling()
                            .text();
                }

                try {
                    if (key.equalsIgnoreCase("attack speed")) {
                        value = rows.select("img[alt^=Monster attack speed]")
                                .first()
                                .attr("alt")
                                .toLowerCase()
                                .replaceAll("monster attack speed", "")
                                .trim();
                    }
                } catch (final NullPointerException e) {
                    value = "0";
                }

                if (keyTrimmed.contains("Combat stats")
                        || keyTrimmed.contains("Aggressive stats")
                        || keyTrimmed.contains("Defensive stats")
                        || keyTrimmed.contains("Other bonuses")) {
                    value = row.nextElementSibling()
                            .nextElementSibling()
                            .select("td")
                            .stream()
                            .map(Element::text)
                            .collect(Collectors.toList());
                }

                final String valueTrimmed = value.toString().trim();
                if (valueTrimmed.isEmpty()) continue;

                defs.setId(id);
                defs.parseTableRow(key, value);
            }

            System.out.println("\nName: " + name + "\nURL: " + url + "\n");

            System.out.println("\nParsed in " + (System.currentTimeMillis() - startTime) + "ms");
        } catch (final HttpStatusException ignored) {
        } catch (final SocketTimeoutException e) {
            extract(id, name, defs);// connection timed out, lets try again
        } catch (final Exception e) {
            log.error("", e);
        }
    }

}
