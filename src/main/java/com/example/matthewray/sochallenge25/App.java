package com.example.matthewray.sochallenge25;

import java.io.File;
import java.util.List;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Hello world!
 *
 */
public class App {

    public static void main(String[] args) {
        final String haikuWordsFilename = args[0];
        List<HaikuWord> allWords = importWords(haikuWordsFilename);
    }

    static List<HaikuWord> importWords(String filepath) {
        final ObjectMapper mapper = JsonMapper.builder().build();
        return mapper.readValue(
                new File(filepath), new TypeReference<List<HaikuWord>>() {});
    }
}
