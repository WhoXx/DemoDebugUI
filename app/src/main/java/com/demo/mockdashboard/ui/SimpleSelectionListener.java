package com.demo.mockdashboard.ui;

import android.view.View;
import android.widget.AdapterView;

public class SimpleSelectionListener implements AdapterView.OnItemSelectedListener {
    private final Runnable onSelected;

    public SimpleSelectionListener(Runnable onSelected) {
        this.onSelected = onSelected;
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        if (onSelected != null) {
            onSelected.run();
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }
}
