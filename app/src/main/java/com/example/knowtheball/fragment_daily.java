package com.example.knowtheball;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.util.ArrayList;
import java.util.List;

import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import java.util.Collection;
import java.util.HashSet;

public class fragment_daily extends Fragment {

    private MaterialCalendarView calendarView;
    private MaterialButton btnStartDaily;
    private AppDatabase db;
    private UserDatabase userDb;

    public fragment_daily() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_daily, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        btnStartDaily = view.findViewById(R.id.btnStartDaily);

        // dekorisanje calendara
        if (calendarView != null) {
            calendarView.setDateTextAppearance(R.style.CalDateText);
            calendarView.setWeekDayTextAppearance(R.style.CalWeekText);
        }


        // inicijalizacija baze
        if (getContext() != null) {
            db = AppDatabase.getInstance(getContext());
            userDb = UserDatabase.getInstance(getContext());
        }

        btnStartDaily.setVisibility(View.GONE);
        Drawable checkIcon = ContextCompat.getDrawable(requireContext(), R.drawable.check_selected);

        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            String selectedDate = String.format("%d-%02d-%02d", date.getYear(), date.getMonth(), date.getDay());

            SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            String currentUserId = sp.getString("userId", "guest");

            final String finalUserId = currentUserId;

            new Thread(() -> {
                // provera da li je korsinik vec igrao ovaj kviz
                boolean isDone = userDb.zavrsenDanDao().isDateCompleted(selectedDate,finalUserId);

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (isDone) {
                            btnStartDaily.setVisibility(View.GONE);
                            Toast.makeText(getContext(), "You already played this quiz!", Toast.LENGTH_SHORT).show();
                        } else {
                            btnStartDaily.setVisibility(View.VISIBLE);
                            btnStartDaily.setOnClickListener(v -> {
                                Intent i = new Intent(getActivity(), QuizActivity.class);
                                i.putExtra("CATEGORY", "DAILY");
                                i.putExtra("DATE", selectedDate);
                                startActivity(i);
                            });
                        }
                    });
                }
            }).start();
        });

        // Osvežavanje štiklica na kraju
        osveziCheck(calendarView, checkIcon);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // provera baze i stikliranje gotovih dana
        if (calendarView != null) {
            Drawable checkIcon = ContextCompat.getDrawable(requireContext(), R.drawable.check_selected);
            osveziCheck(calendarView, checkIcon);
        }
    }

    // metoda za stiklice
    private void osveziCheck(MaterialCalendarView calendarView, Drawable icon) {
        if (getActivity() == null) return;
        
        SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String currentUserId = sp.getString("userId", "guest");

        final String finalUserId = currentUserId;

        new Thread(() -> {
            // uzimanje datuma iz baze
            List<String> zavrseniDatumi = userDb.zavrsenDanDao().getAllCompletedDates(finalUserId);
            List<CalendarDay> daysToCheck = new ArrayList<>();

            // rasclanjuje podatke za datum
            for (String dateStr : zavrseniDatumi) {
                String[] parts = dateStr.split("-");
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int day = Integer.parseInt(parts[2]);
                daysToCheck.add(CalendarDay.from(year, month, day));
            }

            // azuriranje izgleda kalendara
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    calendarView.removeDecorators();
                    calendarView.addDecorator(new EventDecorator(icon, daysToCheck));
                });
            }
        }).start();
    }

    // skuplja sve metode za ukrasavanje kalendara
    public class EventDecorator implements DayViewDecorator {
        private final Drawable drawable;
        private final HashSet<CalendarDay> dates;

        public EventDecorator(Drawable drawable, Collection<CalendarDay> dates) {
            this.drawable = drawable;
            this.dates = new HashSet<>(dates);
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            // Ako se datum nalazi u listi završenih kvizova, ukrasi ga
            return dates.contains(day);
        }

        @Override
        public void decorate(DayViewFacade view) {
            view.setBackgroundDrawable(drawable);
            view.addSpan(new RelativeSizeSpan(0f));
            view.addSpan(new ForegroundColorSpan(Color.TRANSPARENT));
        }
    }
}