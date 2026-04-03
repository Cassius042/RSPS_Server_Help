package com.zenyte.plugins.events;

import com.zenyte.plugins.Event;
import mgi.types.config.items.ItemDefinitions;

import java.util.Objects;

/**
 * @author Kris | 27/07/2019 06:57
 * @author Jire
 */
public final class ItemDefinitionsLoadedEvent implements Event {

    private final ItemDefinitions itemDefinitions;

    public ItemDefinitionsLoadedEvent(ItemDefinitions itemDefinitions) {
        this.itemDefinitions = itemDefinitions;
    }

    public ItemDefinitions getItemDefinitions() {
        return itemDefinitions;
    }

    @Override
    public String toString() {
        return "ItemDefinitionsLoadedEvent()";
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof ItemDefinitionsLoadedEvent;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(itemDefinitions);
    }

}
