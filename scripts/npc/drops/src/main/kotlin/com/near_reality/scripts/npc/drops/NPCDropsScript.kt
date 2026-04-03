package com.near_reality.scripts.npc.drops

import com.near_reality.scripts.npc.NPCScript
import com.zenyte.game.world.entity.npc.drop.matrix.NPCDrops
import com.zenyte.plugins.InitPlugin
import com.zenyte.plugins.PluginPriority

/**
 * @author Jire
 */
@PluginPriority(1_000)
@Deprecated("Use NPCDropTableScript")
abstract class NPCDropsScript : NPCScript, InitPlugin {

    operator fun Int.invoke(
        weight: Int = 0,
        @Suppress("DEPRECATION") build: DropTableBuilder.() -> Unit
    ) {
        @Suppress("DEPRECATION") val table = DropTableBuilder(this, weight)
            .apply(build)
            .buildTable()
        NPCDrops.initDropTable(table)
    }

}
