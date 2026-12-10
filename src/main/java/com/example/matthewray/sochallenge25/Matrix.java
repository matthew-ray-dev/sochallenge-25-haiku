package com.example.matthewray.sochallenge25;

import java.util.Iterator;
import java.util.function.Supplier;

/**
 * Stores objects in an fixed-size row/column structure.
 * 
 * @param <E>
 */
public class Matrix<E> {
    public final int numRows;
    public final int numCols;
    private final E[][] data;

    /**
     * Iterable class representing a single row or column in the matrix
     * 
     * @param <E>
     */
    public static abstract class Slice<E> implements Iterable<E> {
        protected final Matrix<E> parent;
        protected final Supplier<SliceIterator<E>> itrGenerator;

        protected static abstract class SliceIterator<E> implements Iterator<E> {
            protected final Matrix<E> parent;
            protected final int vectorIdx; // represents the row or col
            protected int nextCrossIdx;

            protected SliceIterator(Matrix<E> parent, int vectorIdx) {
                this.parent = parent;
                this.vectorIdx = vectorIdx;
                this.nextCrossIdx = 0;
            }
        }

        protected Slice(Matrix<E> parent, Supplier<SliceIterator<E>> itrGenerator) {
            this.parent = parent;
            this.itrGenerator = itrGenerator;
        }

        @Override
        public Iterator<E> iterator() {
            return itrGenerator.get();
        };

        public abstract int size();
    }

    private static class Row<E> extends Slice<E> {
        private static class RowIterator<E> extends SliceIterator<E> {
            private RowIterator(Matrix<E> parent, int vectorIdx) {
                super(parent, vectorIdx);
            }

            @Override
            public boolean hasNext() {
                return nextCrossIdx < parent.numCols;
            }

            @Override
            public E next() {
                final E element = parent.data[vectorIdx][nextCrossIdx];
                nextCrossIdx++;
                return element;
            }
        }

        private Row(Matrix<E> parent, final int vectorIdx) {
            if (vectorIdx >= parent.numRows || vectorIdx < 0) {
                throw new IndexOutOfBoundsException(
                        "Index " + vectorIdx + " out of bounds for length " + parent.numRows);
            }
            super(parent, () -> new RowIterator<>(parent, vectorIdx));
        }

        @Override
        public int size() {
            return parent.numCols;
        }
    }

    private static class Col<E> extends Slice<E> {
        private static class ColIterator<E> extends SliceIterator<E> {
            private ColIterator(Matrix<E> parent, int vectorIdx) {
                super(parent, vectorIdx);
            }

            @Override
            public boolean hasNext() {
                return nextCrossIdx < parent.numRows;
            }

            @Override
            public E next() {
                final E element = parent.data[nextCrossIdx][vectorIdx];
                nextCrossIdx++;
                return element;
            }

        }

        private Col(Matrix<E> parent, final int vectorIdx) {
            if (vectorIdx >= parent.numCols || vectorIdx < 0) {
                throw new IndexOutOfBoundsException(
                        "Index " + vectorIdx + " out of bounds for length " + parent.numCols);
            }
            super(parent, () -> new ColIterator<>(parent, vectorIdx));
        }

        @Override
        public int size() {
            return parent.numRows;
        }
    }

    @SuppressWarnings("unchecked")
    public Matrix(final int numRows, final int numCols) {
        this.numRows = numRows;
        this.numCols = numCols;
        data = (E[][]) new Object[numRows][numCols];
    }

    /**
     * At each row/column position in the matrix, assign the Object reference
     * returned by calling the {@link java.util.function.Supplier Supplier}.
     * Useful for filling each position in the matrix with a unique new object.
     * 
     * @param fillValueSupplier
     */
    public void fill(Supplier<? extends E> fillValueSupplier) {
        // TODO: parallelize?
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numCols; j++) {
                data[i][j] = fillValueSupplier.get();
            }
        }
    }

    public void add(final int row, final int col, E element) {
        data[row][col] = element;
    }

    public E get(final int row, final int col) {
        return data[row][col];
    }

    public Slice<E> getRow(final int rowIdx) {
        return new Row<>(this, rowIdx);
    }

    public Slice<E> getCol(final int colIdx) {
        return new Col<>(this, colIdx);
    }
}
