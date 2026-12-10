package utils;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
public class JsonUtils {
    private static final Gson GSON = new Gson();
    public static JsonObject readJsonFile(String resourcePath) throws IOException {
        try (InputStream input = JsonUtils.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new FileNotFoundException("JSON resource not found: " + resourcePath);
            }
            try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                JsonElement json = JsonParser.parseReader(reader);
                if (json == null || !json.isJsonObject()) {
                    throw new IOException("JSON resource must contain an object: " + resourcePath);
                }
                return json.getAsJsonObject();
            }
        }
    }
    public static JsonArray readJsonArrayFile(String resourcePath) throws IOException {
        try (InputStream input = JsonUtils.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new FileNotFoundException("JSON resource not found: " + resourcePath);
            }
            try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                JsonElement json = JsonParser.parseReader(reader);
                if (json == null || !json.isJsonArray()) {
                    throw new IOException("JSON resource must contain an array: " + resourcePath);
                }
                return json.getAsJsonArray();
            }
        }
    }
    public static Object[][] jsonArrayToDataProvider(JsonArray jsonArray) {
        if (jsonArray == null) {
            throw new IllegalArgumentException("JSON array cannot be null");
        }
        Object[][] data = new Object[jsonArray.size()][1];
        for (int i = 0; i < jsonArray.size(); i++) {
            data[i][0] = jsonArray.get(i).isJsonObject()
                    ? jsonArray.get(i).getAsJsonObject()
                    : GSON.fromJson(jsonArray.get(i), Object.class);
        }
        return data;
    }
    public static Object[][] readJsonArrayData(String resourcePath) throws IOException {
        return jsonArrayToDataProvider(readJsonArrayFile(resourcePath));
    }
    public static void updateJsonValue(JsonObject jsonObject, String key, Object value) {
        if (jsonObject == null) {
            throw new IllegalArgumentException("JSON object cannot be null");
        }
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("JSON key cannot be null or blank");
        }
        jsonObject.add(key, GSON.toJsonTree(value));
    }
    public static void updateJsonArrayValue(JsonArray jsonArray, int index, Object value) {
        if (jsonArray == null) {
            throw new IllegalArgumentException("JSON array cannot be null");
        }
        if (index < 0 || index >= jsonArray.size()) {
            throw new IndexOutOfBoundsException(
                    "JSON array index " + index + " is outside size " + jsonArray.size());
        }
        jsonArray.set(index, GSON.toJsonTree(value));
    }
}
