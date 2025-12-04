/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gym;

import java.util.Date;
import javax.swing.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author User
 */
public class FormJadwalKelasGym {

    // ====================== KONEKSI ======================
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/db_gym",
                "root",
                ""
        );
    }

    // ====================== LOAD TABLE ======================
    public static void loadData(DefaultTableModel model) {
        model.setRowCount(0);

        try (Connection conn = getConnection()) {

            String sql = """
                    SELECT j.id, j.nama_kelas, j.hari, j.jam, i.nama AS instruktur
                    FROM jadwal_kelas j
                    JOIN instruktur_gym i ON j.instruktur_id = i.id
                """;

            ResultSet rs = conn.createStatement().executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama_kelas"),
                        rs.getString("hari"),
                        rs.getString("jam"),
                        rs.getString("instruktur")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== LOAD COMBO INSTRUKTUR ======================
    public static void loadInstruktur(JComboBox<String> cbInstruktur) {
        cbInstruktur.removeAllItems();

        try (Connection conn = getConnection()) {

            ResultSet rs = conn.createStatement().executeQuery("SELECT id, nama FROM instruktur_gym");

            while (rs.next()) {
                cbInstruktur.addItem(rs.getInt("id") + " - " + rs.getString("nama"));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== MAIN APP ======================
    public static void main(String[] args) {

        JFrame frame = new JFrame("Form Jadwal Kelas Gym");
        frame.setSize(720, 550);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblNama = new JLabel("Nama Kelas:");
        lblNama.setBounds(20, 20, 150, 25);
        frame.add(lblNama);

        JTextField txtNamaKelas = new JTextField();
        txtNamaKelas.setBounds(150, 20, 220, 25);
        frame.add(txtNamaKelas);

        JLabel lblHari = new JLabel("Hari:");
        lblHari.setBounds(20, 60, 150, 25);
        frame.add(lblHari);

        String[] hariList = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
        JComboBox<String> cbHari = new JComboBox<>(hariList);
        cbHari.setBounds(150, 60, 220, 25);
        frame.add(cbHari);

        JLabel lblJam = new JLabel("Jam Kelas:");
        lblJam.setBounds(20, 100, 150, 25);
        frame.add(lblJam);

        TimePicker timePicker = new TimePicker();
        timePicker.setBounds(150, 100, 220, 25);
        frame.add(timePicker);

        JLabel lblInstruktur = new JLabel("Instruktur:");
        lblInstruktur.setBounds(20, 140, 150, 25);
        frame.add(lblInstruktur);

        JComboBox<String> cbInstruktur = new JComboBox<>();
        cbInstruktur.setBounds(150, 140, 220, 25);
        frame.add(cbInstruktur);

        // Load data instruktur ke combo
        loadInstruktur(cbInstruktur);

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(20, 190, 150, 30);
        frame.add(btnSimpan);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(180, 190, 150, 30);
        frame.add(btnUpdate);

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBounds(340, 190, 150, 30);
        frame.add(btnHapus);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(500, 190, 150, 30);
        frame.add(btnReset);

        // TABLE
        String[] kolom = {"ID", "Nama Kelas", "Hari", "Jam", "Instruktur"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);
        JTable tabel = new JTable(model);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 240, 660, 260);
        frame.add(scroll);

        // Load awal
        loadData(model);

        // ====================== EVENT SIMPAN ======================
        btnSimpan.addActionListener(e -> {

            String nama = txtNamaKelas.getText().trim();
            String hari = cbHari.getSelectedItem().toString();
            String jam = timePicker.getTime();
            String instrukturCombo = (String) cbInstruktur.getSelectedItem();
            
            int row = tabel.getSelectedRow();

            if (nama.isEmpty() || jam.isEmpty() || instrukturCombo == null) {
                JOptionPane.showMessageDialog(frame, "Semua field wajib diisi!");
                return;
            }

            int instrukturId = Integer.parseInt(instrukturCombo.split(" - ")[0]);

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO jadwal_kelas (nama_kelas, hari, jam, instruktur_id) VALUES (?,?,?,?)"
                );

                stmt.setString(1, nama);
                stmt.setString(2, hari);
                stmt.setString(3, jam);
                stmt.setInt(4, instrukturId);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Jadwal berhasil ditambahkan!");

                loadData(model);

                
                txtNamaKelas.setText("");
                timePicker.setTime("00:00");
                cbHari.setSelectedIndex(0);
                cbInstruktur.setSelectedIndex(0);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        // ====================== EVENT UPDATE ======================
        btnUpdate.addActionListener(e -> {

            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih data dulu!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            String nama = txtNamaKelas.getText().trim();
            String hari = cbHari.getSelectedItem().toString();
            String jam = timePicker.getTime();

            String instrukturCombo = (String) cbInstruktur.getSelectedItem();
            int instrukturId = Integer.parseInt(instrukturCombo.split(" - ")[0]);

            if (nama.isEmpty() || jam.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Semua field wajib diisi!");
                return;
            }

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE jadwal_kelas SET nama_kelas=?, hari=?, jam=?, instruktur_id=? WHERE id=?"
                );

                stmt.setString(1, nama);
                stmt.setString(2, hari);
                stmt.setString(3, jam);
                stmt.setInt(4, instrukturId);
                stmt.setInt(5, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil diupdate!");

                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }

        });

        // ====================== EVENT HAPUS ======================
        btnHapus.addActionListener(e -> {

            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih data yang mau dihapus!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM jadwal_kelas WHERE id=?"
                );
                stmt.setInt(1, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil dihapus!");

                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }

        });

        // ====================== KLIK TABEL → ISI FORM ======================
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {

                int row = tabel.getSelectedRow();

                txtNamaKelas.setText(model.getValueAt(row, 1).toString());
                cbHari.setSelectedItem(model.getValueAt(row, 2).toString());
                timePicker.setTime(model.getValueAt(row, 3).toString());

                String instruktur = model.getValueAt(row, 4).toString();

                // Pilih combo berdasarkan nama instruktur
                for (int i = 0; i < cbInstruktur.getItemCount(); i++) {
                    String item = cbInstruktur.getItemAt(i);
                    if (item.contains(" - " + instruktur)) {
                        cbInstruktur.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });

        // ====================== RESET ======================
        btnReset.addActionListener(e -> {
            txtNamaKelas.setText("");
            timePicker.setTime("00:00");  // atau jam default
            cbHari.setSelectedIndex(0);
            cbInstruktur.setSelectedIndex(0);
        });

        frame.setVisible(true);
    }
}
