package com.demo.mockdashboard.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.demo.mockdashboard.R;

public class EnvironmentAdapter extends ArrayAdapter<String> {
    public EnvironmentAdapter(Context context, String[] items) {
        super(context, R.layout.spinner_item, items);
        setDropDownViewResource(R.layout.spinner_dropdown_item);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = super.getView(position, convertView, parent);
        TextView textView = view.findViewById(android.R.id.text1);
        if (textView != null) {
            textView.setTextColor(getContext().getResources().getColor(R.color.text_primary));
        }
        return view;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        View view = super.getDropDownView(position, convertView, parent);
        TextView textView = view.findViewById(android.R.id.text1);
        if (textView != null) {
            textView.setTextColor(getContext().getResources().getColor(R.color.text_primary));
            textView.setBackgroundColor(getContext().getResources().getColor(R.color.surface));
        }
        return view;
    }
}
