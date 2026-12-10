package com.example.matthewray.sochallenge25;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.matthewray.sochallenge25.Graph.Node;

/**
 * Unit test for Graph.
 */
public class GraphTest {
    // private ByteArrayOutputStream capturedOutputStream;
    // private PrintStream capturedPrintStream;
    // private PrintStream originalSystemOut;

    // @BeforeEach
    // public void redirectOutput() {
    // originalSystemOut = System.out;
    // capturedOutputStream = new ByteArrayOutputStream();
    // capturedPrintStream = new PrintStream(capturedOutputStream);
    // System.setOut(capturedPrintStream);
    // }

    // @AfterEach
    // public void unRedirectOutput() {
    // System.setOut(originalSystemOut);
    // if (capturedPrintStream != null) {
    // capturedPrintStream.close();
    // }
    // try {
    // if (capturedOutputStream != null) {
    // capturedOutputStream.close();
    // }
    // } catch (IOException e) {
    // e.printStackTrace();
    // }
    // capturedPrintStream = null;
    // capturedOutputStream = null;
    // }

    @Test
    public void findAllPathsWithCost5() {
        final Graph<String> g = buildBasicGraph();
        Graph.Node<String> start = g.getNodesByValue("A").iterator().next();
        final List<List<String>> paths = sortPaths(g.findAllPathsWithCost(start, 5));
        assertEquals(2, paths.size());
        assertGraphPathEquals(List.of("A", "B", "D"), paths.get(0));
        assertGraphPathEquals(List.of("A", "C", "E"), paths.get(1));
    }

    @Test
    public void findAllPathsWithCost6() {
        final Graph<String> g = buildBasicGraph();
        Graph.Node<String> start = g.getNodesByValue("A").iterator().next();
        final List<List<String>> paths = sortPaths(g.findAllPathsWithCost(start, 6));
        assertEquals(2, paths.size());
        assertGraphPathEquals(List.of("A", "B", "E"), paths.get(0));
        assertGraphPathEquals(List.of("A", "C", "F"), paths.get(1));
    }

    @Test
    public void findAllPathsWithCost7() {
        final Graph<String> g = buildBasicGraph();
        Graph.Node<String> start = g.getNodesByValue("A").iterator().next();
        final List<List<String>> paths = sortPaths(g.findAllPathsWithCost(start, 7));
        assertEquals(1, paths.size());
        assertGraphPathEquals(List.of("A", "G"), paths.get(0));
    }

    @Test
    public void findAllPathsWithCost9() {
        final Graph<String> g = buildBasicGraph();
        Graph.Node<String> start = g.getNodesByValue("A").iterator().next();
        final List<List<String>> paths = sortPaths(g.findAllPathsWithCost(start, 9));
        assertEquals(1, paths.size());
        assertGraphPathEquals(List.of("A", "G", "H", "I"), paths.get(0));
    }

    @Test
    public void findAllPathsWithCost12() {
        final Graph<String> g = buildBasicGraph();
        Graph.Node<String> start = g.getNodesByValue("A").iterator().next();
        final List<List<String>> paths = sortPaths(g.findAllPathsWithCost(start, 12));
        assertEquals(1, paths.size());
        assertGraphPathEquals(List.of("A", "G", "H", "I", "G", "H", "I"), paths.get(0));
    }

    private Graph<String> buildBasicGraph() {
        // .......A-------->G---->H---->I..
        // .....2/.\3...7...^..1.....1..|..
        // .....v...v........\__________/..
        // .....B...C.............1........
        // ...3/|4./2.\3...................
        // ...v.v.v....v...................
        // ...D..E.....F...................
        Graph<String> g = new Graph<>();
        for (String str : new String[] { "A", "B", "C", "D", "E", "F", "G", "H", "I" }) {
            g.createNode(str);
        }
        linkHelper(g, "A", "B", 2);
        linkHelper(g, "A", "C", 3);
        linkHelper(g, "A", "G", 7);
        linkHelper(g, "B", "D", 3);
        linkHelper(g, "B", "E", 4);
        linkHelper(g, "C", "E", 2);
        linkHelper(g, "C", "F", 3);
        linkHelper(g, "G", "H", 1);
        linkHelper(g, "H", "I", 1);
        linkHelper(g, "I", "G", 1);
        return g;
    }

    private void linkHelper(final Graph<String> g, final String s1, final String s2, final int cost) {
        final Graph.Node<String> node1 = g.getNodesByValue(s1).iterator().next();
        final Graph.Node<String> node2 = g.getNodesByValue(s2).iterator().next();
        g.linkNodes(node1, node2, cost);
    }

    private <T extends Comparable<T>> List<List<T>> sortPaths(List<List<T>> unsortedPaths) {
        final List<List<T>> sortedPaths = new ArrayList<>(unsortedPaths);
        sortedPaths.sort((List<T> a, List<T> b) -> {
            final int sizeDiff = a.size() - b.size();
            if (sizeDiff != 0) {
                return sizeDiff;
            }
            for (int i = 0; i < a.size(); i++) {
                final int elementComparison = a.get(i).compareTo(b.get(i));
                if (elementComparison != 0) {
                    return elementComparison;
                }
            }
            return 0;
        });
        return sortedPaths;
    }

    private <T> void assertGraphPathEquals(List<T> expected, List<T> actual) {
        assertEquals(expected.size(), actual.size());
        Iterator<T> itrExpected = expected.listIterator();
        Iterator<T> itrActual = actual.listIterator();
        int i = 0;
        while (itrExpected.hasNext() && itrActual.hasNext()) {
            final Object e = itrExpected.next();
            final Object a = itrActual.next();
            assertEquals(e, a, "Mismatch at index " + i);
            i++;
        }
    }

    // private String[] getOutputLines() {
    // capturedPrintStream.flush();
    // final String fullOutput = capturedOutputStream.toString();
    // return fullOutput.split("\r?\n");
    // }
}
