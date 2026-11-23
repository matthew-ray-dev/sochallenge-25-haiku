package com.example.matthewray.sochallenge25;

import static org.junit.Assert.assertThrows;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

/**
 * Unit test for simple App.
 */
public class AppTest {

    //
    // Valid pattern tests
    //

    @Test
    public void convertSyllableCountLists16Syllables01() {
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        final String expectedLongBitstr = "001001001001001001001001001001001001001001001001";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists16Syllables02() {
        final List<Integer> syllableCountList = List.of(4, 5, 7);
        final String expectedLongBitstr = "100101111";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists16Syllables03() {
        final List<Integer> syllableCountList = List.of(1, 1, 1, 2, 2, 2, 3, 4);
        final String expectedLongBitstr = "001001001010010010011100";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists12Syllables01() {
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        final String expectedLongBitstr = "001001001001001001001001001001001001";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists12Syllables02() {
        final List<Integer> syllableCountList = List.of(5, 7);
        final String expectedLongBitstr = "101111";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists12Syllables03() {
        final List<Integer> syllableCountList = List.of(5, 7);
        final String expectedLongBitstr = "101111";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    //
    // Error state tests
    //

    @Test
    public void convertSyllableCountList17Syllables() {
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        assertThrows(
                "Too many syllables for valid haiku-without-first-word",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountLong17Syllables() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 17; i++) {
            sb.append("001");
        }
        final long syllableCountLong = binaryStringToUnsignedLong(sb.toString());
        assertThrows(
                "Too many syllables for valid haiku-without-first-word",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternUnsignedLongToList(syllableCountLong));
    }

    @Test
    public void convertSyllableCountList11Syllables() {
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        assertThrows(
                "Too few syllables for valid haiku-without-first-word",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountLong11Syllables() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            sb.append("001");
        }
        final long syllableCountLong = binaryStringToUnsignedLong(sb.toString());
        assertThrows(
                "Too few syllables for valid haiku-without-first-word",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternUnsignedLongToList(syllableCountLong));
    }

    @Test
    public void convertSyllableCountListBadSort() {
        final List<Integer> syllableCountList = List.of(2, 3, 2, 3, 2, 3);
        assertThrows(
                "Input list was not sorted.",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountLongBadSort() {
        // represents [2, 3, 2, 3, 2, 3]
        final long syllableCountLong = binaryStringToUnsignedLong(
                "010" + "011" + "010" + "011" + "010" + "011");
        assertThrows(
                "Input long did not represent a sorted list.",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternUnsignedLongToList(syllableCountLong));
    }

    @Test
    public void convertSyllableCountListTooBigWord() {
        final List<Integer> syllableCountList = List.of(1, 1, 1, 1, 2, 2, 8);
        assertThrows(
                "Bad syllable count (8) for a haiku-word.",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountListZeroWord() {
        final List<Integer> syllableCountList = List.of(0, 1, 1, 1, 1, 2, 2, 7);
        assertThrows(
                "Bad syllable count (0) for a haiku-word.",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountListNegativeWord() {
        final List<Integer> syllableCountList = List.of(-1, 1, 1, 1, 1, 2, 2, 7);
        assertThrows(
                "Bad syllable count (-1) for a haiku-word.",
                IllegalArgumentException.class,
                () -> App.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    private void convertSyllableCountListToLongAndBack(final List<Integer> syllableCountList,
            final String expectedLongBitstr) {
        final long expectedLong = binaryStringToUnsignedLong(expectedLongBitstr);
        final long actualLong = App.convertSyllablePatternListToUnsignedLong(syllableCountList);
        Assert.assertEquals(expectedLong, actualLong);
        final List<Integer> reconvertedList = App.convertSyllablePatternUnsignedLongToList(actualLong);
        Assert.assertEquals(syllableCountList, reconvertedList);
    }

    private long binaryStringToUnsignedLong(String s) {
        return Long.parseUnsignedLong(s, 2);
    }
}
