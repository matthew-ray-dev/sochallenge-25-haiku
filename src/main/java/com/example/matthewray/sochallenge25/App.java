package com.example.matthewray.sochallenge25;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.help.HelpFormatter;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        // command line parsing: "interactive mode" vs not
        Options options = new Options();
        options.addOption("i", "interactive", false, "interactive mode");
        CommandLineParser parser = new DefaultParser();
        final CommandLine cmd;
        try {
            cmd = parser.parse(options, args);
        } catch (ParseException e) {
            System.out.println(e.getLocalizedMessage());
            printCliHelp(options);
            return;
        }
        final List<String> nonOptionArgs = cmd.getArgList();
        final String haikuWordsFilename = nonOptionArgs.get(0);
        List<HaikuWord> allWords = importWords(haikuWordsFilename);
        // Get start-words by id
        int id;
        if (!cmd.hasOption("i")) {
            // non-interactive
            for (int i = 1; i < nonOptionArgs.size(); i++) {
                id = Integer.parseInt(nonOptionArgs.get(i));
                createHaikuFromStartingWord(allWords, id);
                System.out.println();
            }
        } else {
            // interactive
            try (Scanner reader = new Scanner(System.in)) {
                while (true) {
                    System.out.println("Give id number for haiku starting word (-1 to exit): ");
                    try {
                        id = reader.nextInt();
                    } catch (InputMismatchException e) {
                        // Not a number
                        System.out.println("Input was not a number.");
                        reader.next(); // throw it away
                        continue;
                    } catch (NoSuchElementException | IllegalStateException e) {
                        // Ran out of inputs
                        break;
                    }
                    if (id < 0) {
                        break;
                    }
                    createHaikuFromStartingWord(allWords, id);
                    System.out.println();
                }
            }
        }
    }

    private static void printCliHelp(Options options) {
        final String usage = "sochallenge-25-haiku [OPTION]... <FILE> [WORD_ID]...";
        final String header = "FILE is a JSON-formatted file containing the word data to import."
                + System.lineSeparator()
                + "Each WORD_ID is the id number of a word from the imported file, which will be used as the first word of a haiku."
                + System.lineSeparator()
                + "If the program is run in interactive mode, word ids will instead be collected from stdin after the program starts.";
        final String footer = "";
        HelpFormatter formatter = HelpFormatter.builder().get();
        try {
            formatter.printHelp(usage, header, options, footer, false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void createHaikuFromStartingWord(List<HaikuWord> allWords, int startingWordId) {
        HaikuWord startingWord = null;
        for (HaikuWord word : allWords) {
            if (word.id() == startingWordId) {
                startingWord = word;
                break;
            }
        }
        if (startingWord == null) {
            System.out.println("No valid word with id %d.".formatted(startingWordId));
        } else {
            System.out.println("First word: \"" + startingWord.word() + "\"");
            final String haiku = buildHaiku(allWords, startingWord);
            if (haiku != null) {
                System.out.println("HAIKU FOUND!:");
                System.out.println(haiku);
            } else {
                System.out.println("No haiku could be found");
            }
        }
    }

    static List<HaikuWord> importWords(String filepath) {
        final ObjectMapper mapper = JsonMapper.builder().build();
        return mapper.readValue(
                new File(filepath), new TypeReference<List<HaikuWord>>() {});
    }

    static Matrix<Set<Graph.Node<HaikuWord>>> buildAndFillMatrix(List<HaikuWord> words, Graph<HaikuWord> g) {
        // Each row represents the syllable-count of a word-sequence
        // Each column represents a bitmask tracking the presence or absence of the four
        // required word-types in the sequence (noun, verb, adjective, adverb)
        final int numRows = HaikuSyllableCountUtils.TOTAL_SCOUNT + 1;
        final int numCols = HaikuWord.PartOfSpeech.REQUIRED_PARTS_BITMASK + 1;
        // final Matrix<Set<HaikuWord>> wordMatrix = new Matrix<>(numRows, numCols);
        final Matrix<Set<Graph.Node<HaikuWord>>> nodeMatrix = new Matrix<>(numRows, numCols);
        // wordMatrix.fill(HashSet::new);
        nodeMatrix.fill(HashSet::new);
        final Graph.Node<HaikuWord> zeroNode = g.createNode(null);
        //
        ListIterator<HaikuWord> wordsItr = words.listIterator();
        while (wordsItr.hasNext()) {
            final HaikuWord word = wordsItr.next();
            // 1: Put at a base position
            final int baseRow = word.numSyllables();
            final int baseCol = word.partOfSpeech().getBitmaskValue() & HaikuWord.PartOfSpeech.REQUIRED_PARTS_BITMASK;
            final Graph.Node<HaikuWord> firstLayerNode = g.createNode(word);
            g.linkNodes(firstLayerNode, zeroNode, word.numSyllables());
            // wordMatrix.get(baseRow, baseCol).add(word);
            nodeMatrix.get(baseRow, baseCol).add(firstLayerNode);
            // 2: Stack on top of previously-established words
            final int maxPrevRow = HaikuSyllableCountUtils.TOTAL_SCOUNT - word.numSyllables();
            for (int prevRow = 1; prevRow <= maxPrevRow; prevRow++) {
                for (int prevCol = 0; prevCol <= HaikuWord.PartOfSpeech.REQUIRED_PARTS_BITMASK; prevCol++) {
                    // Set<HaikuWord> prevWordsSet = wordMatrix.get(prevRow, prevCol);
                    Set<Graph.Node<HaikuWord>> prevNodesSet = nodeMatrix.get(prevRow, prevCol);
                    // Can't stack a word on nothing, or on itself
                    // if (prevWordsSet.isEmpty() || (prevWordsSet.size() == 1 &&
                    // prevWordsSet.contains(word))) {
                    if (prevNodesSet.isEmpty() || (prevNodesSet.size() == 1 && containsHaikuWord(prevNodesSet, word))) {
                        continue;
                    }
                    final int newRow = prevRow + word.numSyllables();
                    final int newCol = (prevCol | word.partOfSpeech().getBitmaskValue())
                            & HaikuWord.PartOfSpeech.REQUIRED_PARTS_BITMASK;
                    // wordMatrix.get(newRow, newCol).add(word);
                    Graph.Node<HaikuWord> newNode = addOrGetNodeByHaikuWord(g, nodeMatrix.get(newRow, newCol), word);
                    for (Graph.Node<HaikuWord> prevNode : prevNodesSet) {
                        if (!(word.equals(prevNode.getValue()))) { // Don't link to self
                            g.linkNodes(newNode, prevNode, word.numSyllables());
                        }
                    }
                }
            }
        }
        return nodeMatrix;
    }

    /**
     * If the set contains a node correspoinding to the given HaikuWord, returns
     * that node; otherwise, creates a new node and adds it to the set before
     * returning it.
     * 
     * @param nodeSet
     * @param word
     * @return
     */
    private static Graph.Node<HaikuWord> addOrGetNodeByHaikuWord(Graph<HaikuWord> g, Set<Graph.Node<HaikuWord>> nodeSet,
            HaikuWord word) {
        for (final var node : nodeSet) {
            if (word.equals(node.getValue())) {
                return node;
            }
        }
        final Graph.Node<HaikuWord> newNode = g.createNode(word);
        nodeSet.add(newNode);
        return newNode;
    }

    private static Graph.Node<HaikuWord> getNodeByHaikuWord(Set<Graph.Node<HaikuWord>> nodeSet,
            HaikuWord word) {
        for (final var node : nodeSet) {
            if (word.equals(node.getValue())) {
                return node;
            }
        }
        return null;
    }

    private static boolean containsHaikuWord(Set<Graph.Node<HaikuWord>> nodeSet, HaikuWord word) {
        for (final var node : nodeSet) {
            if (word.equals(node.getValue())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds a haiku from the collection of all words, starting with the given
     * word, with at least one each of the following word types: noun, verb,
     * adjective, adverb. Returns null if no haiku is possible.
     */
    private static String buildHaiku(final List<HaikuWord> allWords, final HaikuWord startingWord) {
        // Early abort for impossible starting words
        if (startingWord.numSyllables() > HaikuSyllableCountUtils.LINE_ONE_SCOUNT) {
            return null;
        }
        // rearrange starting word to be the final thing in the list for building the
        // graph and matrix
        List<HaikuWord> wordsToProcess = new ArrayList<>(allWords.size());
        wordsToProcess.addAll(allWords.stream().filter(w -> !startingWord.equals(w)).toList());
        wordsToProcess.add(startingWord);
        Graph<HaikuWord> g = new Graph<>();
        final Matrix<Set<Graph.Node<HaikuWord>>> nodeMatrix = buildAndFillMatrix(wordsToProcess, g);

        Set<Graph.Node<HaikuWord>> searchStartPoint = nodeMatrix.get(
                HaikuSyllableCountUtils.TOTAL_SCOUNT, HaikuWord.PartOfSpeech.REQUIRED_PARTS_BITMASK);
        Graph.Node<HaikuWord> startNode = getNodeByHaikuWord(searchStartPoint, startingWord);
        if (startNode == null) {
            return null;
        }

        final var itr = g.pathsByCostIterator(startNode, HaikuSyllableCountUtils.TOTAL_SCOUNT);
        while (itr.hasNext()) {
            // need to drop the ending null from the list
            List<HaikuWord> trimmablePath = itr.next();
            List<HaikuWord> path = trimmablePath.subList(0, trimmablePath.size() - 1);
            if (path.contains(startingWord)) {
                // check if the syllable pattern can work
                List<Integer> remainingWordSyllableCounts = path.stream()
                        .filter(word -> !startingWord.equals(word))
                        .map(word -> word.numSyllables())
                        .toList();
                if (HaikuSyllableCountUtils
                        .isValidSyllableCountPatternExcludingFirstWord(remainingWordSyllableCounts)) {
                    final String haiku = HaikuSyllableCountUtils.arrangeWordsToHaiku(path, startingWord);
                    if (haiku != null) {
                        return haiku;
                    }
                }
            }
        }

        return null;
    }
}
