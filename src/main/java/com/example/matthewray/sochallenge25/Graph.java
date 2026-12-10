package com.example.matthewray.sochallenge25;

import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.SequencedMap;
import java.util.Set;

public class Graph<T> {
    public static class Node<T> {
        private Graph<T> parentGraph;
        private final T value;
        private final SequencedMap<Node<T>, Integer> downstreamEdgeCostByNode;
        private final SequencedMap<Node<T>, Integer> upstreamEdgeCostByNode;

        /**
         * Creates a node that belongs to the given graph and stores the given
         * value. Also calls {@link Graph#trackNode(Node)} on itself so the graph will
         * know it exists.
         * 
         * @param parentGraph
         *                        The graph to which the node belongs.
         * @param value
         *                        The stored value
         * @see Graph#trackNode(Node)
         */
        private Node(Graph<T> parentGraph, T value) {
            this.parentGraph = parentGraph;
            this.value = value;
            this.downstreamEdgeCostByNode = new LinkedHashMap<>();
            this.upstreamEdgeCostByNode = new LinkedHashMap<>();
            parentGraph.trackNode(this);
        }

        public T getValue() {
            return value;
        }

        public Graph<T> getParentGraph() {
            return parentGraph;
        }

        /**
         * Used only when the node is being removed from a graph.
         */
        private void detachFromParentGraph() {
            parentGraph = null;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(this.getClass().getEnclosingClass().getSimpleName());
            sb.append("$").append(this.getClass().getSimpleName());
            sb.append("@").append(Integer.toHexString(hashCode()));

            sb.append("[");
            sb.append((this.value != null) ? this.value.toString() : "null");
            sb.append(";");
            for (Map.Entry<Node<T>, Integer> entry : downstreamEdgeCostByNode.entrySet()) {
                // sb.append(" ");
                sb.append(entry.getValue());
                sb.append("->");
                sb.append(entry.getKey().toStringShort());
                sb.append(",");
            }
            // drop that last comma
            sb.deleteCharAt(sb.length() - 1);
            sb.append("]");

            return sb.toString();
        }

        private String toStringShort() {
            return "@" + Integer.toHexString(hashCode()) + "["
                    + ((this.value != null) ? this.value.toString() : "null") + "]";
        }

        /**
         * Creates a new directed edge on the graph from this node to the
         * downstream node, with the given traversal cost. If such an edge already
         * exists, it is replaced. Does zero validity checks on the downstream node.
         * 
         * @param downstreamNode
         *                           Node to put at the downstream end of the new edge
         * @param edgeCost
         *                           Traversal cost of the new edge
         */
        private void linkToNodeUnchecked(Node<T> downstreamNode, int edgeCost) {
            // Edges are tracked / logged at both ends
            this.downstreamEdgeCostByNode.put(downstreamNode, edgeCost);
            downstreamNode.upstreamEdgeCostByNode.put(this, edgeCost);
        }

        /**
         * Remove all edges between this node and other nodes, in either direction.
         */
        private void unlinkFromAllNodes() {
            // Edges are tracked / logged at both ends
            for (Node<T> downstreamNode : this.downstreamEdgeCostByNode.keySet()) {
                downstreamNode.upstreamEdgeCostByNode.remove(this);
            }
            for (Node<T> upstreamNode : this.upstreamEdgeCostByNode.keySet()) {
                upstreamNode.downstreamEdgeCostByNode.remove(this);
            }
            this.downstreamEdgeCostByNode.clear();
            this.upstreamEdgeCostByNode.clear();
        }
    }

    private final Map<T, Set<Node<T>>> nodesByValues;

    public Graph() {
        this.nodesByValues = new HashMap<>();
    }

    /**
     * Add a {@code Node} to our internal map, from type-T values to the set of
     * all nodes containing that value.
     * <p>
     * This method is called by the {@code Node} class's constructor, which also
     * takes a {@code Graph} as an argument. Thus, every {@code Graph} tracks
     * all the {@code Node}s that belong to it, just as every {@code Node} keeps
     * track of which {@code Graph} it belongs to.
     * 
     * @param node
     * @see Node#Node(Graph, Object)
     */
    private void trackNode(Node<T> node) {
        nodesByValues.computeIfAbsent(node.getValue(), (x) -> new HashSet<>()).add(node);
    }

    /**
     * Creates a node in the graph containing the given value, and returns it.
     * The node is not initially attached to any other node.
     * 
     * @param value
     * @return The new node.
     */
    public Node<T> createNode(T value) {
        return new Node<>(this, value);
    }

    /**
     * Creates a new directed edge on the graph from the upstream node to the
     * downstream node, with the given traversal cost. If such an edge already
     * exists, it is replaced.
     * 
     * @param upstreamNode
     * @param downstreamNode
     * @param edgeCost
     * @throws {@link
     *                    java.lang.NullPointerException} If the either node is null
     * @throws {@link
     *                    java.lang.IllegalArgumentException} If either node is from
     *                    a different graph
     */
    public void linkNodes(Node<T> upstreamNode, Node<T> downstreamNode, int edgeCost) {
        validateNodesToLink(upstreamNode, downstreamNode);
        upstreamNode.linkToNodeUnchecked(downstreamNode, edgeCost);
    }

    /**
     * Helper method to validate a pair of nodes we wish to link, and throw
     * exceptions if appropriate.
     * 
     * @param upstreamNode
     *                           Node on upstream end of prospective new edge
     * @param downstreamNode
     *                           Node on downstream end of prospective new edge
     * @throws IllegalArgumentException
     *                                      if either node is null
     * @throws NullPointerException
     *                                      if either node doesn't have this graph
     *                                      as its parent
     */
    private void validateNodesToLink(Node<T> upstreamNode, Node<T> downstreamNode)
            throws IllegalArgumentException, NullPointerException {
        if (upstreamNode == null || downstreamNode == null) {
            if (upstreamNode == null && downstreamNode == null) {
                throw new NullPointerException("Cannot link null to null");
            } else if (upstreamNode == null) {
                throw new NullPointerException("Cannot link null to downstream node");
            } else { // only downstream is null
                throw new NullPointerException("Cannot link upstream node to null");
            }
        }
        final boolean upstreamBelongs = this.equals(upstreamNode.getParentGraph());
        final boolean downstreamBelongs = this.equals(downstreamNode.getParentGraph());
        if (!upstreamBelongs || !downstreamBelongs) {
            if (!upstreamBelongs && !upstreamBelongs) {
                throw new IllegalArgumentException("Neither node belongs to this graph.");
            } else if (!upstreamBelongs) {
                throw new IllegalArgumentException("Upstream node doesn't belong to this graph");
            } else { // only downstream is from another graph
                throw new IllegalArgumentException("Downstream node doesn't belong to this graph");
            }
        }
    }

    /**
     * First, creates a new node in the graph containing the given value. Second,
     * creates a new directed edge on the graph, from the given upstream node to the
     * new node, with the given traversal cost. Third, returns the new node.
     * <p>
     * 
     * <pre>
     *   upstreamNode                    NEW node
     * ┌──────────────┐   edgeCost   ┌─────────────┐
     * │    [....]    │ -----------> │   [value]   │ 
     * └──────────────┘              └─────────────┘
     * </pre>
     * <p>
     * This is equivalent to creating the new node with {@link #createNode(T)} and
     * then linking it to the upstream node with
     * {@link #linkNodes(Node, Node, int)}.
     * 
     * @param value
     *                         The value that the new node will contain
     * @param upstreamNode
     *                         An existing node to put at the upstream end of the
     *                         new edge
     * @param edgeCost
     *                         The traversal cost of the new edge
     * 
     * @return The new node.
     * @throws IllegalArgumentException
     *                                      if the upstream node is null
     * @throws NullPointerException
     *                                      if the upstream node doesn't have this
     *                                      graph as its parent
     */
    public Node<T> createAndLinkNodeDownstream(T value, Node<T> upstreamNode, int edgeCost) {
        validateSingleNode(upstreamNode);
        final Node<T> newDownstreamNode = new Node<>(this, value);
        upstreamNode.linkToNodeUnchecked(newDownstreamNode, edgeCost);
        return newDownstreamNode;
    }

    /**
     * First, creates a new node in the graph containing the given value. Second,
     * creates a new directed edge on the graph, from the new node to the given
     * downstream node, with the given traversal cost. Third, returns the new node.
     * <p>
     * 
     * <pre>
     *     NEW node                  downstreamNode
     * ┌─────────────┐   edgeCost   ┌──────────────┐
     * │   [value]   │ -----------> │    [....]    │ 
     * └─────────────┘              └──────────────┘
     * </pre>
     * <p>
     * This is equivalent to creating the new node with {@link #createNode(T)} and
     * then linking it to the downstream node with
     * {@link #linkNodes(Node, Node, int)}.
     * 
     * @param value
     *                           The value that the new node will contain
     * @param downstreamNode
     *                           An existing node to put at the downstream end of
     *                           the new edge
     * @param edgeCost
     *                           The traversal cost of the new edge
     * 
     * @return The new node.
     * @throws IllegalArgumentException
     *                                      if the downstream node is null
     * @throws NullPointerException
     *                                      if the downstream node doesn't have this
     *                                      graph as its parent
     */
    public Node<T> createAndLinkNodeUpstream(T value, Node<T> downstreamNode, int edgeCost) {
        validateSingleNode(downstreamNode);
        final Node<T> newUpstreamNode = new Node<>(this, value);
        downstreamNode.linkToNodeUnchecked(newUpstreamNode, edgeCost);
        return newUpstreamNode;
    }

    /**
     *
     * First, creates a new node in the graph containing the given value. Second,
     * creates two new directed edges on the graph, from the given other node to the
     * new node and vice versa, both with the given traversal cost. Third, returns
     * the new node.
     * <p>
     * 
     * <pre>
     *   otherNode                    NEW node
     * ┌────────────┐   edgeCost   ┌─────────────┐
     * │            │ -----------> │             │
     * │   [....]   │              │   [value]   │
     * │            │ <----------- │             │ 
     * └────────────┘   edgeCost   └─────────────┘
     * </pre>
     * <p>
     * This is equivalent to creating the new node with {@link #createNode(T)} and
     * then linking it to the other node with two calls of
     * {@link #linkNodes(Node, Node, int)}, switching the order of the nodes between
     * calls.
     * 
     * @param value
     *                      The value that the new node will contain
     * @param otherNode
     *                      An existing node to put at the other end of both new
     *                      edges, making it both upstream and downstream.
     * @param edgeCost
     *                      The traversal cost of each of the two new edges
     * 
     * @return The new node.
     * @throws IllegalArgumentException
     *                                      if the other node is null
     * @throws NullPointerException
     *                                      if the other node doesn't have this
     *                                      graph as its parent
     */
    public Node<T> createAndLinkNodeBidirectional(T value, Node<T> otherNode, int edgeCost) {
        validateSingleNode(otherNode);
        final Node<T> newNode = new Node<>(this, value);
        newNode.linkToNodeUnchecked(otherNode, edgeCost);
        otherNode.linkToNodeUnchecked(newNode, edgeCost);
        return newNode;
    }

    /**
     * Helper method to validate single node args, and throw exceptions if
     * appropriate.
     * 
     * @param singleNode
     *                       An existing node
     * @throws IllegalArgumentException
     *                                      if the node is null
     * @throws NullPointerException
     *                                      if the node doesn't have this graph
     *                                      as its parent
     */
    private void validateSingleNode(Node<T> singleNode) throws IllegalArgumentException, NullPointerException {
        if (singleNode == null) {
            throw new NullPointerException("Given node was null");
        }
        if (!this.equals(singleNode.getParentGraph())) {
            throw new IllegalArgumentException("Given node doesn't belong to this graph");
        }
    }

    /**
     * Returns all nodes in the graph that store a value equal to the given value.
     * 
     * @param value
     *                  Value that might be stored in nodes
     * @return A set of nodes. May be empty.
     */
    public Set<Node<T>> getNodesByValue(T value) {
        final var foundValues = nodesByValues.get(value);
        return (foundValues != null) ? Set.copyOf(foundValues) : Set.of();
    }

    /**
     * If the node is in the graph, removes it and all edges connected to it.
     * Otherwise, does nothing.
     * <p>
     * After removal, references to the {@code Node} object may still exist outside
     * the class, but it will no longer be recognized as part of the graph
     * and should not be used for any purpose. Using a removed node as an
     * argument for this for this graph's methods will trigger an
     * {@link IllegalArgumentException}.
     * 
     * @param node
     *                 Node to remove
     */
    public void removeNode(Node<T> node) {
        if (!this.equals(node.getParentGraph())) {
            return;
        }
        node.unlinkFromAllNodes();
        nodesByValues.get(node.getValue()).remove(node);
        node.detachFromParentGraph();
    }

    private static class TargetCostPathIterator<T> implements Iterator<List<T>> {
        private Deque<Node<T>> searchStack;
        private Deque<Integer> searchCostTracker;
        private Deque<Integer> searchDepthTracker;
        private Deque<Node<T>> searchCurrentPathTracker;
        private List<Node<T>> mostRecentFoundPath;
        private final Node<T> startNode;
        private final int targetCost;
        private boolean lookedForNext;

        public TargetCostPathIterator(final Node<T> startNode, final int targetCost) {
            this.startNode = startNode;
            this.targetCost = targetCost;
            resetSearchState();
            lookedForNext = false;
        }

        private void resetSearchState() {
            searchStack = new LinkedList<>();
            searchCostTracker = new LinkedList<>();
            searchDepthTracker = new LinkedList<>();
            searchCurrentPathTracker = new LinkedList<>();
            mostRecentFoundPath = null;
            //
            // TODO: validateSingleNode(startNode);
            searchStack.add(startNode);
            searchCostTracker.add(0);
            searchDepthTracker.add(0);
        }

        @Override
        public boolean hasNext() {
            if (!lookedForNext) {
                findNextPath();
                lookedForNext = true;
            }
            return (mostRecentFoundPath != null);
        }

        @Override
        public List<T> next() {
            if (!lookedForNext) {
                findNextPath();
                lookedForNext = true;
            }
            if (mostRecentFoundPath == null) {
                throw new NoSuchElementException();
            } else {
                lookedForNext = false;
                return mostRecentFoundPath.stream().map(node -> node.getValue()).toList();
            }
        }

        private void findNextPath() {
            while (searchStack.size() > 0) {
                final Node<T> currentNode = searchStack.removeLast();
                final int currentPathCost = searchCostTracker.removeLast();
                final int currentDepth = searchDepthTracker.removeLast();
                for (int i = searchCurrentPathTracker.size() - 1; i >= currentDepth; i--) {
                    searchCurrentPathTracker.removeLast();
                }
                searchCurrentPathTracker.add(currentNode);
                // See if we hit or exceeded the target
                if (currentPathCost >= targetCost) {
                    if (currentPathCost == targetCost) {
                        // Found a new path, stop here
                        mostRecentFoundPath = List.copyOf(searchCurrentPathTracker);
                        return;
                    }
                } else {
                    for (Map.Entry<Node<T>, Integer> entry : currentNode.downstreamEdgeCostByNode.entrySet()) {
                        final Node<T> downstreamNode = entry.getKey();
                        final int downstreamEdgeCost = entry.getValue();
                        searchStack.add(downstreamNode);
                        searchCostTracker.add(currentPathCost + downstreamEdgeCost);
                        searchDepthTracker.add(currentDepth + 1);
                    }
                }
            }
            // If we didn't return yet, there was nothing to find
            mostRecentFoundPath = null;
        }
    }

    /**
     * Starting from the given node, find all paths through the graph with a
     * traversal cost equal to the given cost, then return each path as a list of
     * its node-values. If different nodes have equal values, then some of these
     * node-value lists may be duplicates.
     * 
     * @param startNode
     *                       Node to start searching from
     * @param targetCost
     *                       Target cost
     * @return List of list of node-values. Each sublist represents a distinct path
     *         through the graph.
     */
    public List<List<T>> findAllPathsWithCost(final Node<T> startNode, final int targetCost) {
        final Iterator<List<T>> itr = pathsByCostIterator(startNode, targetCost);
        final List<List<T>> foundPaths = new ArrayList<>();
        while (itr.hasNext()) {
            foundPaths.add(itr.next());
        }
        return foundPaths;
    }

    public Iterator<List<T>> pathsByCostIterator(final Node<T> startNode, final int targetCost) {
        validateSingleNode(startNode);
        final TargetCostPathIterator<T> itr = new TargetCostPathIterator<>(startNode, targetCost);
        return itr;
    }

    // /**
    // * Starting from the given node, find all paths through the graph with a
    // * traversal cost equal to the given cost, then return each path as a list of
    // * its node-values. If different nodes have equal values, then some of these
    // * node-value lists may be duplicates.
    // *
    // * @param startNode
    // * Node to start searching from
    // * @param targetCost
    // * Target cost
    // * @return List of list of node-values. Each sublist represents a distinct
    // path
    // * through the graph.
    // */
    // @Deprecated
    // public List<List<T>> findAllPathsWithCostOLD(final Node<T> startNode, final
    // int targetCost) {
    // validateSingleNode(startNode);
    // final List<List<Node<T>>> foundPaths = new LinkedList<>();
    // // depth-first-search
    // /*
    // * let S be a stack
    // * S.push(v)
    // * while S is not empty do
    // * ... v = S.pop()
    // * ... if v is not labeled as discovered then
    // * ....... label v as discovered
    // * ....... for all edges from v to w in G.adjacentEdges(v) do
    // * ........... S.push(w)
    // */
    // final Deque<Node<T>> searchStack = new LinkedList<>();
    // final Deque<Integer> searchCostTracker = new LinkedList<>();
    // final Deque<Integer> searchDepthTracker = new LinkedList<>();
    // final Deque<Node<T>> searchCurrentPathTracker = new LinkedList<>();
    // // Use add() and removeLast() instead of push() and pop(),
    // // so the found paths won't be in reverse order.
    // searchStack.add(startNode);
    // searchCostTracker.add(0);
    // searchDepthTracker.add(0);
    // while (searchStack.size() > 0) {
    // final Node<T> currentNode = searchStack.removeLast();
    // final int currentPathCost = searchCostTracker.removeLast();
    // final int currentDepth = searchDepthTracker.removeLast();
    // for (int i = searchCurrentPathTracker.size() - 1; i >= currentDepth; i--) {
    // searchCurrentPathTracker.removeLast();
    // }
    // searchCurrentPathTracker.add(currentNode);
    // // See if we hit or exceeded the target
    // if (currentPathCost >= targetCost) {
    // if (currentPathCost == targetCost) {
    // foundPaths.add(List.copyOf(searchCurrentPathTracker));
    // }
    // } else {
    // for (Map.Entry<Node<T>, Integer> entry :
    // currentNode.downstreamEdgeCostByNode.entrySet()) {
    // final Node<T> downstreamNode = entry.getKey();
    // final int downstreamEdgeCost = entry.getValue();
    // searchStack.add(downstreamNode);
    // searchCostTracker.add(currentPathCost + downstreamEdgeCost);
    // searchDepthTracker.add(currentDepth + 1);
    // }
    // }
    // }

    // return foundPaths.stream().map((path) -> path.stream().map((node) ->
    // node.getValue()).toList()).toList();
    // }
}