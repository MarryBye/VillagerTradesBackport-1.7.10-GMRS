package com.marrybye.villagertradesbackport.client.renderer;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.ResourceLocation;

import com.google.common.base.Charsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Reads the block models of 26.4 from assets/villagertradesbackport/models/block. Blocks load their models together
 * with their icons, so resource packs can replace both.
 */
@SideOnly(Side.CLIENT)
public final class BlockModels {

    private static final Map<String, BlockModel> MODELS = new HashMap<String, BlockModel>();

    private BlockModels() {}

    /** The model, or an empty one when its file is missing or broken. */
    public static BlockModel get(String name) {
        BlockModel model = MODELS.get(name);
        return model != null ? model : BlockModel.EMPTY;
    }

    public static void load(IIconRegister register, String name) {
        Map<String, String> textures = new HashMap<String, String>();
        JsonArray elements = null;
        try {
            for (String file = name; file != null;) {
                JsonObject json = read(file);
                if (json.has("textures")) {
                    for (Map.Entry<String, JsonElement> texture : json.getAsJsonObject("textures")
                        .entrySet()) {
                        String value = texture.getValue()
                            .getAsString();
                        // Templates repeat the names of textures that the model has to give.
                        if (!textures.containsKey(texture.getKey()) && !value.equals("#" + texture.getKey())) {
                            textures.put(texture.getKey(), value);
                        }
                    }
                }
                if (elements == null && json.has("elements")) {
                    elements = json.getAsJsonArray("elements");
                }
                String parent = json.has("parent") ? getName(
                    json.get("parent")
                        .getAsString())
                    : null;
                file = elements == null || parent != null && parent.startsWith("template_") ? parent : null;
            }
            MODELS.put(name, new BlockModel(elements, textures, register));
        } catch (IOException | JsonParseException | IllegalStateException e) {
            MODELS.remove(name);
            VillagerTradesBackport.LOG.error("Cannot read the block model " + name, e);
        }
    }

    private static JsonObject read(String name) throws IOException {
        ResourceLocation location = new ResourceLocation(
            VillagerTradesBackport.MODID,
            "models/block/" + name + ".json");
        try (Reader reader = new InputStreamReader(
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(location)
                .getInputStream(),
            Charsets.UTF_8)) {
            return new JsonParser().parse(reader)
                .getAsJsonObject();
        }
    }

    /** Name without the domain and the folder. */
    static String getName(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }
}
