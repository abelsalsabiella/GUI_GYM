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
import java.util.Calendar;
import java.util.Date;
import javax.swing.SpinnerDateModel;

/**
 * Time Picker seperti contoh StackOverflow:
 * https://stackoverflow.com/questions/7579577/swing-time-picker
 */
public class TimePicker extends JSpinner {

    public TimePicker() {
        super(new SpinnerDateModel());

        JSpinner.DateEditor editor = new JSpinner.DateEditor(this, "HH:mm");
        this.setEditor(editor);

        // Hanya jam & menit
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        this.setValue(cal.getTime());
    }

    public String getTime() {
        Date date = (Date) this.getValue();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm");
        return sdf.format(date);
    }

    public void setTime(String hm) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm");
            this.setValue(sdf.parse(hm));
        } catch (Exception e) {
            // fallback default
            this.setValue(new Date());
        }
    }
}

