/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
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
public class FormInstrukturGym {

    // ====================== KONEKSI DATABASE ======================
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/db_gym",
                "root",
                ""
        );
    }

    // ====================== LOAD DATA ======================
    public static void loadData(DefaultTableModel model) {
        model.setRowCount(0);

        try (Connection conn = getConnection()) {

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM instruktur_gym");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("usia"),
                        rs.getString("keahlian"),
                        rs.getString("nomor_telepon")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== MAIN APP ======================
    public static void main(String[] args) {

        JFrame frame = new JFrame("Form Data Instruktur Gym");
        frame.setSize(700, 550);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblNama = new JLabel("Nama Instruktur:");
        lblNama.setBounds(20, 20, 150, 25);
        frame.add(lblNama);

        JTextField txtNama = new JTextField();
        txtNama.setBounds(170, 20, 200, 25);
        frame.add(txtNama);

        JLabel lblUsia = new JLabel("Usia:");
        lblUsia.setBounds(20, 60, 150, 25);
        frame.add(lblUsia);

        JTextField txtUsia = new JTextField();
        txtUsia.setBounds(170, 60, 200, 25);
        frame.add(txtUsia);
//        
//        txtUsia.addKeyListener(new KeyAdapter() {
//            @Override
//            public void keyTyped(KeyEvent e) {
//                char c = e.getKeyChar();
//                if (!Character.isDigit(c) && c != '\b') {
//                    e.consume(); // blok huruf
//                }
//            }
//        });

        JLabel lblKeahlian = new JLabel("Keahlian:");
        lblKeahlian.setBounds(20, 100, 150, 25);
        frame.add(lblKeahlian);

        JTextField txtKeahlian = new JTextField();
        txtKeahlian.setBounds(170, 100, 200, 25);
        frame.add(txtKeahlian);

        JLabel lblTelp = new JLabel("Nomor Telepon:");
        lblTelp.setBounds(20, 140, 150, 25);
        frame.add(lblTelp);

        JTextField txtTelp = new JTextField();
        txtTelp.setBounds(170, 140, 200, 25);
        frame.add(txtTelp);
        
        txtTelp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '\b') {
                    e.consume(); // blok huruf
                }
            }
        });

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(20, 190, 140, 30);
        frame.add(btnSimpan);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(170, 190, 140, 30);
        frame.add(btnUpdate);

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBounds(320, 190, 140, 30);
        frame.add(btnHapus);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(470, 190, 140, 30);
        frame.add(btnReset);

        // TABLE
        String[] kolom = {"ID", "Nama", "Usia", "Keahlian", "Telepon"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);
        JTable tabel = new JTable(model);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 240, 640, 260);
        frame.add(scroll);

        // Load awal
        loadData(model);

        // =============== EVENT SIMPAN ===============
        btnSimpan.addActionListener(e -> {

            String nama = txtNama.getText().trim();
            String usiaStr = txtUsia.getText().trim();
            String keahlian = txtKeahlian.getText().trim();
            String telp = txtTelp.getText().trim();

            if (nama.isEmpty() || usiaStr.isEmpty() || keahlian.isEmpty() || telp.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Semua field wajib diisi!");
                return;
            }
            
            

            int usia;
            try {
                usia = Integer.parseInt(usiaStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Usia harus angka!");
                return;
            }
            
            // Validasi nomor telepon HARUS angka
            if (!telp.matches("\\d+")) {
                JOptionPane.showMessageDialog(frame, "Nomor telepon harus angka!");
                return;
            }


            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO instruktur_gym (nama, usia, keahlian, nomor_telepon) VALUES (?,?,?,?)"
                );

                stmt.setString(1, nama);
                stmt.setInt(2, usia);
                stmt.setString(3, keahlian);
                stmt.setString(4, telp);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Instruktur berhasil ditambahkan!");

                loadData(model);
                txtNama.setText("");
                txtUsia.setText("");
                txtKeahlian.setText("");
                txtTelp.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        // =============== EVENT UPDATE ===============
        btnUpdate.addActionListener(e -> {

            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih data dulu!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            String nama = txtNama.getText().trim();
            String usiaStr = txtUsia.getText().trim();
            String keahlian = txtKeahlian.getText().trim();
            String telp = txtTelp.getText().trim();

            if (nama.isEmpty() || usiaStr.isEmpty() || keahlian.isEmpty() || telp.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Semua field wajib diisi!");
                return;
            }

            int usia;
            try {
                usia = Integer.parseInt(usiaStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Usia harus angka!");
                return;
            }
            
            // Validasi nomor telepon HARUS angka
 

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE instruktur_gym SET nama=?, usia=?, keahlian=?, nomor_telepon=? WHERE id=?"
                );

                stmt.setString(1, nama);
                stmt.setInt(2, usia);
                stmt.setString(3, keahlian);
                stmt.setString(4, telp);
                stmt.setInt(5, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil diupdate!");

                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }

        });

        // =============== EVENT HAPUS ===============
        btnHapus.addActionListener(e -> {

            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih data yang mau dihapus!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM instruktur_gym WHERE id=?"
                );
                stmt.setInt(1, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil dihapus!");

                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }

        });

        // =============== EVENT KLIK TABEL ===============
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tabel.getSelectedRow();

                txtNama.setText(model.getValueAt(row, 1).toString());
                txtUsia.setText(model.getValueAt(row, 2).toString());
                txtKeahlian.setText(model.getValueAt(row, 3).toString());
                txtTelp.setText(model.getValueAt(row, 4).toString());

                // ===== Mode Update =====
                btnSimpan.setEnabled(false); 
                btnUpdate.setEnabled(true);
            }
        });


        // =============== RESET ===============
        btnReset.addActionListener(e -> {
            txtNama.setText("");
            txtUsia.setText("");
            txtKeahlian.setText("");
            txtTelp.setText("");

            // ===== Kembali ke mode input normal =====
            btnSimpan.setEnabled(true); 
            btnUpdate.setEnabled(true);
        });

        frame.setVisible(true);
    }
}
