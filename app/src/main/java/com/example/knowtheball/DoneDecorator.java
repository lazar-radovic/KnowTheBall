package com.example.knowtheball;

import android.graphics.drawable.Drawable;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;

// klasa za dekorisnaje zavrsenog datuma
public class DoneDecorator implements DayViewDecorator {
    private final CalendarDay day;
    private final Drawable drawable;


    public DoneDecorator(CalendarDay day, Drawable drawable) {
        this.day = day;
        this.drawable = drawable;
    }

    // proverava da li da checkira odredjen dan
    @Override
    public boolean shouldDecorate(CalendarDay day) {
        return day.equals(this.day);
    }

    // stavlja check
    @Override
    public void decorate(DayViewFacade view) {
        view.setBackgroundDrawable(drawable);
    }
}