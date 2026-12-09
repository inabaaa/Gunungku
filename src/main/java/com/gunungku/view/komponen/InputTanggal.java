package com.gunungku.view.komponen;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/** Spinner tanggal yang langsung bekerja dengan LocalDate. */
public class InputTanggal extends JSpinner {

    public InputTanggal(LocalDate awal) {
        super(new SpinnerDateModel(keDate(awal), null, null, Calendar.DAY_OF_MONTH));
        setEditor(new JSpinner.DateEditor(this, "dd MMM yyyy"));
    }

    public LocalDate getTanggal() {
        Date d = (Date) getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void setTanggal(LocalDate tgl) {
        setValue(keDate(tgl));
    }

    private static Date keDate(LocalDate tgl) {
        return Date.from(tgl.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
