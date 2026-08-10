package numericalcalculator.ui;

import numericalcalculator.methods.MatrixMethods;
import numericalcalculator.methods.RootMethods;

import javax.swing.*;
import java.awt.*;

public class CalculatorFrame extends JFrame {
    private JTextField fField, gField, aField, bField, x0Field, x1Field, toleranceField, maxIterField;
    private JComboBox<String> rootMethodBox;
    private JTextArea rootOutputArea;

    private JComboBox<String> matrixMethodBox;
    private JTextArea matrixInputArea, matrixOutputArea;

    public CalculatorFrame() {
        setTitle("Numerical Analysis Calculator - Group 6");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Root Finding", createRootPanel());
        tabbedPane.addTab("Matrix Solvers", createMatrixPanel());

        add(tabbedPane);
    }

    private JPanel createRootPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(0, 4, 8, 8));

        rootMethodBox = new JComboBox<String>(new String[] {
                "Bisection",
                "Regula Falsi",
                "Newton-Raphson",
                "Secant",
                "Fixed Point Iteration"
        });

        fField = new JTextField("x^3 - x - 2");
        gField = new JTextField("(x+2)^(1/3)");
        aField = new JTextField("1");
        bField = new JTextField("2");
        x0Field = new JTextField("1.5");
        x1Field = new JTextField("2");
        toleranceField = new JTextField("0");
        maxIterField = new JTextField("50");

        inputPanel.add(new JLabel("Method:"));
        inputPanel.add(rootMethodBox);
        inputPanel.add(new JLabel("f(x):"));
        inputPanel.add(fField);

        inputPanel.add(new JLabel("g(x) for Fixed Point:"));
        inputPanel.add(gField);
        inputPanel.add(new JLabel("a / lower interval:"));
        inputPanel.add(aField);

        inputPanel.add(new JLabel("b / upper interval:"));
        inputPanel.add(bField);
        inputPanel.add(new JLabel("x0:"));
        inputPanel.add(x0Field);

        inputPanel.add(new JLabel("x1 for Secant:"));
        inputPanel.add(x1Field);
        inputPanel.add(new JLabel("Tolerance:"));
        inputPanel.add(toleranceField);

        inputPanel.add(new JLabel("Maximum Iteration:"));
        inputPanel.add(maxIterField);

        JButton solveButton = new JButton("Solve Root Method");
        solveButton.addActionListener(e -> solveRootMethod());

        rootOutputArea = new JTextArea();
        rootOutputArea.setEditable(false);
        rootOutputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(rootOutputArea), BorderLayout.CENTER);
        mainPanel.add(solveButton, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createMatrixPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        matrixMethodBox = new JComboBox<String>(new String[] {
                "Gaussian Elimination",
                "Partial Pivoting",
                "LU Decomposition"
        });

        topPanel.add(new JLabel("Matrix Method:"), BorderLayout.WEST);
        topPanel.add(matrixMethodBox, BorderLayout.CENTER);

        matrixInputArea = new JTextArea(
                "2 1 -1 8\n" +
                        "-3 -1 2 -11\n" +
                        "-2 1 2 -3"
        );

        matrixInputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        matrixInputArea.setBorder(BorderFactory.createTitledBorder(
                "Enter augmented matrix [A|b]. Example: 3 equations = 3 rows and 4 columns"
        ));

        matrixOutputArea = new JTextArea();
        matrixOutputArea.setEditable(false);
        matrixOutputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        matrixOutputArea.setBorder(BorderFactory.createTitledBorder("Output"));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(matrixInputArea),
                new JScrollPane(matrixOutputArea)
        );
        splitPane.setDividerLocation(400);

        JButton solveButton = new JButton("Solve Matrix Method");
        solveButton.addActionListener(e -> solveMatrixMethod());

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(solveButton, BorderLayout.SOUTH);

        return mainPanel;
    }

    private void solveRootMethod() {
        try {
            String method = (String) rootMethodBox.getSelectedItem();

            String fExpression = fField.getText();
            String gExpression = gField.getText();

            double a = Double.parseDouble(aField.getText().trim());
            double b = Double.parseDouble(bField.getText().trim());
            double x0 = Double.parseDouble(x0Field.getText().trim());
            double x1 = Double.parseDouble(x1Field.getText().trim());
            double tolerance = Double.parseDouble(toleranceField.getText().trim());
            int maxIteration = Integer.parseInt(maxIterField.getText().trim());

            String result;

            if ("Bisection".equals(method)) {
                result = RootMethods.bisection(fExpression, a, b, tolerance, maxIteration);
            } else if ("False Position".equals(method)) {
                result = RootMethods.falsePosition(fExpression, a, b, tolerance, maxIteration);
            } else if ("Newton-Raphson".equals(method)) {
                result = RootMethods.newtonRaphson(fExpression, x0, tolerance, maxIteration);
            } else if ("Secant".equals(method)) {
                result = RootMethods.secant(fExpression, x0, x1, tolerance, maxIteration);
            } else if ("Fixed Point Iteration".equals(method)) {
                result = RootMethods.fixedPointIteration(gExpression, x0, tolerance, maxIteration);
            } else {
                result = "Invalid method selected.";
            }

            rootOutputArea.setText(result);

        } catch (Exception ex) {
            rootOutputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void solveMatrixMethod() {
        try {
            String method = (String) matrixMethodBox.getSelectedItem();
            double[][] matrix = MatrixMethods.parseAugmentedMatrix(matrixInputArea.getText());

            String result;

            if ("Gaussian Elimination".equals(method)) {
                result = MatrixMethods.gaussianElimination(matrix, false);
            } else if ("Partial Pivoting".equals(method)) {
                result = MatrixMethods.gaussianElimination(matrix, true);
            } else if ("LU Decomposition".equals(method)) {
                result = MatrixMethods.luDecomposition(matrix);
            } else {
                result = "Invalid method selected.";
            }

            matrixOutputArea.setText(result);

        } catch (Exception ex) {
            matrixOutputArea.setText("Error: " + ex.getMessage());
        }
    }
}