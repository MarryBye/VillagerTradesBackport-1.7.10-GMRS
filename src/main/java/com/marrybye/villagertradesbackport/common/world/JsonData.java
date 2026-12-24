package com.marrybye.villagertradesbackport.common.world;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Data files of 26.4 in the mod jar. */
final class JsonData {

    private JsonData() {}

    static boolean exists(String path) {
        return JsonData.class.getResource(getFile(path)) != null;
    }

    private static String getFile(String path) {
        return "/assets/villagertradesbackport/" + path + ".json";
    }

    /** @param path path in the assets of the mod without extension */
    static JsonObject read(String path) {
        String file = getFile(path);
        try (InputStream stream = JsonData.class.getResourceAsStream(file)) {
            if (stream == null) {
                throw new IOException("Missing " + file);
            }
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            return new JsonParser().parse(reader)
                .getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Broken mod jar", e);
        }
    }

    static String stripDomain(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
