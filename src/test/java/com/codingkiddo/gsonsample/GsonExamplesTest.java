package com.codingkiddo.gsonsample;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;

class GsonExamplesTest {

    static class User {
        String name;
        int age;
        @SerializedName("is_admin") boolean admin;
        @Override public String toString() { return name + "(" + age + ")"; }
    }

    @Test
    void objectToJsonAndBack() {
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

        User u = new User();
        u.name = "Vinod";
        u.age = 30;
        u.admin = true;

        String json = gson.toJson(u);
        assertTrue(json.contains("Vinod"));

        User u2 = gson.fromJson(json, User.class);
        assertEquals(u.name, u2.name);
        assertEquals(u.age, u2.age);
        assertTrue(u2.admin);
    }

    @Test
    void listOfUsersViaTypeToken() {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<User>>(){}.getType();
        List<User> users = gson.fromJson("[{\"name\":\"A\" ,\"age\":1,\"is_admin\":false},{\"name\":\"B\",\"age\":2,\"is_admin\":true}]", listType);
        assertEquals(2, users.size());
        assertEquals("B", users.get(1).name);
    }

    @Test
    void treeModelAndUnknownSchema() {
        String json = "{\"meta\":{\"total\":2},\"data\":[{\"id\":1,\"v\":\"x\"},{\"id\":2,\"v\":\"y\"}]}";
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        assertEquals(2, root.getAsJsonObject("meta").get("total").getAsInt());
        JsonArray arr = root.getAsJsonArray("data");
        assertEquals("y", arr.get(1).getAsJsonObject().get("v").getAsString());
    }

    @Test
    void customTypeAdapterForBigDecimal() {
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(BigDecimal.class, new MoneyAdapter())
                .create();
        BigDecimal amount = new BigDecimal("1234.50");
        String json = gson.toJson(amount);
        assertEquals("1234.50", JsonParser.parseString(json).getAsString());

        BigDecimal back = gson.fromJson("1234.50", BigDecimal.class);
        assertEquals(amount, back);
    }

    static class Account {
        @Expose String username;
        @Expose(serialize = false) String internalOnly;
        transient String password;
    }

    @Test
    void exclusionWithExposeAndTransient() {
        Gson gson = new GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .create();

        Account a = new Account();
        a.username = "vinod";
        a.internalOnly = "server-only";
        a.password = "secret";

        String json = gson.toJson(a);
        assertTrue(json.contains("vinod"));
        assertFalse(json.contains("server-only"));
        assertFalse(json.contains("secret"));
    }

    @Test
    void streamingLargeArrayFromResource() {
        Gson gson = new Gson();
        List<User> got = new ArrayList<>();

        try (JsonReader r = new JsonReader(new InputStreamReader(
                getClass().getResourceAsStream("/users.json"), StandardCharsets.UTF_8))) {
            r.beginArray();
            while (r.hasNext()) {
                User u = gson.fromJson(r, User.class);
                got.add(u);
            }
            r.endArray();
        } catch (Exception e) {
            fail(e);
        }

        assertEquals(3, got.size());
        assertEquals("Charlie", got.get(2).name);
    }

    @Test
    void strictnessExample() {
        // Demonstrate the newer Strictness API (available since Gson 2.11+)
        Gson gson = new GsonBuilder()
                .setStrictness(Strictness.STRICT)
                .create();
        String valid = "{\"a\":1}";
        Map<String, Object> m = gson.fromJson(valid, new TypeToken<Map<String, Object>>(){}.getType());
        assertEquals(1.0, m.get("a")); // Gson parses numbers as Double by default
    }
}
