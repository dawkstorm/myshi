package net.dawkmeow.myshi;

import net.dawkmeow.myshi.item.ModItems;
import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Myshi implements ModInitializer {
	public static final String MOD_ID = "myshi";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		LOGGER.info("fumo power RAAAAAAGH");
		ModItems.initialize();
	}
}