package com.reservation.ui;

import com.reservation.dao.ReservationDao;
import com.reservation.dao.TrainDao;
import com.reservation.model.Reservation;
import com.reservation.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;

/** Reservation form: validates input, saves the booking, shows a confirmation with the PNR. */
public class ReservationPanel extends JPanel {

    private static final String[] CLASS_TYPES = {
            "Sleeper (SL)", "AC 3 Tier (3A)", "AC 2 Tier (2A)",
            "AC First Class (1A)", "Chair Car (CC)", "Second Sitting (2S)"
    };

    private final JTextField nameField = new JTextField(20);
    private final JTextField trainNoField = new JTextField(20);
    private final JTextField trainNameField = new JTextField(20);
    private final JComboBox<String> classCombo = new JComboBox<>(CLASS_TYPES);
    private final JTextField dateField = new JTextField(20);
    private final JTextField sourceField = new JTextField(20);
    private final JTextField destField = new JTextField(20);

    private final TrainDao trainDao = new TrainDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final String username;

    public ReservationPanel(String username) {
        this.username = username;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        trainNameField.setEditable(false);
        trainNameField.setBackground(new Color(238, 238, 238));
        dateField.setToolTipText("Format: " + Validator.DATE_PATTERN);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        int row = 0;
        addRow(gc, row++, "Passenger Name *", nameField);
        addRow(gc, row++, "Train Number *", trainNoField);
        addRow(gc, row++, "Train Name (auto)", trainNameField);
        addRow(gc, row++, "Class Type *", classCombo);
        addRow(gc, row++, "Date of Journey * (dd-MM-yyyy)", dateField);
        addRow(gc, row++, "Source Station *", sourceField);
        addRow(gc, row++, "Destination Station *", destField);

        JButton bookBtn = new JButton("Book Ticket");
        JButton clearBtn = new JButton("Clear");
        JPanel buttons = new JPanel();
        buttons.add(bookBtn);
        buttons.add(clearBtn);
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        add(buttons, gc);

        // Auto-populate the train name whenever the train number changes
        trainNoField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { lookupTrain(); }
            public void removeUpdate(DocumentEvent e) { lookupTrain(); }
            public void changedUpdate(DocumentEvent e) { lookupTrain(); }
        });

        bookBtn.addActionListener(e -> book());
        clearBtn.addActionListener(e -> clearForm());
    }

    private void addRow(GridBagConstraints gc, int row, String label, java.awt.Component field) {
        gc.gridy = row; gc.gridwidth = 1;
        gc.gridx = 0; gc.weightx = 0;
        add(new JLabel(label), gc);
        gc.gridx = 1; gc.weightx = 1;
        add(field, gc);
    }

    private void lookupTrain() {
        String txt = trainNoField.getText().trim();
        if (!Validator.isNumeric(txt)) {
            trainNameField.setText("");
            return;
        }
        try {
            String name = trainDao.findNameByNumber(Integer.parseInt(txt));
            trainNameField.setText(name != null ? name : "");
        } catch (SQLException ex) {
            trainNameField.setText("");
        }
    }

    private void book() {
        String name = nameField.getText().trim();
        String trainNoTxt = trainNoField.getText().trim();
        String dateTxt = dateField.getText().trim();
        String source = sourceField.getText().trim();
        String dest = destField.getText().trim();

        // ---- Validation ----
        if (Validator.isBlank(name) || Validator.isBlank(trainNoTxt) || Validator.isBlank(dateTxt)
                || Validator.isBlank(source) || Validator.isBlank(dest)) {
            error("All fields marked * are required.");
            return;
        }
        if (!Validator.isValidName(name)) {
            error("Passenger name may contain only letters, spaces, '.', '-' and apostrophes (2-60 chars).");
            return;
        }
        if (!Validator.isNumeric(trainNoTxt)) {
            error("Train number must be numeric.");
            return;
        }
        LocalDate date = Validator.parseDate(dateTxt);
        if (date == null) {
            error("Invalid date. Use the format " + Validator.DATE_PATTERN + " (e.g. 25-12-2026).");
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            error("Date of journey cannot be in the past.");
            return;
        }
        if (source.equalsIgnoreCase(dest)) {
            error("Source and destination stations must be different.");
            return;
        }

        try {
            int trainNo = Integer.parseInt(trainNoTxt);
            String trainName = trainDao.findNameByNumber(trainNo);
            if (trainName == null) {
                error("Train number " + trainNo + " was not found.");
                return;
            }

            Reservation r = new Reservation(name, trainNo, trainName,
                    (String) classCombo.getSelectedItem(), Validator.formatDate(date), source, dest);
            Reservation saved = reservationDao.save(r, username);

            showConfirmation(saved);
            clearForm();
        } catch (SQLException ex) {
            error("Database error: " + ex.getMessage());
        }
    }

    private void showConfirmation(Reservation r) {
        JTextArea area = new JTextArea(r.toDisplayText());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(new JPanel().getBackground());
        JOptionPane.showMessageDialog(this, area,
                "Booking Confirmed - PNR " + r.getPnr(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        nameField.setText("");
        trainNoField.setText("");
        trainNameField.setText("");
        classCombo.setSelectedIndex(0);
        dateField.setText("");
        sourceField.setText("");
        destField.setText("");
        nameField.requestFocusInWindow();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}
