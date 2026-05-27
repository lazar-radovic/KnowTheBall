package com.example.knowtheball;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class LanguageAdapter extends ArrayAdapter<String> {
    private final int[] images;
    private final String[] texts;
    private final Context context;

    // konstruktor koji se poziva za adapter
    public LanguageAdapter(Context context, String[] texts, int[] images) {
        // slanje podataka klasi array adapter
        super(context, R.layout.spinner_item, texts);
        this.context = context;
        this.texts = texts;
        this.images = images;
    }

    // metoda za izgled otvorenog padajuceg menija
    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createCustomView(position, convertView, parent);
    }

    // metoda za izgled zatvorenog padajuceg menija
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createCustomView(position, convertView, parent);
    }

    // metoda koja pravi redove
    private View createCustomView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View row = inflater.inflate(R.layout.spinner_item, parent, false);

        // povezivanje slike i texta iz spinnera
        TextView name = row.findViewById(R.id.tvLangName);
        ImageView flag = row.findViewById(R.id.ivFlag);

        name.setText(texts[position]);
        flag.setImageResource(images[position]);

        return row;
    }
}