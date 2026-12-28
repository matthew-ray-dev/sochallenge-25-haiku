package com.example.matthewray.sochallenge25;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.matthewray.sochallenge25.Matrix.Slice;

public class MatrixTest {
    @Test
    public void simpleMatrixCheckSlices() {
        final Matrix<String> matrix = buildAndFillSimpleMatrix(3, 4);

        final List<String> expectedRow0 = List.of("foobar_0_0", "foobar_0_1", "foobar_0_2", "foobar_0_3");
        final List<String> expectedRow1 = List.of("foobar_1_0", "foobar_1_1", "foobar_1_2", "foobar_1_3");
        final List<String> expectedRow2 = List.of("foobar_2_0", "foobar_2_1", "foobar_2_2", "foobar_2_3");
        checkSlice(expectedRow0, matrix.getRow(0));
        checkSlice(expectedRow1, matrix.getRow(1));
        checkSlice(expectedRow2, matrix.getRow(2));

        final List<String> expectedCol0 = List.of("foobar_0_0", "foobar_1_0", "foobar_2_0");
        final List<String> expectedCol1 = List.of("foobar_0_1", "foobar_1_1", "foobar_2_1");
        final List<String> expectedCol2 = List.of("foobar_0_2", "foobar_1_2", "foobar_2_2");
        final List<String> expectedCol3 = List.of("foobar_0_3", "foobar_1_3", "foobar_2_3");
        checkSlice(expectedCol0, matrix.getCol(0));
        checkSlice(expectedCol1, matrix.getCol(1));
        checkSlice(expectedCol2, matrix.getCol(2));
        checkSlice(expectedCol3, matrix.getCol(3));
    }

    @Test
    public void simpleMatrixIndexOutOfBounds() {
        final Matrix<String> matrix = buildAndFillSimpleMatrix(3, 4);
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(3, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(0, 4));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.getRow(3));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.getCol(4));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.getRow(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.getCol(-1));
    }

    private Matrix<String> buildAndFillSimpleMatrix(final int numRows, final int numCols) {
        final Matrix<String> matrix = new Matrix<>(numRows, numCols);
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numCols; j++) {
                matrix.add(i, j, buildStringForPosition(i, j));
            }
        }
        return matrix;
    }

    private void checkSlice(final List<String> expectedValues, final Slice<String> actualValue) {
        assertEquals(expectedValues.size(), actualValue.size());
        int i = 0;
        for (String av : actualValue) {
            assertEquals(expectedValues.get(i), av);
            i++;
        }
        assertEquals(expectedValues.size(), i);
    }

    private String buildStringForPosition(final int rowIdx, final int colIdx) {
        return "foobar_" + rowIdx + "_" + colIdx;
    }
}
