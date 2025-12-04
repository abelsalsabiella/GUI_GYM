/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.gym;

import javax.swing.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

/**
 *
 * @author User
 */
public class FormRegistrasiGym {

    // ====================== METHOD KONEKSI ======================
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/db_gym",
                "root",
                ""
        );
    }

    // ====================== METHOD LOAD DATA ======================
    public static void loadData(DefaultTableModel model) {
        model.setRowCount(0);

        try (Connection conn = getConnection()) {

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM member_gym");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("usia"),
                        rs.getString("paket")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== MAIN APP ======================
    public static void main(String[] args) {

        JFrame frame = new JFrame("Form Registrasi Member Gym");
        frame.setSize(620, 500);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblNama = new JLabel("Nama Member:");
        lblNama.setBounds(20, 20, 120, 25);
        frame.add(lblNama);

        JTextField txtNama = new JTextField();
        txtNama.setBounds(150, 20, 200, 25);
        frame.add(txtNama);

        JLabel lblUsia = new JLabel("Usia:");
        lblUsia.setBounds(20, 60, 120, 25);
        frame.add(lblUsia);

        JTextField txtUsia = new JTextField();
        txtUsia.setBounds(150, 60, 200, 25);
        frame.add(txtUsia);

        JLabel lblPaket = new JLabel("Paket Gym:");
        lblPaket.setBounds(20, 100, 120, 25);
        frame.add(lblPaket);

        String[] paketGym = {"Bulanan", "3 Bulan", "Tahunan"};
        JComboBox<String> cbPaket = new JComboBox<>(paketGym);
        cbPaket.setBounds(150, 100, 200, 25);
        frame.add(cbPaket);

        JButton btnSimpan = new JButton("Daftar Member");
        btnSimpan.setBounds(20, 150, 120, 30);
        frame.add(btnSimpan);

        JButton btnHapus = new JButton("Hapus Data");
        btnHapus.setBounds(150, 150, 120, 30);
        frame.add(btnHapus);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(280, 150, 120, 30);
        frame.add(btnReset);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(410, 150, 120, 30);
        frame.add(btnRefresh);

        String[] kolom = {"ID", "Nama", "Usia", "Paket"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);
        JTable tabel = new JTable(model);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 200, 560, 240);
        frame.add(scroll);

        // Load data awal
        loadData(model);

        // =============== EVENT SIMPAN ===============
        btnSimpan.addActionListener(e -> {

            String nama = txtNama.getText().trim();
            String usiaStr = txtUsia.getText().trim();
            String paket = cbPaket.getSelectedItem().toString();

            if (nama.isEmpty() || usiaStr.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Nama dan Usia wajib diisi!");
                return;
            }

            int usia;
            try {
                usia = Integer.parseInt(usiaStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Usia harus angka!");
                return;
            }

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO member_gym (nama, usia, paket) VALUES (?,?,?)"
                );

                stmt.setString(1, nama);
                stmt.setInt(2, usia);
                stmt.setString(3, paket);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Berhasil didaftarkan!");

                loadData(model);
                
                txtNama.setText("");
                txtUsia.setText("");
                cbPaket.setSelectedIndex(0);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        // =============== EVENT HAPUS ===============
        btnHapus.addActionListener(e -> {

            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris yang mau dihapus!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM member_gym WHERE id=?"
                );
                stmt.setInt(1, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil dihapus!");

                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        // =============== EVENT RESET ===============
        btnReset.addActionListener(e -> {
            txtNama.setText("");
            txtUsia.setText("");
            cbPaket.setSelectedIndex(0);
        });
        
        // EVENT REFRESH
        btnRefresh.addActionListener(e -> {
           loadData(model); 
        });

        frame.setVisible(true);
    }
}