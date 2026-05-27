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
import java.util.List;

public class ClubAdapter extends ArrayAdapter<ClubItem> {

    // izvlacenje podataka iz list_logo i clubListe
    public ClubAdapter(Context context, List<ClubItem> clubList) {
        super(context, 0, clubList);
    }

    // kontrolisanje izgleda kada se odabere klub
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return initView(position, convertView, parent);
    }

    // kontrolisanje stavki u listi
    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return initView(position, convertView, parent);
    }

    private View initView(int position, View convertView, ViewGroup parent) {
        // pretvaranje list_logo.xml u elemente
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(
                    R.layout.list_logo, parent, false
            );
        }

        ImageView imageView = convertView.findViewById(R.id.ivClubLogo);
        TextView textView = convertView.findViewById(R.id.tvClubName);

        ClubItem currentItem = getItem(position);

        if (currentItem != null) {
            imageView.setImageResource(currentItem.getClubLogo());
            textView.setText(currentItem.getClubName());
        }

        return convertView;
    }
}