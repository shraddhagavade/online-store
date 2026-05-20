package com.itk.onlinestore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonTestUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonTestUtils() {
    }

    public static long extractId(String json) throws Exception {
        JsonNode root = OBJECT_MAPPER.readTree(json);
        return root.get("id").asLong();
    }
}
