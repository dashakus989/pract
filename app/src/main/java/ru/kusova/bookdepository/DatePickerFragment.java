package ru.kusova.bookdepository;

import androidx.fragment.app.DialogFragment;
import android.app.Dialog;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import java.util.Date;
import android.widget.DatePicker;
import java.util.Calendar;
import android.content.Intent;
import android.content.DialogInterface; // ДОБАВЛЕНО: импорт для DialogInterface
import android.app.Activity; // ДОБАВЛЕНО: импорт для Activity.RESULT_OK
import java.util.GregorianCalendar; // ДОБАВЛЕНО: импорт для GregorianCalendar

public class DatePickerFragment extends DialogFragment {

    private static final String ARG_DATE = "date";
    public static final String EXTRA_DATE = "ru.kusova.bookdepository.date";
    private DatePicker mDatePicker;

    public static DatePickerFragment newInstance(Date date) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_DATE, date);
        DatePickerFragment fragment = new DatePickerFragment();
        fragment.setArguments(args);
        return fragment;
    }

    private void sendResult(int resultCode, Date date) {
        if (getTargetFragment() == null) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(EXTRA_DATE, date);
        getTargetFragment().onActivityResult(
                getTargetRequestCode(), resultCode, intent);
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Date date = (Date) getArguments().getSerializable(ARG_DATE);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        View v = LayoutInflater.from(requireActivity())
                .inflate(R.layout.dialog_date, null);

        mDatePicker = v.findViewById(R.id.dialog_date_picker);
        mDatePicker.init(year, month, day, null);


        return new AlertDialog.Builder(requireActivity())
                .setView(v)
                .setTitle(R.string.date_picker_title)
                .setPositiveButton(android.R.string.ok,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                int selectedYear = mDatePicker.getYear();
                                int selectedMonth = mDatePicker.getMonth();
                                int selectedDay = mDatePicker.getDayOfMonth();

                                Date selectedDate = new GregorianCalendar(selectedYear, selectedMonth, selectedDay)
                                        .getTime();

                                sendResult(Activity.RESULT_OK, selectedDate);
                            }
                        })
                .create();
    }
}