package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Processor list of 26.4 that varies the blocks of a template; only the kinds of rules that villages use. */
final class BlockRules {

    static final String NONE = "";

    private static final class Rule {

        /** Block that is replaced, or null for doors. */
        private final String input;
        private final Map<String, String> inputProperties;
        private final float probability;
        /** Block in the world that is needed, or null. */
        private final String location;
        private final TemplateBlock output;

        private Rule(JsonObject json) {
            JsonObject inputJson = json.getAsJsonObject("input_predicate");
            JsonObject locationJson = json.getAsJsonObject("location_predicate");
            Map<String, String> properties = Collections.emptyMap();
            String block = null;
            switch (getType(inputJson)) {
                case "block_match":
                case "random_block_match":
                    block = getPath(inputJson.get("block"));
                    break;
                case "blockstate_match":
                    block = getPath(
                        inputJson.getAsJsonObject("block_state")
                            .get("id"));
                    properties = getProperties(inputJson.getAsJsonObject("block_state"));
                    break;
                case "tag_match":
                    if (!"doors".equals(getPath(inputJson.get("tag")))) {
                        throw new IllegalArgumentException("Unknown block tag in " + json);
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unknown predicate in " + json);
            }
            this.input = block;
            this.inputProperties = properties;
            this.probability = inputJson.has("probability") ? inputJson.get("probability")
                .getAsFloat() : 1.0F;
            this.location = "always_true".equals(getType(locationJson)) ? null : getPath(locationJson.get("block"));
            JsonElement state = json.get("output_state");
            this.output = state.isJsonPrimitive() ? TemplateBlock.parse(state.getAsString())
                : TemplateBlock.create(
                    state.getAsJsonObject()
                        .get("id")
                        .getAsString(),
                    getProperties(state.getAsJsonObject()));
        }

        private boolean matches(TemplateBlock block, Block current, Random random) {
            return (this.input == null ? block.isDoor()
                : this.input.equals(block.name) && block.hasProperties(this.inputProperties))
                && (this.probability >= 1.0F || random.nextFloat() < this.probability)
                && (this.location == null || isLocation(current));
        }

        private boolean isLocation(Block current) {
            return "water".equals(this.location) ? current == Blocks.water || current == Blocks.flowing_water
                : "ice".equals(this.location) && current == Blocks.ice;
        }
    }

    private static final BlockRules EMPTY = new BlockRules();
    private static final Map<String, BlockRules> CACHE = new HashMap<String, BlockRules>();

    private final List<Rule> rules = new ArrayList<Rule>();

    private BlockRules() {}

    static BlockRules get(String id) {
        if (NONE.equals(id)) {
            return EMPTY;
        }
        BlockRules rules = CACHE.get(id);
        if (rules == null) {
            rules = new BlockRules();
            for (JsonElement processor : JsonData.read("worldgen/processor_list/" + id)
                .getAsJsonArray("processors")) {
                for (JsonElement rule : processor.getAsJsonObject()
                    .getAsJsonArray("rules")) {
                    rules.rules.add(new Rule(rule.getAsJsonObject()));
                }
            }
            CACHE.put(id, rules);
        }
        return rules;
    }

    private static String getType(JsonObject predicate) {
        return getPath(predicate.get("predicate_type"));
    }

    private static String getPath(JsonElement id) {
        return JsonData.stripDomain(id.getAsString());
    }

    private static Map<String, String> getProperties(JsonObject state) {
        Map<String, String> properties = new HashMap<String, String>();
        if (state.has("properties")) {
            for (Map.Entry<String, JsonElement> property : state.getAsJsonObject("properties")
                .entrySet()) {
                properties.put(
                    property.getKey(),
                    property.getValue()
                        .getAsString());
            }
        }
        return properties;
    }

    /** The first matching rule decides; a position always gives the same result. */
    TemplateBlock apply(TemplateBlock block, Block current, int x, int y, int z) {
        if (this.rules.isEmpty()) {
            return block;
        }
        Random random = new Random((long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y);
        for (Rule rule : this.rules) {
            if (rule.matches(block, current, random)) {
                return rule.output;
            }
        }
        return block;
    }
}
