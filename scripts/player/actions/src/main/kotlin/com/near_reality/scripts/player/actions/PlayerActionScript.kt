package com.near_reality.scripts.player.actions

import com.near_reality.game.world.entity.player.PlayerActionPlugin
import com.near_reality.scripts.player.PlayerScript

/**
 * @author Stan van der Bend
 */
abstract class PlayerActionScript : PlayerActionPlugin(), PlayerScript {

    private var handleBody: (() -> Unit)? = null

    fun handle(body: () -> Unit) {
        handleBody = body
    }

    override fun handle() =
        handleBody?.invoke() ?: Unit


    operator fun String.invoke(handle: Context.() -> Boolean) {
        bind(this) { player, npc ->
            Context(player, npc).handle()
        }
    }

}
