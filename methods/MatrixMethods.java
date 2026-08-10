package numericalcalculator.methods;

import java.util.Arrays;

public class MatrixMethods {

    public static double[][] parseAugmentedMatrix(String text) {
        String[] lines = text.trim().split("\\R+");
        int rows = lines.length;
        int columns = -1;
        double[][] matrix = null;

        for (int i = 0; i < rows; i++) {
            String line = lines[i].replace("|", " ").replace(",", " ").trim();
            String[] parts = line.split("\\s+");

            if (columns == -1) {
                columns = parts.length;
                matrix = new double[rows][columns];
            }

            if (parts.length != columns) {
                throw new IllegalArgumentException("All rows must have the same number of columns.");
            }

            for (int j = 0; j < columns; j++) {
                matrix[i][j] = Double.parseDouble(parts[j]);
            }
        }

        if (columns != rows + 1) {
            throw new IllegalArgumentException("Use augmented matrix format: n rows and n+1 columns.");
        }

        return matrix;
    }

    public static String gaussianElimination(double[][] inputMatrix, boolean usePartialPivoting) {
        double[][] matrix = copy(inputMatrix);
        int n = matrix.length;

        StringBuilder sb = new StringBuilder();

        if (usePartialPivoting) {
            sb.append("GAUSSIAN ELIMINATION WITH PARTIAL PIVOTING\n");
        } else {
            sb.append("GAUSSIAN ELIMINATION\n");
        }

        for (int k = 0; k < n - 1; k++) {

            if (usePartialPivoting) {
                int maxRow = k;

                for (int i = k + 1; i < n; i++) {
                    if (Math.abs(matrix[i][k]) > Math.abs(matrix[maxRow][k])) {
                        maxRow = i;
                    }
                }

                if (maxRow != k) {
                    double[] temp = matrix[k];
                    matrix[k] = matrix[maxRow];
                    matrix[maxRow] = temp;

                    sb.append("Swap R").append(k + 1)
                            .append(" with R").append(maxRow + 1)
                            .append("\n");
                }
            }

            if (Math.abs(matrix[k][k]) < 1e-12) {
                throw new ArithmeticException("Zero pivot found. Try Partial Pivoting.");
            }

            for (int i = k + 1; i < n; i++) {
                double factor = matrix[i][k] / matrix[k][k];

                sb.append(String.format("R%d = R%d - (%.6f)R%d%n",
                        i + 1, i + 1, factor, k + 1));

                for (int j = k; j <= n; j++) {
                    matrix[i][j] = matrix[i][j] - factor * matrix[k][j];
                }
            }

            sb.append("After step ").append(k + 1).append(":\n");
            sb.append(formatMatrix(matrix)).append("\n");
        }

        double[] solution = backSubstitution(matrix);

        sb.append("Final Solution:\n");
        sb.append(formatVector(solution));

        return sb.toString();
    }

    public static String luDecomposition(double[][] augmentedMatrix) {
        int n = augmentedMatrix.length;

        double[][] A = new double[n][n];
        double[] b = new double[n];

        for (int i = 0; i < n; i++) {
            System.arraycopy(augmentedMatrix[i], 0, A[i], 0, n);
            b[i] = augmentedMatrix[i][n];
        }

        double[][] L = new double[n][n];
        double[][] U = new double[n][n];

        for (int i = 0; i < n; i++) {
            L[i][i] = 1.0;
        }

        for (int k = 0; k < n; k++) {

            for (int j = k; j < n; j++) {
                double sum = 0;

                for (int s = 0; s < k; s++) {
                    sum += L[k][s] * U[s][j];
                }

                U[k][j] = A[k][j] - sum;
            }

            if (Math.abs(U[k][k]) < 1e-12) {
                throw new ArithmeticException("Zero pivot found in LU decomposition.");
            }

            for (int i = k + 1; i < n; i++) {
                double sum = 0;

                for (int s = 0; s < k; s++) {
                    sum += L[i][s] * U[s][k];
                }

                L[i][k] = (A[i][k] - sum) / U[k][k];
            }
        }

        double[] y = forwardSubstitution(L, b);
        double[] x = backSubstitution(U, y);

        StringBuilder sb = new StringBuilder();

        sb.append("LU DECOMPOSITION - DOOLITTLE METHOD\n");
        sb.append("L Matrix:\n");
        sb.append(formatMatrix(L)).append("\n");

        sb.append("U Matrix:\n");
        sb.append(formatMatrix(U)).append("\n");

        sb.append("Forward substitution result y:\n");
        sb.append(formatVector(y)).append("\n");

        sb.append("Final Solution x:\n");
        sb.append(formatVector(x));

        return sb.toString();
    }

    private static double[] backSubstitution(double[][] augmentedMatrix) {
        int n = augmentedMatrix.length;
        double[] x = new double[n];

        for (int i = n - 1; i >= 0; i--) {
            double sum = augmentedMatrix[i][n];

            for (int j = i + 1; j < n; j++) {
                sum -= augmentedMatrix[i][j] * x[j];
            }

            if (Math.abs(augmentedMatrix[i][i]) < 1e-12) {
                throw new ArithmeticException("No unique solution exists.");
            }

            x[i] = sum / augmentedMatrix[i][i];
        }

        return x;
    }

    private static double[] backSubstitution(double[][] U, double[] y) {
        int n = U.length;
        double[] x = new double[n];

        for (int i = n - 1; i >= 0; i--) {
            double sum = y[i];

            for (int j = i + 1; j < n; j++) {
                sum -= U[i][j] * x[j];
            }

            if (Math.abs(U[i][i]) < 1e-12) {
                throw new ArithmeticException("No unique solution exists.");
            }

            x[i] = sum / U[i][i];
        }

        return x;
    }

    private static double[] forwardSubstitution(double[][] L, double[] b) {
        int n = L.length;
        double[] y = new double[n];

        for (int i = 0; i < n; i++) {
            double sum = b[i];

            for (int j = 0; j < i; j++) {
                sum -= L[i][j] * y[j];
            }

            if (Math.abs(L[i][i]) < 1e-12) {
                throw new ArithmeticException("No unique solution exists.");
            }

            y[i] = sum / L[i][i];
        }

        return y;
    }

    private static double[][] copy(double[][] original) {
        double[][] copied = new double[original.length][original[0].length];

        for (int i = 0; i < original.length; i++) {
            copied[i] = Arrays.copyOf(original[i], original[i].length);
        }

        return copied;
    }

    private static String formatMatrix(double[][] matrix) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                sb.append(String.format("%12.6f", matrix[i][j]));
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    private static String formatVector(double[] vector) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < vector.length; i++) {
            sb.append(String.format("x%d = %.10f%n", i + 1, vector[i]));
        }

        return sb.toString();
    }
}