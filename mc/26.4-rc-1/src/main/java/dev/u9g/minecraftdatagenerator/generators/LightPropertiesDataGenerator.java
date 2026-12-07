package dev.u9g.minecraftdatagenerator.generators;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class LightPropertiesDataGenerator implements IDataGenerator {

    private static JsonObject generateBlock(final Registry<Block> blockRegistry, final Block block) {
        final List<BlockState> blockStates = block.getStateDefinition().getPossibleStates();
        final JsonObject blockDesc = new JsonObject();
        blockDesc.addProperty("id", blockRegistry.getId(block));
        blockDesc.addProperty("name", blockRegistry.getKey(block).getPath());
        blockDesc.addProperty("minStateId", Block.getId(blockStates.getFirst()));

        final JsonArray emitLight = new JsonArray();
        final JsonArray filterLight = new JsonArray();
        boolean uniformEmission = true;
        boolean uniformFilter = true;
        final BlockState first = blockStates.getFirst();
        for (final BlockState state : blockStates) {
            emitLight.add(state.getLightEmission());
            filterLight.add(state.getLightDampening());
            uniformEmission &= state.getLightEmission() == first.getLightEmission();
            uniformFilter &= state.getLightDampening() == first.getLightDampening();
        }

        // A single value when every state agrees, otherwise one value per state from minStateId
        if (uniformEmission) {
            blockDesc.addProperty("emitLight", first.getLightEmission());
        } else {
            blockDesc.add("emitLight", emitLight);
        }
        if (uniformFilter) {
            blockDesc.addProperty("filterLight", first.getLightDampening());
        } else {
            blockDesc.add("filterLight", filterLight);
        }
        return blockDesc;
    }

    @Override
    public String getDataName() {
        return "lightProperties";
    }

    @Override
    public JsonArray generateDataJson() {
        final JsonArray result = new JsonArray();
        final Registry<Block> blockRegistry = DGU.getWorld().registryAccess().lookupOrThrow(Registries.BLOCK);
        blockRegistry.forEach(block -> result.add(generateBlock(blockRegistry, block)));
        return result;
    }
}
