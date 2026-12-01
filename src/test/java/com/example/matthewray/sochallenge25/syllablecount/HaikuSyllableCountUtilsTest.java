package com.example.matthewray.sochallenge25.syllablecount;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

/**
 * Unit test for HaikuSyllableCountUtils.
 */
public class HaikuSyllableCountUtilsTest {

    //
    // Check-pattern-validity tests - INCLUDING first word
    //

    @Test
    public void checkSyllableCountValidity17Syllables() {
        final List<Integer> sCounts = List.of(2, 2, 2, 2, 3, 3, 3);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    @Test
    public void checkSyllableCountValidity17SyllablesMinWords() {
        final List<Integer> sCounts = List.of(7, 5, 5);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    @Test
    public void checkSyllableCountValidity17SyllablesMaxWords() {
        final List<Integer> sCounts = List.of(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    @Test
    public void checkSyllableCountValidity17SyllablesDifferentSorts() {
        final List<Integer> sCounts01 = List.of(2, 2, 2, 2, 3, 3, 3);
        final List<Integer> sCounts02 = List.of(3, 3, 3, 2, 2, 2, 2);
        final List<Integer> sCounts03 = List.of(2, 3, 2, 2, 3, 2, 3);
        final List<Integer> sCounts04 = List.of(2, 2, 2, 3, 3, 3, 2);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts01));
        assertEquals(17, sumIntList(sCounts02));
        assertEquals(17, sumIntList(sCounts03));
        assertEquals(17, sumIntList(sCounts04));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts01));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts02));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts03));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts04));
    }

    @Test
    public void checkSyllableCountValidity17SyllablesBadPattern() {
        // Has 17 syllables, but cannot form the 5-7-5 pattern.
        final List<Integer> sCounts = List.of(2, 2, 2, 4, 2, 2, 3);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    @Test
    public void checkSyllableCountValidity16Syllables() {
        final List<Integer> sCounts = List.of(1, 2, 2, 2, 3, 3, 3);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    @Test
    public void checkSyllableCountValidity18Syllables() {
        final List<Integer> sCounts = List.of(1, 2, 2, 2, 2, 3, 3, 3);
        // sanity-check the test itself
        assertEquals(18, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    @Test
    public void checkSyllableCountValidityTooBigWord() {
        final List<Integer> sCounts = List.of(2, 2, 2, 3, 8);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPattern(sCounts));
    }

    //
    // Check-pattern-validity tests - EXCLUDING first word
    //

    @Test
    public void checkExcludingFirstWordSyllableCountValidity16Syllables() {
        final List<Integer> sCounts = List.of(1, 2, 2, 2, 3, 3, 3);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity12Syllables() {
        final List<Integer> sCounts = List.of(1, 1, 2, 2, 3, 3);
        // sanity-check the test itself
        assertEquals(12, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity16SyllablesMinWords() {
        final List<Integer> sCounts = List.of(7, 4, 5);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity12SyllablesMinWords() {
        final List<Integer> sCounts = List.of(7, 5);
        // sanity-check the test itself
        assertEquals(12, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity16SyllablesMaxWords() {
        final List<Integer> sCounts = List.of(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity12SyllablesMaxWords() {
        final List<Integer> sCounts = List.of(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        // sanity-check the test itself
        assertEquals(12, sumIntList(sCounts));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity16SyllablesDifferentSorts() {
        final List<Integer> sCounts01 = List.of(1, 2, 2, 2, 3, 3, 3);
        final List<Integer> sCounts02 = List.of(3, 3, 3, 2, 2, 2, 1);
        final List<Integer> sCounts03 = List.of(1, 3, 2, 2, 3, 2, 3);
        final List<Integer> sCounts04 = List.of(2, 3, 2, 3, 2, 1, 3);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts01));
        assertEquals(16, sumIntList(sCounts02));
        assertEquals(16, sumIntList(sCounts03));
        assertEquals(16, sumIntList(sCounts04));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts01));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts02));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts03));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts04));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity12SyllablesDifferentSorts() {
        final List<Integer> sCounts01 = List.of(1, 1, 2, 2, 3, 3);
        final List<Integer> sCounts02 = List.of(3, 3, 2, 2, 1, 1);
        final List<Integer> sCounts03 = List.of(2, 3, 2, 1, 3, 1);
        final List<Integer> sCounts04 = List.of(2, 1, 2, 1, 3, 3);
        // sanity-check the test itself
        assertEquals(12, sumIntList(sCounts01));
        assertEquals(12, sumIntList(sCounts02));
        assertEquals(12, sumIntList(sCounts03));
        assertEquals(12, sumIntList(sCounts04));
        //
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts01));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts02));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts03));
        assertTrue(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts04));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity16SyllablesBadPattern01() {
        // Has 16 syllables. Cannot form the 5-7-5 pattern after adding a 1-syllable
        // word anywhere.
        final List<Integer> sCounts = List.of(3, 3, 4, 3, 3);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity16SyllablesBadPattern02() {
        // Has 16 syllables. Cannot form the 5-7-5 pattern after adding a 1-syllable
        // word in the starting position, but COULD if it was in a different position.
        final List<Integer> sCounts = List.of(2, 3, 3, 2, 3, 3);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity12SyllablesBadPattern() {
        // Has 12 syllables, but cannot form the 5-7-5 pattern after adding a 5-syllable
        // word in any position.
        final List<Integer> sCounts = List.of(2, 2, 2, 2, 2, 2);
        // sanity-check the test itself
        assertEquals(12, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity13SyllablesBadPattern() {
        // Has 13 syllables. Cannot form the 5-7-5 pattern after adding a 4-syllable
        // word in the first position, but COULD if it was in another position.
        final List<Integer> sCounts = List.of(3, 5, 5);
        // sanity-check the test itself
        assertEquals(13, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity11Syllables() {
        final List<Integer> sCounts = List.of(1, 1, 2, 2, 2, 3);
        // sanity-check the test itself
        assertEquals(11, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidity17Syllables() {
        final List<Integer> sCounts = List.of(1, 1, 2, 2, 2, 3, 3, 3);
        // sanity-check the test itself
        assertEquals(17, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    @Test
    public void checkExcludingFirstWordSyllableCountValidityTooBigWord() {
        final List<Integer> sCounts = List.of(1, 2, 2, 3, 8);
        // sanity-check the test itself
        assertEquals(16, sumIntList(sCounts));
        //
        assertFalse(HaikuSyllableCountUtils.isValidSyllableCountPatternExcludingFirstWord(sCounts));
    }

    //
    // Valid pattern construction tests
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
    public void convertSyllableCountLists17Syllables01() {
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        final String expectedLongBitstr = "001001001001001001001001001001001001001001001001001";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists17Syllables02() {
        final List<Integer> syllableCountList = List.of(5, 5, 7);
        final String expectedLongBitstr = "101101111";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountLists17Syllables03() {
        final List<Integer> syllableCountList = List.of(1, 1, 2, 2, 2, 2, 3, 4);
        final String expectedLongBitstr = "001001010010010010011100";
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

    @Test
    public void convertSyllableCountList18Syllables() {
        // We used to expect >17 syllables to throw an error, but we no longer do
        // that particular sanity check so deep in the class anymore.
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        final String expectedLongBitstr = "001001001001001001001001001001001001001001001001001001";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountList11Syllables() {
        // We used to expect <12 syllables to throw an error, but we no longer do
        // that particular sanity check so deep in the class anymore.
        final List<Integer> syllableCountList = List.of(
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        final String expectedLongBitstr = "001001001001001001001001001001001";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    @Test
    public void convertSyllableCountListUnsorted() {
        // We used to expect unsorted to throw an error, but we no longer do
        // that particular sanity check so deep in the class anymore.
        final List<Integer> syllableCountList = List.of(2, 3, 2, 3, 2, 3);
        final String expectedLongBitstr = "010011010011010011";
        convertSyllableCountListToLongAndBack(syllableCountList, expectedLongBitstr);
    }

    //
    // Error state tests
    //

    @Test
    public void convertSyllableCountList22Words() {
        final List<Integer> syllableCountList = new ArrayList<>(22);
        for (int i = 0; i < 22; i++) {
            syllableCountList.add(i, 1);
        }
        // sanity-check the test itself
        assertEquals(22, sumIntList(syllableCountList));
        //
        assertThrowsWithExpectedMessage(
                IllegalArgumentException.class,
                "List too long",
                () -> HaikuSyllableCountUtils.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountListTooBigWord() {
        final List<Integer> syllableCountList = List.of(1, 1, 1, 1, 2, 2, 8);
        assertThrowsWithExpectedMessage(
                IllegalArgumentException.class,
                "Value in list (8) is <1 or >7",
                () -> HaikuSyllableCountUtils.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountListZeroWord() {
        final List<Integer> syllableCountList = List.of(0, 1, 1, 1, 1, 2, 2, 7);
        assertThrowsWithExpectedMessage(
                IllegalArgumentException.class,
                "Value in list (0) is <1 or >7",
                () -> HaikuSyllableCountUtils.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    @Test
    public void convertSyllableCountListNegativeWord() {
        final List<Integer> syllableCountList = List.of(-1, 1, 1, 1, 1, 2, 2, 7);
        assertThrowsWithExpectedMessage(
                IllegalArgumentException.class,
                "Value in list (-1) is <1 or >7",
                () -> HaikuSyllableCountUtils.convertSyllablePatternListToUnsignedLong(syllableCountList));
    }

    private void convertSyllableCountListToLongAndBack(final List<Integer> syllableCountList,
            final String expectedLongBitstr) {
        final long expectedLong = binaryStringToUnsignedLong(expectedLongBitstr);
        final long actualLong = HaikuSyllableCountUtils.convertSyllablePatternListToUnsignedLong(syllableCountList);
        Assert.assertEquals(expectedLong, actualLong);
        final List<Integer> reconvertedList = HaikuSyllableCountUtils
                .convertSyllablePatternUnsignedLongToList(actualLong);
        Assert.assertEquals(syllableCountList, reconvertedList);
    }

    private long binaryStringToUnsignedLong(String s) {
        return Long.parseUnsignedLong(s, 2);
    }

    private <T extends Throwable> T assertThrowsWithExpectedMessage(final Class<T> expectedThrowable,
            final String expectedThrowableMessage, final ThrowingRunnable runnable) {
        T actualThrown = assertThrows(expectedThrowable, runnable);
        assertEquals(expectedThrowableMessage, actualThrown.getMessage());
        return actualThrown;
    }

    private int sumIntList(List<Integer> intList) {
        return intList.stream().reduce(0, (a, b) -> a + b).intValue();
    }
}
