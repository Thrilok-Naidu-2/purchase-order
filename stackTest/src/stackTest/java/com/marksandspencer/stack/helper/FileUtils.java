package com.marksandspencer.stack.helper;

import com.fasterxml.jackson.databind.JsonNode;

import java.net.URL;

import static com.marksandspencer.stack.helper.JsonUtil.getJsonTreeFromUri;

public class FileUtils {

    private FileUtils() {
        throw new IllegalStateException("FileUtils");
    }

    public static URL getURL(final String fileName) {
        return FileUtils.class.getClassLoader().getResource(fileName);
    }

    public static JsonNode getJsonFromFile(final String fileName) {
        final URL url = FileUtils.getURL(fileName);
        return getJsonTreeFromUri(url);
    }

}
