package com.reservation.ui;

import com.reservation.dao.ReservationDao;
import com.reservation.model.Reservation;
import com.reservation.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;

/** Cancellation form: enter PNR, fetch details, confirm and delete the booking. */
public class CancellationPanel extends JPanel {

    private final JTextField pnrField = new JTextField(14);
    private final JTextArea detailsArea = new JTextArea(10, 36);
    private final JButton cancelBtn = new JButton("Confirm Cancellation");
    private final ReservationDao dao = new ReservationDao();

    private Reservation current; // the booking currently displayed

    public CancellationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("PNR Number:"));
        top.add(pnrField);
        JButton fetchBtn = new JButton("Fetch");
        top.add(fetchBtn);

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        detailsArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        cancelBtn.setEnabled(false);
        JPanel bottom = new JPanel();
        bottom.add(cancelBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        fetchBtn.addActionListener(e -> fetch());
        pnrField.addActionListener(e -> fetch());
        cancelBtn.addActionListener(e -> cancel());
    }

    private void fetch() {
        String pnr = pnrField.getText().trim();
        current = null;
        cancelBtn.setEnabled(false);
        detailsArea.setText("");

        if (Validator.isBlank(pnr)) {
            warn("Please enter a PNR number.");
            return;
        }
        if (!Validator.isValidPnr(pnr)) {
            warn("PNR must be a 10-digit number.");
            return;
        }
        try {
            Reservation r = dao.findByPnr(pnr);
            if (r == null) {
                detailsArea.setText("No booking found for PNR " + pnr + ".");
                return;
            }
            current = r;
            detailsArea.setText(r.toDisplayText());
            cancelBtn.setEnabled(true);
        } catch (SQLException ex) {
            warn("Database error: " + ex.getMessage());
        }
    }

    private void cancel() {
        if (current == null) return;

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel the booking with PNR " + current.getPnr() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        try {
            if (dao.deleteByPnr(current.getPnr())) {
                JOptionPane.showMessageDialog(this,
                        "Booking with PNR " + current.getPnr() + " has been cancelled.",
                        "Cancellation Successful", JOptionPane.INFORMATION_MESSAGE);
                pnrField.setText("");
                detailsArea.setText("");
                cancelBtn.setEnabled(false);
                current = null;
            } else {
                warn("The booking could not be found. It may already have been cancelled.");
            }
        } catch (SQLException ex) {
            warn("Database error: " + ex.getMessage());
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
