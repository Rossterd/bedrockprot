package nl.rossk.bedrockprot;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonRetractEvent;
import world.bentobox.bentobox.api.addons.Addon;
import world.bentobox.bskyblock.BSkyBlock;

import java.util.logging.Logger;

public class BedrockProtAddon extends Addon implements Listener {
    int offsetX;
    int offsetZ;
    int islandDistance;
    int height;
    BSkyBlock bSkyBlock;
    private Logger logger;

    @Override
    public void onEnable() {
        logger = getLogger();

        this.bSkyBlock = (BSkyBlock) getPlugin()
                .getAddonsManager().getGameModeAddons().stream()
                .filter(addon -> addon.getDescription().getName()
                .equalsIgnoreCase("bskyblock")).findFirst().orElse(null);

        if (bSkyBlock == null) {
            logger.warning("Could not find required addon BSkyblock. Addon disabled.");
            return;
        }

        offsetX = bSkyBlock.getSettings().getIslandXOffset();
        offsetZ = bSkyBlock.getSettings().getIslandZOffset();
        islandDistance = bSkyBlock.getSettings().getIslandDistance();
        height = bSkyBlock.getSettings().getIslandHeight();

        this.registerListener(this);

        logger.info("BedrockProt Addon successfully enabled.");
    }

    @Override
    public void onDisable() {

    }

    // Until https://github.com/PaperMC/Paper/pull/12985 is merged this will only prevent regular pistons from breaking the bedrock.
    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent event) {
        // var pistonHead = event.getBlock().getRelative(event.getDirection().getOppositeFace()); // The direction is also bugged. will need to be inverted after merge.
        var pistonHead = event.getBlock().getRelative(event.getDirection());
        if (
            pistonHead.getType() == Material.BEDROCK
                && pistonHead.getLocation().getBlockY() == height
                && pistonHead.getLocation().getBlockX() % islandDistance == offsetX
                && pistonHead.getLocation().getBlockZ() % islandDistance == offsetZ
                && bSkyBlock.inWorld(pistonHead.getLocation().getWorld())
        ) {
            event.setCancelled(true);
        }
    }
}
