package com.example.matthewray.sochallenge25;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit test for AppTest.
 */
public class AppTest {
    private ByteArrayOutputStream capturedOutputStream;
    private PrintStream capturedPrintStream;
    private PrintStream originalSystemOut;

    @BeforeEach
    public void redirectOutput() {
        originalSystemOut = System.out;
        capturedOutputStream = new ByteArrayOutputStream();
        capturedPrintStream = new PrintStream(capturedOutputStream);
        System.setOut(capturedPrintStream);
    }

    @AfterEach
    public void unRedirectOutput() {
        System.setOut(originalSystemOut);
        if (capturedPrintStream != null) {
            capturedPrintStream.close();
        }
        try {
            if (capturedOutputStream != null) {
                capturedOutputStream.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        capturedPrintStream = null;
        capturedOutputStream = null;
    }

    @Test
    public void runMain() {
        unRedirectOutput();
        final String inputFileName = "words.json";
        final String inputFilePath = this.getClass().getClassLoader().getResource(inputFileName).getPath();
        for (int i = 1; i <= 200; i++) {
            System.out.println("---- i == %d ----".formatted(i));
            String[] mainArgs = new String[] { inputFilePath, Integer.toString(i) };
            App.main(mainArgs);
        }
    }

    @Test
    public void importData() {
        final String inputFileName = "words.json";
        final String inputFilePath = this.getClass().getClassLoader().getResource(inputFileName).getPath();
        List<HaikuWord> importedWords = App.importWords(inputFilePath);

        final int expectedNumWords = 200;
        final String partsOfSpeech = "NOUN|VERB|ADJECTIVE|ADVERB|CONJUNCTION|DETERMINER|INTERJECTION|PREPOSITION|PRONOUN";
        final Pattern expectedToStringPattern = Pattern.compile(
                "^HaikuWord\\[#\\d+, \"\\w+\", (?:" + partsOfSpeech + "), [1-7]\\]$");
        // ...................^id^.....^word^.......^parts of speech^...^syllables^

        assertEquals(expectedNumWords, importedWords.size());
        for (int i = 0; i < importedWords.size(); i++) {
            // System.out.println("CAPTURED LINE: " + actualOutput[i]);
            final String haikuWordStr = importedWords.get(i).toString();
            assertTrue(expectedToStringPattern.matcher(haikuWordStr).matches(),
                    "Failure on word " + i + ", \"" + haikuWordStr + "\"");
        }
    }

    private String[] getOutputLines() {
        capturedPrintStream.flush();
        final String fullOutput = capturedOutputStream.toString();
        return fullOutput.split("\r?\n");
    }
}
