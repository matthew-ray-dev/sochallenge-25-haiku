package com.example.matthewray.sochallenge25;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;

import com.example.matthewray.graph.Graph;
import com.example.matthewray.graph.Graph.Node;

/**
 * Hello world!
 *
 */
public class App {
    private final static int HAIKU_LINE_ONE_LEN = 5;
    private final static int HAIKU_LINE_TWO_LEN = 7;
    private final static int HAIKU_LINE_THREE_LEN = 5;
    private final static int HAIKU_MAX_LINE_LEN = HAIKU_LINE_TWO_LEN;
    private final static int HAIKU_TOTAL_LEN = HAIKU_LINE_ONE_LEN + HAIKU_LINE_TWO_LEN + HAIKU_LINE_THREE_LEN;
    private final static int BITMASK_BITS_PER_UNIT = 3;

    public static void main(String[] args) {
        System.out.println("Hello world!");
        // findValidHaikuSyllablePatterns(5);
        // findValidHaikuSyllablePatterns(7);
        buildHaikuSyllablePatternsAfterFirstWord();
    }

    private static Map<Integer, List<List<Integer>>> buildHaikuSyllablePatternsAfterFirstWord() {
        Map<Integer, List<List<Integer>>> validHaikuSyllablePatternsAfterFirstWord = new HashMap<>();
        Map<Integer, List<List<Integer>>> syllablePatternsByLineLength = new HashMap<>();
        syllablePatternsByLineLength.put(0, List.of(List.of()));
        for (int lineLength : new int[] { 1, 2, 3, 4, 5, 7 }) {
            syllablePatternsByLineLength.put(lineLength, findValidHaikuSyllablePatterns(lineLength));
        }
        // Merge the possible-line patterns.
        // 2nd line is always 7 syllables, and 3rd line is always 5.
        // But since we exclude the first word, 1st line can be anything from 0 to 4.
        for (int lineOneLen = 0; lineOneLen <= 4; lineOneLen++) {
            for (List<Integer> lineOnePattern : syllablePatternsByLineLength.get(lineOneLen)) {
                for (List<Integer> lineTwoPattern : syllablePatternsByLineLength.get(HAIKU_LINE_TWO_LEN)) {
                    for (List<Integer> lineThreePattern : syllablePatternsByLineLength.get(HAIKU_LINE_THREE_LEN)) {
                        List<Integer> fullPattern = new ArrayList<>();
                        fullPattern.addAll(lineOnePattern);
                        fullPattern.addAll(lineTwoPattern);
                        fullPattern.addAll(lineThreePattern);
                        fullPattern.sort(Integer::compare);
                        final int numSyllables = lineOneLen + HAIKU_LINE_TWO_LEN + HAIKU_LINE_THREE_LEN;
                        validHaikuSyllablePatternsAfterFirstWord
                                .computeIfAbsent(numSyllables, ArrayList::new)
                                .add(fullPattern);
                    }
                }
            }
        }
        // validHaikuSyllablePatternsAfterFirstWord.sort();
        System.out.print(validHaikuSyllablePatternsAfterFirstWord);
        return validHaikuSyllablePatternsAfterFirstWord;
    }

    private static List<List<Integer>> findValidHaikuSyllablePatterns(final int lineLength) {
        System.out.println("%d-syllable graph:".formatted(lineLength));
        final Graph<Integer> g = new Graph<>();
        // We need a zero-node because the costs are between nodes, not in them
        final Node<Integer> nodeZero = g.createNode(0);
        @SuppressWarnings("unchecked")
        List<Node<Integer>>[] nodesByCost = (List<Node<Integer>>[]) new List[lineLength + 1];
        nodesByCost[0] = List.of(nodeZero);
        for (int i = 1; i <= lineLength; i++) {
            // For the first node associated with a given cost, (i.e. all edges leading into
            // it have that cost), link all previous nodes to it.
            nodesByCost[i] = new ArrayList<>();
            Node<Integer> currentNode = g.createNode(i);
            nodesByCost[i].add(currentNode);
            for (int lowerCost = i - 1; lowerCost >= 0; lowerCost--) {
                for (Node<Integer> cheaperNode : nodesByCost[lowerCost]) {
                    g.linkNodes(cheaperNode, currentNode, i);
                }
            }
            // Then make a singly-linked-list of nodes associated with that same cost, until
            // the "total" meets or exceeds the given max.
            for (int j = 1; j < (lineLength / i); j++) {
                currentNode = g.createAndLinkNodeDownstream(i, currentNode, i);
                nodesByCost[i].add(currentNode);
            }
        }
        for (List<Node<Integer>> nodeList : nodesByCost) {
            for (Node<Integer> node : nodeList) {
                System.out.println(node);
            }
        }

        System.out.println("***");

        // map() is to drop the leading zero
        List<List<Integer>> fullCostPaths = g.findAllPathsWithCost(nodeZero, lineLength).stream()
                .map(path -> path.subList(1, path.size())).toList();
        System.out.println("Cost-%d paths (%d found):".formatted(lineLength, fullCostPaths.size()));
        for (List<Integer> path : fullCostPaths) {
            System.out.println(path);
        }

        System.out.println("----");

        return fullCostPaths;
    }

    /**
     * Converts one of our lists of sortable syllable patterns to a long. Each
     * 3-bit chunk of the long represents a syllable word count between 1 and 7,
     * or no word (represented by three 0-bits).
     * 
     * @param sortedSyllablePattern
     *                                  A list of integers, representing the
     *                                  syllable counts of a set of words totaling
     *                                  between 12 and 16 syllables (inclusive),
     *                                  each word having from 1 to 7 syllables
     *                                  (inclusive).
     * @return An unsigned long, representing the same list of integers, with each
     *         integer represented by a block of 3 bits. More-significant digits
     *         hold later entries in the list, so you can "read" the long from left
     *         to right
     */
    static long convertSyllablePatternListToUnsignedLong(List<Integer> sortedSyllablePattern) {
        // sanity check
        final int totalSyllables = sortedSyllablePattern.stream().reduce(0, (a, b) -> a + b);
        if (totalSyllables > HAIKU_TOTAL_LEN - 1) {
            throw new IllegalArgumentException("Too many syllables for valid haiku-without-first-word");
        } else if (totalSyllables < (HAIKU_LINE_TWO_LEN + HAIKU_LINE_THREE_LEN)) {
            throw new IllegalArgumentException("Not enough syllables for valid haiku-without-first-word");
        }
        if (!isSorted(sortedSyllablePattern)) {
            throw new IllegalArgumentException("Input list was not sorted.");
        }

        long result = 0L;
        int i = 0;
        // Note the reversed(). We want the long to be "readable" from left to right to
        // match the original list, but we write data into the long's digits from right
        // to left. So we have to flip the list before we write.
        for (int syllableCount : sortedSyllablePattern.reversed()) {
            if (syllableCount < 1 || syllableCount > HAIKU_MAX_LINE_LEN) {
                throw new IllegalArgumentException("Bad syllable count (%d) for a haiku-word".formatted(syllableCount));
            }
            final long shiftedValue = ((long) syllableCount) << (BITMASK_BITS_PER_UNIT * i);
            result = result | shiftedValue;
            i++;
        }
        return result;
    }

    /**
     * Inverse of {@link #convertSyllablePatternListToUnsignedLong(List)}
     * 
     * @param sortedSyllablePattern
     *                                  An unsigned long
     * @return A sorted list of integers, each integer representing the syllable
     *         count of a word between 1 and 7 syllables (inclusive), with the whole
     *         list summing to a number between 12 and 16 (inclusive)
     */
    static List<Integer> convertSyllablePatternUnsignedLongToList(final long sortedSyllablePattern) {
        // We read the long from right to left, but we want the output to be in the
        // opposite order. It's easiest to reverse near the very end.
        final List<Integer> reverseResult = new ArrayList<>();
        long shiftablePattern = sortedSyllablePattern;
        final long bitmask = 7L;
        for (int i = 0; i < (Long.SIZE / BITMASK_BITS_PER_UNIT); i++) {
            final int syllableCount = (int) (shiftablePattern & bitmask);
            if (syllableCount == 0) {
                break;
            }
            reverseResult.add(syllableCount);
            shiftablePattern = shiftablePattern >>> BITMASK_BITS_PER_UNIT;
        }
        // sanity checks
        final int totalSyllables = reverseResult.stream().reduce(0, (a, b) -> a + b);
        if (totalSyllables > HAIKU_TOTAL_LEN - 1) {
            throw new IllegalArgumentException("Too many syllables for valid haiku-without-first-word");
        } else if (totalSyllables < (HAIKU_LINE_TWO_LEN + HAIKU_LINE_THREE_LEN)) {
            throw new IllegalArgumentException("Not enough syllables for valid haiku-without-first-word");
        }
        final List<Integer> result = reverseResult.reversed(); // As discussed above
        if (!isSorted(result)) {
            throw new IllegalArgumentException("Input long did not represent a sorted list.");
        }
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

    private static void buildSyllableGraphStringNodes(final int maxSyllables) {
        final Graph<String> g = new Graph<>();
        // We need a zero-node because the costs are between nodes, not in them
        final Node<String> nodeZero = g.createNode(nodeName(0, 0));
        @SuppressWarnings("unchecked")
        List<Node<String>>[] nodesByCost = (List<Node<String>>[]) new List[maxSyllables + 1];
        nodesByCost[0] = List.of(nodeZero);
        for (int i = 1; i <= maxSyllables; i++) {
            // For the first node associated with a given cost, (i.e. all edges leading into
            // it have that cost), link all previous nodes to it.
            nodesByCost[i] = new ArrayList<>();
            Node<String> currentNode = g.createNode(nodeName(i, 0));
            nodesByCost[i].add(currentNode);
            for (int lowerCost = i - 1; lowerCost >= 0; lowerCost--) {
                for (Node<String> cheaperNode : nodesByCost[lowerCost]) {
                    g.linkNodes(cheaperNode, currentNode, i);
                }
            }
            // Then make a singly-linked-list of nodes associated with that same cost, until
            // the "total" meets or exceeds the given max.
            for (int j = 1; j < (maxSyllables / i); j++) {
                currentNode = g.createAndLinkNodeDownstream(nodeName(i, j), currentNode, i);
                nodesByCost[i].add(currentNode);
            }
        }
        for (List<Node<String>> nodeList : nodesByCost) {
            for (Node<String> node : nodeList) {
                System.out.println(node);
            }
        }

        System.out.println("----");

        System.out.println("Cost-%d paths:".formatted(maxSyllables));
        List<List<String>> fullCostPaths = g.findAllPathsWithCost(nodeZero, maxSyllables);
        for (List<String> path : fullCostPaths) {
            System.out.println(path);
        }
    }

    private static String nodeName(int n1, int n2) {
        return String.format("node_%02d_%02d", n1, n2);
    }
}
