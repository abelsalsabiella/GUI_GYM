/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gym;

/**
 *
 * @author User
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 *
 * @author User
 */
public class MainMenuGym {

    public static void main(String[] args) {
        
        JFrame frame = new JFrame("Sistem Manajemen Gym");
        frame.setSize(600, 500);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(240, 240, 245));

        // ====================== TITLE ======================
        JLabel lblTitle = new JLabel("SISTEM MANAJEMEN GYM", SwingConstants.CENTER);
        lblTitle.setBounds(0, 30, 600, 40);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(new Color(50, 50, 50));
        frame.add(lblTitle);

        JLabel lblSubtitle = new JLabel("Pilih Menu yang Ingin Diakses", SwingConstants.CENTER);
        lblSubtitle.setBounds(0, 75, 600, 25);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(100, 100, 100));
        frame.add(lblSubtitle);

        // ====================== MENU BUTTONS ======================
        int btnWidth = 400;
        int btnHeight = 45;
        int startX = (600 - btnWidth) / 2;
        int startY = 130;
        int spacing = 60;

        JButton btnRegistrasi = new JButton("Registrasi Member Gym");
        btnRegistrasi.setBounds(startX, startY, btnWidth, btnHeight);
        styleButton(btnRegistrasi, new Color(52, 152, 219));
        frame.add(btnRegistrasi);

        JButton btnInstruktur = new JButton("Kelola Data Instruktur");
        btnInstruktur.setBounds(startX, startY + spacing, btnWidth, btnHeight);
        styleButton(btnInstruktur, new Color(46, 204, 113));
        frame.add(btnInstruktur);

        JButton btnJadwal = new JButton("Kelola Jadwal Kelas");
        btnJadwal.setBounds(startX, startY + (spacing * 2), btnWidth, btnHeight);
        styleButton(btnJadwal, new Color(155, 89, 182));
        frame.add(btnJadwal);

        JButton btnPendaftaran = new JButton("Pendaftaran Kelas Member");
        btnPendaftaran.setBounds(startX, startY + (spacing * 3), btnWidth, btnHeight);
        styleButton(btnPendaftaran, new Color(230, 126, 34));
        frame.add(btnPendaftaran);

        JButton btnKeluar = new JButton("Keluar");
        btnKeluar.setBounds(startX, startY + (spacing * 4), btnWidth, btnHeight);
        styleButton(btnKeluar, new Color(231, 76, 60));
        frame.add(btnKeluar);

        // ====================== EVENT HANDLERS ======================
        
        btnRegistrasi.addActionListener(e -> {
            FormRegistrasiGym.main(new String[]{});
        });

        btnInstruktur.addActionListener(e -> {
            FormInstrukturGym.main(new String[]{});
        });

        btnJadwal.addActionListener(e -> {
            FormJadwalKelasGym.main(new String[]{});
        });

        btnPendaftaran.addActionListener(e -> {
            FormPendaftaranKelasGym.main(new String[]{});
        });

        btnKeluar.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Apakah Anda yakin ingin keluar?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        // ====================== FOOTER ======================
        JLabel lblFooter = new JLabel("© 2024 Gym Management System", SwingConstants.CENTER);
        lblFooter.setBounds(0, 380, 600, 20);
        lblFooter.setFont(new Font("Arial", Font.ITALIC, 11));
        lblFooter.setForeground(new Color(150, 150, 150));
        frame.add(lblFooter);

        frame.setLocationRelativeTo(null); // Center di layar
        frame.setVisible(true);
    }

    // ====================== STYLE BUTTON METHOD ======================
    private static void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
    }
}
