package net.dawkmeow.myshi.item;

import net.dawkmeow.myshi.Myshi;
import net.dawkmeow.myshi.item.custom.EarthChargerItem;
import net.dawkmeow.myshi.item.custom.FireChargerItem;
import net.dawkmeow.myshi.item.custom.WindChargerItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class ModItems {

    private ModItems() {}

    public static Item WIND_CHARGER =
            register("wind_charger", new WindChargerItem(new Item.Settings().maxCount(1).maxDamage(250).rarity(Rarity.EPIC)));
    public static Item FIRE_CHARGER =
            register("fire_charger", new FireChargerItem(new Item.Settings().maxCount(1).maxDamage(250).rarity(Rarity.EPIC)));;
    public static Item EARTH_CHARGER =
            register("earth_charger", new EarthChargerItem(new Item.Settings().maxCount(1).maxDamage(250).rarity(Rarity.EPIC)));

    public static <T extends Item> T register(String path, T item) {
        return Registry.register(Registries.ITEM, new Identifier(Myshi.MOD_ID, path), item);
    }

    public static void initialize(){
    }
}
