package numericalcalculator;

import javax.swing.SwingUtilities;
import numericalcalculator.ui.CalculatorFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CalculatorFrame().setVisible(true);
            }
        });
    }
}