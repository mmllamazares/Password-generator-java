package passwordgen;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;

public class PasswordGeneratorGUI extends JFrame {
    private final PasswordGenerator generator = new PasswordGenerator();

    private JTextField lengthField;
    private JCheckBox lowerBox, upperBox, digitsBox, symbolsBox;
    private JTextArea resultArea;
    private JLabel strengthLabel;

    public PasswordGeneratorGUI() {
        setTitle("Generador de Contraseñas Seguras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top panel - options
        JPanel top = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel opts = new JPanel(new FlowLayout(FlowLayout.LEFT));
        opts.add(new JLabel("Longitud:"));
        lengthField = new JTextField("12", 4);
        opts.add(lengthField);

        lowerBox = new JCheckBox("Minúsculas", true);
        upperBox = new JCheckBox("Mayúsculas", true);
        digitsBox = new JCheckBox("Dígitos", true);
        symbolsBox = new JCheckBox("Símbolos", false);
        opts.add(lowerBox);
        opts.add(upperBox);
        opts.add(digitsBox);
        opts.add(symbolsBox);

        top.add(opts);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton genBtn = new JButton("Generar");
        genBtn.addActionListener(this::onGenerate);
        buttons.add(genBtn);

        JButton copyBtn = new JButton("Copiar");
        copyBtn.addActionListener(this::onCopy);
        buttons.add(copyBtn);

        JButton exitBtn = new JButton("Salir");
        exitBtn.addActionListener(e -> System.exit(0));
        buttons.add(exitBtn);

        top.add(buttons);

        content.add(top, BorderLayout.NORTH);

        // Center - result
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        content.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // Bottom - strength
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        strengthLabel = new JLabel("Fortaleza: -");
        bottom.add(strengthLabel);
        content.add(bottom, BorderLayout.SOUTH);

        setContentPane(content);
    }

    private void onGenerate(ActionEvent e) {
        int length;
        try {
            length = Integer.parseInt(lengthField.getText().trim());
            if (length <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Introduce un número válido para la longitud.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean useLower = lowerBox.isSelected();
        boolean useUpper = upperBox.isSelected();
        boolean useDigits = digitsBox.isSelected();
        boolean useSymbols = symbolsBox.isSelected();

        String pwd = generator.generate(length, useLower, useUpper, useDigits, useSymbols);
        resultArea.setText(pwd);
        PasswordGenerator.Strength s = generator.assessStrength(pwd);
        strengthLabel.setText("Fortaleza: " + s.name().replace('_', ' '));
    }

    private void onCopy(ActionEvent e) {
        String text = resultArea.getText();
        if (text == null || text.isEmpty()) return;
        Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
        cb.setContents(new StringSelection(text), null);
        JOptionPane.showMessageDialog(this, "Contraseña copiada al portapapeles.", "Copiada", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showGui() {
        SwingUtilities.invokeLater(() -> {
            PasswordGeneratorGUI gui = new PasswordGeneratorGUI();
            gui.setVisible(true);
        });
    }
}

