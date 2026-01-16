package com.hapifyme.api.utils;

import com.github.javafaker.Faker;

public class DataGenerator {

    private static final Faker faker = new Faker();

    public static String randomEmail() { return faker.internet().emailAddress();
    }

    public static String randomFirstName() {
        return faker.name().firstName();
    }

    public static String randomLastName() {
        return faker.name().lastName();
    }

    public static String randomPassword() {
        return "Pass1234!";
    }
}
