/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gym;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
/**
 *
 * @author User
 */
public class FormPendaftaranKelasGym {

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
                SELECT p.id, m.nama AS member, k.nama_kelas AS kelas, 
                       p.tanggal_daftar, p.catatan
                FROM pendaftaran_kelas p
                JOIN member_gym m ON p.member_id = m.id
                JOIN jadwal_kelas k ON p.kelas_id = k.id
            """;

            ResultSet rs = conn.createStatement().executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("member"),
                        rs.getString("kelas"),
                        rs.getString("tanggal_daftar"),
                        rs.getString("catatan")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== LOAD COMBO MEMBER ======================
    public static void loadMember(JComboBox<String> cb) {
        cb.removeAllItems();

        try (Connection conn = getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT id, nama FROM member_gym");

            while (rs.next()) {
                cb.addItem(rs.getInt("id") + " - " + rs.getString("nama"));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== LOAD COMBO KELAS ======================
    public static void loadKelas(JComboBox<String> cb) {
        cb.removeAllItems();

        try (Connection conn = getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT id, nama_kelas FROM jadwal_kelas");

            while (rs.next()) {
                cb.addItem(rs.getInt("id") + " - " + rs.getString("nama_kelas"));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ====================== MAIN FORM ======================
    public static void main(String[] args) {

        JFrame frame = new JFrame("Form Pendaftaran Kelas Gym");
        frame.setSize(750, 550);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblMember = new JLabel("Member:");
        lblMember.setBounds(20, 20, 150, 25);
        frame.add(lblMember);

        JComboBox<String> cbMember = new JComboBox<>();
        cbMember.setBounds(150, 20, 250, 25);
        frame.add(cbMember);

        JLabel lblKelas = new JLabel("Kelas Gym:");
        lblKelas.setBounds(20, 60, 150, 25);
        frame.add(lblKelas);

        JComboBox<String> cbKelas = new JComboBox<>();
        cbKelas.setBounds(150, 60, 250, 25);
        frame.add(cbKelas);

        JLabel lblTanggal = new JLabel("Tanggal Daftar:");
        lblTanggal.setBounds(20, 100, 150, 25);
        frame.add(lblTanggal);

        SpinnerDateModel modelTanggal = new SpinnerDateModel();
        JSpinner spinnerTanggal = new JSpinner(modelTanggal);
        spinnerTanggal.setBounds(150, 100, 250, 25);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinnerTanggal, "yyyy-MM-dd");
        spinnerTanggal.setEditor(dateEditor);
        frame.add(spinnerTanggal);

        JLabel lblCatatan = new JLabel("Catatan:");
        lblCatatan.setBounds(20, 140, 150, 25);
        frame.add(lblCatatan);

        JTextField txtCatatan = new JTextField();
        txtCatatan.setBounds(150, 140, 250, 25);
        frame.add(txtCatatan);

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
        String[] kolom = {"ID", "Member", "Kelas", "Tanggal", "Catatan"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);
        JTable tabel = new JTable(model);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(20, 240, 700, 260);
        frame.add(scroll);

        // Load combo
        loadMember(cbMember);
        loadKelas(cbKelas);

        // Load tabel
        loadData(model);

        // ====================== SIMPAN ======================
        btnSimpan.addActionListener(e -> {

            try (Connection conn = getConnection()) {

                String memberCombo = (String) cbMember.getSelectedItem();
                String kelasCombo = (String) cbKelas.getSelectedItem();
                String catatan = txtCatatan.getText().trim();

                if (memberCombo == null || kelasCombo == null) {
                    JOptionPane.showMessageDialog(frame, "Isi semua field!");
                    return;
                }

                int memberId = Integer.parseInt(memberCombo.split(" - ")[0]);
                int kelasId = Integer.parseInt(kelasCombo.split(" - ")[0]);

                Date d = (Date) spinnerTanggal.getValue();
                String tanggal = new SimpleDateFormat("yyyy-MM-dd").format(d);

                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO pendaftaran_kelas (member_id, kelas_id, tanggal_daftar, catatan) VALUES (?,?,?,?)"
                );
                stmt.setInt(1, memberId);
                stmt.setInt(2, kelasId);
                stmt.setString(3, tanggal);
                stmt.setString(4, catatan);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Pendaftaran berhasil!");

                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // ====================== UPDATE ======================
        btnUpdate.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih data dulu!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            try (Connection conn = getConnection()) {

                String memberCombo = (String) cbMember.getSelectedItem();
                String kelasCombo = (String) cbKelas.getSelectedItem();
                String catatan = txtCatatan.getText().trim();

                int memberId = Integer.parseInt(memberCombo.split(" - ")[0]);
                int kelasId = Integer.parseInt(kelasCombo.split(" - ")[0]);

                Date d = (Date) spinnerTanggal.getValue();
                String tanggal = new SimpleDateFormat("yyyy-MM-dd").format(d);

                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE pendaftaran_kelas SET member_id=?, kelas_id=?, tanggal_daftar=?, catatan=? WHERE id=?"
                );

                stmt.setInt(1, memberId);
                stmt.setInt(2, kelasId);
                stmt.setString(3, tanggal);
                stmt.setString(4, catatan);
                stmt.setInt(5, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil diupdate!");
                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // ====================== HAPUS ======================
        btnHapus.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih data dulu!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            try (Connection conn = getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM pendaftaran_kelas WHERE id=?"
                );
                stmt.setInt(1, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Data berhasil dihapus!");
                loadData(model);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        // ====================== ISI FORM SAAT KLIK TABEL ======================
        tabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {

                int row = tabel.getSelectedRow();

                cbMember.setSelectedItem(model.getValueAt(row, 1).toString());
                cbKelas.setSelectedItem(model.getValueAt(row, 2).toString());
                txtCatatan.setText(model.getValueAt(row, 4).toString());

                try {
                    Date d = new SimpleDateFormat("yyyy-MM-dd")
                            .parse(model.getValueAt(row, 3).toString());
                    spinnerTanggal.setValue(d);
                } catch (Exception ignored) {}
            }
        });

        // ====================== RESET ======================
        btnReset.addActionListener(e -> {
            cbMember.setSelectedIndex(0);
            cbKelas.setSelectedIndex(0);
            spinnerTanggal.setValue(new Date());
            txtCatatan.setText("");
        });

        frame.setVisible(true);
    }
}
