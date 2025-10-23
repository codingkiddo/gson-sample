package com.codingkiddo.gsonsample;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class App {
    public static class User {
        public String name;
        public int age;
        @SerializedName("is_admin")
        public boolean admin;
        public OffsetDateTime createdAt;

        public User() {}

        public User(String name, int age, boolean admin) {
            this.name = name;
            this.age = age;
            this.admin = admin;
            this.createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }

    public static void main(String[] args) {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX")
                .create();

        User u = new User("Vinod", 30, true);
        String json = gson.toJson(u);
        System.out.println(json);

        User back = gson.fromJson(json, User.class);
        System.out.println("Back -> name=" + back.name + ", age=" + back.age + ", admin=" + back.admin);
    }
}
