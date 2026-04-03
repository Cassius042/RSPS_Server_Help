package com.zenyte.server;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.afterburner.AfterburnerModule;
import com.fasterxml.jackson.module.kotlin.KotlinModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public final class JsonUtil {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);

    private JsonUtil() {
        throw new UnsupportedOperationException();
    }

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .registerModule(new AfterburnerModule());
    private static final ObjectWriter JSON_WRITER;

    private static final ThreadLocal<Gson> gson = ThreadLocal.withInitial(() -> new GsonBuilder().create());
    private static final ThreadLocal<Gson> prettyGson = ThreadLocal.withInitial(
            () -> new GsonBuilder().setPrettyPrinting().create());

    static {
        JSON_MAPPER.registerModule(new KotlinModule.Builder().build());
        JSON_MAPPER.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        JSON_MAPPER.setVisibility(JSON_MAPPER.getSerializationConfig().
                getDefaultVisibilityChecker()
                .withFieldVisibility(JsonAutoDetect.Visibility.ANY)
                .withGetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withSetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withCreatorVisibility(JsonAutoDetect.Visibility.NONE));

        JSON_WRITER = JSON_MAPPER.writerWithDefaultPrettyPrinter();
    }

    public static <T> void toJson(final T t, final String filePath) {
        final String prettyJson = prettyGson.get().toJson(t);
        try (final BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write(prettyJson);
            bw.flush();
        } catch (final Exception e) {
            logger.error("Failed to write JSON for file path: \"" + filePath + "\"", e);
        }
    }

    public static <T> String toJson(final T t) {
        return prettyGson.get().toJson(t);
    }

    public static <T> String toSimpleJson(final T t) {
        return gson.get().toJson(t);
    }

    public static <T> T fromJsonText(final String text, final TypeToken<T> typeToken) {
        return prettyGson.get().fromJson(text, typeToken.getType());
    }

    @Deprecated
    public static <T> T fromJson(final String filePath) throws IOException {
        return fromJson(filePath, new TypeToken<>() {
        });
    }

    @Deprecated
    public static <T> T fromJson(final String filePath, final TypeToken<T> typeToken) throws IOException {
        return new Gson().fromJson(FileUtils.readFileToString(new File(filePath)), typeToken.getType());
    }

    @Deprecated
    public static <T> T fromJsonOrDefault(
            final String filePath,
            final TypeToken<T> typeToken,
            final T defaultObject
    ) throws IOException {
        if (!new File(filePath).exists()) {
            return defaultObject;
        }

        return fromJson(filePath, typeToken);
    }

    public static <T> void toJacksonJson(final T t, final String filePath) throws IOException {
        JSON_WRITER.writeValue(new File(filePath), t);
    }

    public static JsonNode fromJacksonJson(final File file) throws IOException {
        return JSON_MAPPER.readTree(file);
    }

    public static <T> T fromJacksonJson(final File file, final TypeReference<T> clazz) throws IOException {
        return fromJacksonJson(file.getPath(), clazz);
    }

    public static <T> T fromJacksonJsonString(final String json, final TypeReference<T> clazz) throws IOException {
        return JSON_MAPPER.readValue(json, clazz);
    }

    public static <T> T fromJacksonJson(final String filePath, final TypeReference<T> clazz) throws IOException {
        return JSON_MAPPER.readValue(new File(filePath), clazz);
    }


    public static Gson pretty() {
        return prettyGson.get();
    }

    public static Gson normal() {
        return gson.get();
    }

}
