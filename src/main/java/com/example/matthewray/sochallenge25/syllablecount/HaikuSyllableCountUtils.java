package com.example.matthewray.sochallenge25.syllablecount;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;

import com.example.matthewray.graph.Graph;
import com.example.matthewray.graph.Graph.Node;
import com.example.matthewray.sochallenge25.HaikuWord;

public class HaikuSyllableCountUtils {
    private static final int NUM_HAIKU_LINES = 3;
    // "SCOUNT" stands for "syllable count"
    private static final int LINE_ONE_SCOUNT = 5;
    private static final int LINE_TWO_SCOUNT = 7;
    private static final int LINE_THREE_SCOUNT = 5;
    private static final int MAX_LINE_SCOUNT = LINE_TWO_SCOUNT;
    /** Number of syllables in a valid haiku */
    public static final int TOTAL_SCOUNT = LINE_ONE_SCOUNT + LINE_TWO_SCOUNT + LINE_THREE_SCOUNT;
    private static final int[] TOTAL_SCOUNTS_EXCLUDING_FIRST_WORD = new int[] {
            TOTAL_SCOUNT - 5,
            TOTAL_SCOUNT - 4,
            TOTAL_SCOUNT - 3,
            TOTAL_SCOUNT - 2,
            TOTAL_SCOUNT - 1
    };
    /**
     * First line without first word is 0-5 syllables, then 7 and 5 for the
     * remaining lines. But we don't need to try to "fit" words into a 0-syllable
     * "space", so we can leave that out. So it's {1, 2, 3, 4, 5, 7}.
     */
    private static final int[] VALID_LINE_SCOUNTS_EXCLUDING_FIRST_WORD = new int[] { 1, 2, 3, 4, 5, 7 };
    private static final int BITMAP_BITS_PER_UNIT = 3;
    private static final int BITMAPPED_LONG_MAX_CAPACITY = Long.SIZE / BITMAP_BITS_PER_UNIT;
    /** i.e. 7L, or in bits, 00000...00111. */
    private static final long BITMAP_BITMASK = (~0L) >>> (Long.SIZE - BITMAP_BITS_PER_UNIT);

    private static final long[] VALID_SORTED_SYLLABLE_PATTERNS_INCLUDING_FIRST_WORD;
    private static final long[] VALID_SORTED_SYLLABLE_PATTERNS_AFTER_FIRST_WORD;
    private static final Map<Long, List<Integer>> COMPRESSED_SORTED_PATTERN_TO_REPRESENTATIVE_ACTUAL_PATTERN;
    static {
        final Map<Integer, List<List<Integer>>> sCountPatternsByTotal = buildHaikuSyllablePatternsAfterOrIncludingFirstWord();
        final List<List<Integer>> fullLengthSCountPatterns = sCountPatternsByTotal.get(TOTAL_SCOUNT);
        final Map<Integer, List<List<Integer>>> shorterSCountPatterns = new HashMap<>(sCountPatternsByTotal);
        shorterSCountPatterns.remove(TOTAL_SCOUNT);

        final int numFullLengthPatterns = fullLengthSCountPatterns.size();
        final int numShorterPatterns = shorterSCountPatterns.values().stream()
                .map(patternsGroup -> patternsGroup.size())
                .reduce(0, (a, b) -> a + b);
        VALID_SORTED_SYLLABLE_PATTERNS_INCLUDING_FIRST_WORD = new long[numFullLengthPatterns];
        VALID_SORTED_SYLLABLE_PATTERNS_AFTER_FIRST_WORD = new long[numShorterPatterns];

        final Map<Long, List<Integer>> sortedToUnsorted = new HashMap<>();
        int i = 0;
        for (List<Integer> pattern : fullLengthSCountPatterns) {
            final List<Integer> sortedPattern = new ArrayList<>(pattern);
            sortedPattern.sort(Integer::compareUnsigned);
            final long compressedSorted = convertSyllablePatternListToUnsignedLong(sortedPattern);
            VALID_SORTED_SYLLABLE_PATTERNS_INCLUDING_FIRST_WORD[i] = compressedSorted;
            sortedToUnsorted.put(compressedSorted, pattern);
            i++;
        }
        int j = 0;
        for (List<List<Integer>> patternsGroup : shorterSCountPatterns.values()) {
            for (List<Integer> pattern : patternsGroup) {
                final List<Integer> sortedPattern = new ArrayList<>(pattern);
                sortedPattern.sort(Integer::compareUnsigned);
                final long compressedSorted = convertSyllablePatternListToUnsignedLong(sortedPattern);
                VALID_SORTED_SYLLABLE_PATTERNS_AFTER_FIRST_WORD[j] = compressedSorted;
                sortedToUnsorted.put(compressedSorted, pattern);
                j++;
            }
        }
        Arrays.sort(VALID_SORTED_SYLLABLE_PATTERNS_INCLUDING_FIRST_WORD);
        Arrays.sort(VALID_SORTED_SYLLABLE_PATTERNS_AFTER_FIRST_WORD);
        COMPRESSED_SORTED_PATTERN_TO_REPRESENTATIVE_ACTUAL_PATTERN = Map.copyOf(sortedToUnsorted);
    }

    /**
     * Returns if the syllable count pattern is valid or not for forming a haiku.
     * <p>
     * A "syllable count pattern" is a list of integers, where the integers
     * represent the syllable counts of the words in a potential haiku. (This list
     * does not need to be sorted in any particular way.) A pattern is considered
     * valid if you can arrange the words represented by those counts into a haiku
     * structure, i.e. one 5-syllable line, one 7-syllable line, and another
     * 5-syllable line.
     * <p>
     * Examples:
     * <ul>
     * <li>
     * {@code [2, 3, 3, 2, 3, 3]}: Invalid. This is 16 syllables, which is too few.
     * </li>
     * <li>
     * {@code [2, 3, 2, 3, 2, 3, 3]}: Invalid. This is 18 syllables, which is too
     * many.
     * </li>
     * <li>
     * {@code [4, 4, 4, 4, 1]}: Invalid. Although it totals to the expected
     * 17 syllables, there is no way to form a 7-syllable line, or more than one
     * 5-syllable line.
     * </li>
     * <li>
     * {@code [2, 2, 2, 3, 1, 1, 2, 2, 2]}: Valid. This could be rearranged into a
     * valid haiku structure, e.g. <2, 3> for the first line, <2, 2, 2, 1> for the
     * second, and <2, 1, 2> for the third.
     * </li>
     * </ul>
     * 
     * @param sCountPattern
     * @return {@code true} if the pattern has 17 total syllables and can be
     *         arranged into standard haiku lines; {@code false} otherwise
     */
    public static boolean isValidSyllableCountPattern(List<Integer> sCountPattern) {
        // Size check
        if (sCountPattern.size() < NUM_HAIKU_LINES || sCountPattern.size() > TOTAL_SCOUNT) {
            return false;
        }
        // Total and individual-word-size checks
        int totalSCount = 0;
        for (Integer singleWordSCount : sCountPattern) {
            if (singleWordSCount > MAX_LINE_SCOUNT || singleWordSCount < 1) {
                return false;
            }
            totalSCount += singleWordSCount;
        }
        if (totalSCount != TOTAL_SCOUNT) {
            return false;
        }
        // Compress to long and search through valid-values array
        List<Integer> sortedSCountPattern = new ArrayList<>(sCountPattern);
        sortedSCountPattern.sort((a, b) -> Integer.compare(a, b));
        long patternAsUnsignedLong = convertSyllablePatternListToUnsignedLong(sortedSCountPattern);
        return (Arrays.binarySearch(VALID_SORTED_SYLLABLE_PATTERNS_INCLUDING_FIRST_WORD, patternAsUnsignedLong) >= 0);
    }

    /**
     * Returns if the syllable count pattern is valid or not for forming the portion
     * of a haiku AFTER the first word.
     * <p>
     * A "syllable count pattern" is a list of integers, where the integers
     * represent the syllable counts of the words in a potential haiku. (This list
     * does not need to be sorted in any particular way.) A pattern is considered
     * valid if you can arrange the words represented by those counts into a haiku
     * structure, leaving room for a first word that was not included in the
     * pattern. I.e. one 0-to-4-syllable line, one 7-syllable line, and a 5-syllable
     * line.
     * <p>
     * Examples:
     * <ul>
     * <li>
     * {@code [2, 2, 2, 1, 2, 2]}: Invalid. This is 11 syllables, which is too few.
     * </li>
     * <li>
     * {@code [1, 3, 2, 3, 2, 3, 3]}: Invalid. This is 18 syllables, which is too
     * many.
     * </li>
     * <li>
     * {@code [2, 3, 3, 2, 3, 3]}: Invalid. This is 16 syllables, which leaves room
     * for a 1-syllable first word. However, there is no way to form the 5-7-5 line
     * pattern once the first word is included. (Note that we COULD form a 5-7-5
     * line pattern if we put the 1-syllable word in the SECOND line, but that is
     * not allowed.)
     * </li>
     * <li>
     * {@code [2, 2, 3, 1, 1, 2, 2, 2]}: Valid. With the addition of a 2-syllable
     * first word, this could be rearranged into a valid haiku structure, e.g. <(2),
     * 3> for the first line, <2, 2, 2, 1> for the second, and <2, 1, 2> for the
     * third.
     * </li>
     * </ul>
     * 
     * @param sCountPattern
     * @return {@code true} if the pattern has 12-16 total syllables and, with the
     *         addition of the absent first word, can be arranged into standard
     *         haiku lines; {@code false} otherwise
     */
    public static boolean isValidSyllableCountPatternExcludingFirstWord(List<Integer> sCountPattern) {
        // Number-of-words check
        if (sCountPattern.size() < NUM_HAIKU_LINES - 1 || sCountPattern.size() >= TOTAL_SCOUNT) {
            return false;
        }
        // Total-syllable-count and individual-word-syllable-count checks
        int totalSCount = 0;
        for (Integer singleWordSCount : sCountPattern) {
            if (singleWordSCount > MAX_LINE_SCOUNT || singleWordSCount < 1) {
                return false;
            }
            totalSCount += singleWordSCount;
        }
        if (Arrays.binarySearch(TOTAL_SCOUNTS_EXCLUDING_FIRST_WORD, totalSCount) < 0) {
            return false;
        }
        // Compress to long and search through valid-values array
        List<Integer> sortedSCountPattern = new ArrayList<>(sCountPattern);
        sortedSCountPattern.sort((a, b) -> Integer.compare(a, b));
        long patternAsUnsignedLong = convertSyllablePatternListToUnsignedLong(sortedSCountPattern);
        return (Arrays.binarySearch(VALID_SORTED_SYLLABLE_PATTERNS_AFTER_FIRST_WORD, patternAsUnsignedLong) >= 0);
    }

    public static String arrangeWordsToHaiku(List<HaikuWord> words, HaikuWord startingWord) {
        List<HaikuWord> remainingWords = words.stream()
                .filter(word -> !startingWord.equals(word))
                .toList();
        HashMap<Integer, LinkedList<String>> wordsBySyllableCount = new HashMap<>();
        for (HaikuWord word : remainingWords) {
            final LinkedList<String> wordList;
            if (wordsBySyllableCount.containsKey(word.numSyllables())) {
                wordList = wordsBySyllableCount.get(word.numSyllables());
            } else {
                wordList = new LinkedList<>();
                wordsBySyllableCount.put(word.numSyllables(), wordList);
            }
            wordList.push(word.word());
        }
        final long remainingWordsCompressedSortedSyllablePattern = convertSyllablePatternListToUnsignedLong(
                remainingWords.stream()
                        .map(word -> word.numSyllables())
                        .sorted()
                        .toList());
        if (Arrays.binarySearch(VALID_SORTED_SYLLABLE_PATTERNS_AFTER_FIRST_WORD,
                remainingWordsCompressedSortedSyllablePattern) >= 0) {
            final List<Integer> syllableTemplate = COMPRESSED_SORTED_PATTERN_TO_REPRESENTATIVE_ACTUAL_PATTERN
                    .get(remainingWordsCompressedSortedSyllablePattern);
            int runningSyllableTotal = 0;
            final StringBuilder sb = new StringBuilder();
            sb.append(startingWord.word() + " ");
            runningSyllableTotal += startingWord.numSyllables();
            if (runningSyllableTotal == 5) {
                sb.append(System.lineSeparator());
            }
            for (int syllablesForWord : syllableTemplate) {
                final String nextWord = wordsBySyllableCount.get(syllablesForWord).pop();
                sb.append(nextWord + " ");
                runningSyllableTotal += syllablesForWord;
                if (runningSyllableTotal == 5 || runningSyllableTotal == 12) {
                    sb.append(System.lineSeparator());
                }
            }
            return sb.toString();
        } else {
            // The syllable pattern was not valid, somehow
            return null;
        }
    }

    private static Map<Integer, List<List<Integer>>> buildHaikuSyllablePatternsAfterOrIncludingFirstWord() {
        Map<Integer, List<List<Integer>>> validHaikuSyllablePatternsAfterOrIncludingFirstWord = new HashMap<>();
        Map<Integer, List<List<Integer>>> syllablePatternsByLineLength = new HashMap<>();
        syllablePatternsByLineLength.put(0, List.of(List.of()));
        for (int lineLength : VALID_LINE_SCOUNTS_EXCLUDING_FIRST_WORD) {
            syllablePatternsByLineLength.put(lineLength, findValidHaikuSyllablePatterns(lineLength));
        }
        // Merge the possible-line patterns.
        // 2nd line is always 7 syllables, and 3rd line is always 5.
        // Excluding the first word, 1st line can be anything from 0 to 4; with the
        // first word, it's always 5.
        for (int lineOneLen = 0; lineOneLen <= LINE_ONE_SCOUNT; lineOneLen++) {
            for (List<Integer> lineOnePattern : syllablePatternsByLineLength.get(lineOneLen)) {
                for (List<Integer> lineTwoPattern : syllablePatternsByLineLength.get(LINE_TWO_SCOUNT)) {
                    for (List<Integer> lineThreePattern : syllablePatternsByLineLength.get(LINE_THREE_SCOUNT)) {
                        List<Integer> fullPattern = new ArrayList<>();
                        fullPattern.addAll(lineOnePattern);
                        fullPattern.addAll(lineTwoPattern);
                        fullPattern.addAll(lineThreePattern);
                        // fullPattern.sort(Integer::compare);
                        final int numSyllables = lineOneLen + LINE_TWO_SCOUNT + LINE_THREE_SCOUNT;
                        validHaikuSyllablePatternsAfterOrIncludingFirstWord
                                .computeIfAbsent(numSyllables, ArrayList::new)
                                .add(fullPattern);
                    }
                }
            }
        }
        // validHaikuSyllablePatternsAfterFirstWord.sort();
        // TODO: remove logging
        // System.out.print(validHaikuSyllablePatternsAfterOrIncludingFirstWord);
        return validHaikuSyllablePatternsAfterOrIncludingFirstWord;
    }

    /**
     * Given the number of syllables that can fit into a line, find and return all
     * possible syllable-patterns of words that can fit into that line.
     * <p>
     * For example, a 3-syllable line can contain:
     * <ul>
     * <li>three 1-syllable words,</li>
     * <li>one 1-syllable word and a 2-syllable word, or</li>
     * <li>one 3-syllable word,</li>
     * </ul>
     * which would be represented by the list-of-lists
     * {@code [[1, 1, 1], [1, 2], 3]}.
     * <p>
     * Internally, the method works by constructing a graph where the nodes
     * represent possible words, and the costs of the edges leading into that node
     * represent the number of syllables in the word. We then do a search on the
     * graph to find all paths where the total cost matches the capacity of the
     * line.
     *
     * @param lineSCount
     *                       Number of syllables in a line
     * @return A list of lists of integers. Each integer value represents one word's
     *         syllable count. Inner lists are sorted in ascending order. All inner
     *         lists will be unique.
     */
    private static List<List<Integer>> findValidHaikuSyllablePatterns(final int lineSCount) {
        // TODO: remove logging
        // System.out.println("%d-syllable graph:".formatted(lineSCount));
        // The value inside a node will match the cost of all edges leading into that
        // node. This makes it easier to extract the result at the end.
        final Graph<Integer> g = new Graph<>();
        // We need a zero-node to start searching from because the costs are between
        // nodes, not in them.
        final Node<Integer> nodeZero = g.createNode(0);
        // The cost of nodes -- or, properly speaking, the edges leading into nodes --
        // will range from 0 to lineSCount. This is conveniently represented by list
        // indices.
        List<List<Node<Integer>>> nodesByCost = new ArrayList<>(lineSCount + 1);
        // Progressing through costs from least to most...
        nodesByCost.add(0, List.of(nodeZero));
        for (int i = 1; i <= lineSCount; i++) {
            // For the first node associated with a given cost, link all previous nodes to
            // it.
            final List<Node<Integer>> nodesWithCostI = new ArrayList<>();
            Node<Integer> currentNode = g.createNode(i);
            nodesWithCostI.add(currentNode);
            nodesByCost.add(i, nodesWithCostI);
            for (int lowerCost = i - 1; lowerCost >= 0; lowerCost--) {
                for (Node<Integer> cheaperNode : nodesByCost.get(lowerCost)) {
                    g.linkNodes(cheaperNode, currentNode, i);
                }
            }
            // Then make a singly-linked-list of nodes associated with that same cost, until
            // the "total" of that list meets or exceeds the given max.
            for (int j = 1; j < (lineSCount / i); j++) {
                currentNode = g.createAndLinkNodeDownstream(i, currentNode, i);
                nodesByCost.get(i).add(currentNode);
            }
        }
        // TODO: remove logging
        // for (List<Node<Integer>> nodeList : nodesByCost) {
        // for (Node<Integer> node : nodeList) {
        // System.out.println(node);
        // }
        // }
        // System.out.println("***");

        // Then find all paths through the graph that start from the zero-node and have
        // a total cost of lineSCount. These are returned as sequences of node values.
        // Use .stream().map() to drop the leading zero afterwards.
        List<List<Integer>> fullCostPaths = g.findAllPathsWithCost(nodeZero, lineSCount).stream()
                .map(path -> path.subList(1, path.size())).toList();
        // TODO: remove logging
        // System.out.println("Cost-%d paths (%d found):".formatted(lineSCount,
        // fullCostPaths.size()));
        // for (List<Integer> path : fullCostPaths) {
        // System.out.println(path);
        // }
        // System.out.println("----");

        return fullCostPaths;
    }

    /**
     * Converts a syllable-pattern list to an unsigned long representation.
     * After removing the 0-bits padding the left-hand side of the long, each 3-bit
     * chunk of the long represents an individual word's syllable count, which must
     * be between 1 and 7 inclusive. [Package-scoped for testing
     * purposes.]
     * 
     * @param syllableCountPattern
     *                                 A list of integers, representing the
     *                                 syllable counts of a set of
     *                                 <={@value #BITMAPPED_LONG_MAX_CAPACITY}
     *                                 words, each word having from 1 to 7
     *                                 syllables (inclusive).
     * @return An unsigned long, representing the same list of integers, with each
     *         integer represented by a block of 3 bits. More-significant digits
     *         hold later entries in the list, so you can "read" the long from left
     *         to right.
     * @throws IllegalArgumentException
     *                                      If any Integer in the input is less than
     *                                      1 or greater than 7, or if the list size
     *                                      is too large to fit in a long
     *                                      (>{@value #BITMAPPED_LONG_MAX_CAPACITY}).
     */
    static long convertSyllablePatternListToUnsignedLong(List<Integer> syllableCountPattern) {
        // sanity check
        if (syllableCountPattern.size() > BITMAPPED_LONG_MAX_CAPACITY) {
            throw new IllegalArgumentException("List too long");
        }

        final int maxSingleWordSCount = (int) BITMAP_BITMASK; // i.e. 7
        long result = 0L;
        int i = 0;
        // Note the reversed(). We want the long to be "readable" from left to right to
        // match the original list, but we write data into the long's digits from right
        // to left. So we have to flip the list before we write.
        for (int singleWordSCount : syllableCountPattern.reversed()) {
            // another sanity check
            if (singleWordSCount < 1 || singleWordSCount > maxSingleWordSCount) {
                throw new IllegalArgumentException(
                        "Value in list (%d) is <1 or >%d".formatted(singleWordSCount, maxSingleWordSCount));
            }
            // the meat of the matter
            final long shiftedValue = ((long) singleWordSCount) << (BITMAP_BITS_PER_UNIT * i);
            result = result | shiftedValue;
            i++;
        }
        return result;
    }

    /**
     * Inverse of {@link #convertSyllablePatternListToUnsignedLong(List)}. The long
     * input will be read in {@value #BITMAP_BITS_PER_UNIT}-bit blocks from right to
     * left, with each block converted into the corresponding int, and then placed
     * into a list with the first-read block at the end and the last-read block at
     * the start. An int value of 0 terminates the read and will not be included in
     * the output. [Package-scoped for testing purposes.]
     * 
     * @param syllableCountPattern
     *                                 An unsigned long
     * @return A list of <={@value #BITMAPPED_LONG_MAX_CAPACITY} integer values,
     *         each integer being between 1 and 7 inclusive.
     */
    static List<Integer> convertSyllablePatternUnsignedLongToList(final long syllableCountPattern) {
        // We read the long from right to left, but we want the output to be in the
        // opposite order. It's easiest to reverse near the very end.
        final List<Integer> reverseResult = new ArrayList<>();
        long shiftablePattern = syllableCountPattern;
        for (int i = 0; i < BITMAPPED_LONG_MAX_CAPACITY; i++) {
            final int singleWordSCount = (int) (shiftablePattern & BITMAP_BITMASK);
            if (singleWordSCount == 0) {
                break;
            }
            reverseResult.add(singleWordSCount);
            shiftablePattern = shiftablePattern >>> BITMAP_BITS_PER_UNIT;
        }
        final List<Integer> result = reverseResult.reversed(); // As discussed above
        return result;
    }

    /**
     * Returns true if the collection is sorted in ascending order according to its
     * natural ordering, and false otherwise.
     * 
     * @param <T>
     *                 Type of the collection's members. Must have a natural
     *                 ordering.
     * @param coll
     *                 A sequenced collection
     * @return Whether the collection is sorted or not.
     * @throws NullPointerException
     *                                  If the collection has any {@code null}
     *                                  members.
     */
    private static <T extends Comparable<T>> boolean isSorted(SequencedCollection<T> coll) {
        if (coll.size() > 1) { // 0 or 1 is trivially sorted
            Iterator<T> itr = coll.iterator();
            T a = itr.next();
            T b;
            while (itr.hasNext()) {
                b = itr.next();
                if (a.compareTo(b) > 0) {
                    return false;
                }
                a = b;
            }
        }
        return true;
    }

}
