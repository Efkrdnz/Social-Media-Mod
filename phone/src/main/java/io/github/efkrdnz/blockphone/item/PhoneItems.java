package io.github.efkrdnz.blockphone.item;

import io.github.efkrdnz.blockphone.BlockPhone;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class PhoneItems {
    public static final Item PHONE = Registry.register(
            Registries.ITEM, BlockPhone.id("phone"), new PhoneItem(new Item.Settings().maxCount(1)));

    private PhoneItems() {
    }

    /** Called once from the mod initializer; loading this class registers the items. */
    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(PHONE));
    }
}
