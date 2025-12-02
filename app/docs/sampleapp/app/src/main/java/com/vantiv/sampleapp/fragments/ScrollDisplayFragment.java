package com.vantiv.sampleapp.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vantiv.sampleapp.R;
import com.vantiv.sampleapp.ScrollLineItem;
import com.vantiv.sampleapp.adapters.ScrollAdapter;
import com.vantiv.sampleapp.singlebuttoncomponent.SingleButtonFragment;
import com.vantiv.triposmobilesdk.enums.ScrollDisplayMode;
import com.vantiv.triposmobilesdk.exceptions.ArgumentNullException;
import com.vantiv.triposmobilesdk.exceptions.DeviceNotConnectedException;
import com.vantiv.triposmobilesdk.exceptions.DeviceNotInitializedException;


import java.util.ArrayList;
import java.util.List;

public class ScrollDisplayFragment extends SingleButtonFragment
{
    private static final String TAG = "ScrollDisplayFragment";

    private EditText editItemName;
    private EditText editItemTax;
    private EditText editItemSubTotal;
    private EditText editItemTotal;
    private RadioButton radioButtonStart;
    private RadioButton radioButtonAppend;
    private Button submitBtn;
    private RecyclerView scrollRecyclerView;
    private TextView textSubTotal;
    private TextView textTax;
    private TextView textTotal;
    private ScrollAdapter adapter;
    private final List<ScrollLineItem> displayList = new ArrayList<>();
    private String itemName;
    private String subTotal;
    private String tax;
    private String total;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View rootView = super.onCreateView(inflater, container, savedInstanceState);
        actionButton.setVisibility(View.INVISIBLE);
        addWidgets(rootView);

        return rootView;
    }

    private void addWidgets(View rootView)
    {
        LinearLayout addedStuffLinearLayout = rootView.findViewById(R.id.addedStuffLinearLayout);
        LinearLayout.LayoutParams addedStuffLinearLayoutParams = (LinearLayout.LayoutParams) addedStuffLinearLayout.getLayoutParams();
        addedStuffLinearLayoutParams.setMargins(0, 10, 0, 0);
        addedStuffLinearLayout.setOrientation(LinearLayout.HORIZONTAL);
        addedStuffLinearLayout.setLayoutParams(addedStuffLinearLayoutParams);
        View inflatedView = LayoutInflater.from(getContext()).inflate(R.layout.fragment_scroll_display, addedStuffLinearLayout, false);

        editItemName = inflatedView.findViewById(R.id.editItemName);
        editItemSubTotal = inflatedView.findViewById(R.id.editItemSubTotal);
        editItemTax = inflatedView.findViewById(R.id.editItemTax);
        editItemTotal = inflatedView.findViewById(R.id.editItemTotal);
        radioButtonStart = inflatedView.findViewById(R.id.radioButton_Start);
        radioButtonAppend = inflatedView.findViewById(R.id.radioButton_Append);
        submitBtn = inflatedView.findViewById(R.id.btnSubmit);
        textSubTotal = inflatedView.findViewById(R.id.textSubTotal_Value);
        textTax = inflatedView.findViewById(R.id.textTax_Value);
        textTotal = inflatedView.findViewById(R.id.textTotal_Value);
        scrollRecyclerView = inflatedView.findViewById(R.id.scrollDisPlayRecyclerView);
        radioButtonStart.setChecked(true);
        scrollRecyclerView.setNestedScrollingEnabled(true);

        scrollRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ScrollAdapter(displayList);
        scrollRecyclerView.setAdapter(adapter);

        submitBtn.setOnClickListener(this.submitBtnOnClickListener);


        addedStuffLinearLayout.addView(inflatedView);
    }

    private final View.OnClickListener submitBtnOnClickListener = new View.OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            itemName = editItemName.getText().toString().trim();
            subTotal = editItemSubTotal.getText().toString().trim();
            tax = editItemTax.getText().toString().trim();
            total = editItemTotal.getText().toString().trim();
            String displaySubTotal = !subTotal.isEmpty() ? "$" + subTotal : "";
            String displayTax = !tax.isEmpty() ? "$" + tax : "";
            String displayTotal = !total.isEmpty() ? "$" + total : "";

            device = sharedVtp.getDevice();

            if (!sharedVtp.getIsInitialized())
            {
                handleResponse(getResources().getString(R.string.sdk_not_initialized));
                return;
            }

            if (device == null)
            {
                handleResponse(getResources().getString(R.string.device_was_null));
                return;
            }

            if (radioButtonStart.isChecked())
            {
                displayList.clear();
                adapter.notifyDataSetChanged();
                Log.i(TAG, "Clearing the display list for START mode");
                textSubTotal.setText("");
                textTax.setText("");
                textTotal.setText("");
            }
            if (radioButtonAppend.isChecked() && displayList.isEmpty())
            {
                Log.i(TAG, "Nothing to append to. Use start first.");
                return;
            }

            try {
                Log.i(TAG, itemName  + " " + displaySubTotal + " " + displayTax + " " + displayTotal);

                sharedVtp.setDeviceInteractionListener( ScrollDisplayFragment.this);

                String formatedLineItem = itemName + " " + displaySubTotal;

                ScrollDisplayMode mode = radioButtonStart.isChecked() ? ScrollDisplayMode.START : ScrollDisplayMode.APPEND;

                device.requestScrollingDisplay(formatedLineItem, displaySubTotal, displayTax, displayTotal, mode);

                clearTheFields();
            }
            catch (DeviceNotConnectedException | DeviceNotInitializedException | UnsupportedOperationException e)
            {
                Log.d(TAG, e.getMessage());
                handleResponse(e.getMessage());
            }

            catch (ArgumentNullException e)
            {
                throw new RuntimeException(e);
            }
        }
    };

    private void clearTheFields()
    {
        Log.i(TAG, "Clearing the fields");
        editItemName.setText("");
        editItemSubTotal.setText("");
        editItemTax.setText("");
        editItemTotal.setText("");
    }

    /**
     * Callback method for scrolling display requests.
     * It processes the display data and updates the display list accordingly.
     *
     * @param displayLineItem   The line item to be displayed.
     * @param displaySubtotal   The subtotal to be displayed.
     * @param displayTax        The tax to be displayed.
     * @param displayTotal      The total to be displayed.
     * @param scrollDisplayMode The mode of scrolling display (START or APPEND).
     */
    @Override
    public void onScrollingDisplayRequest(String displayLineItem, String displaySubtotal, String displayTax, String displayTotal, ScrollDisplayMode scrollDisplayMode)
    {
        Log.d(TAG, "onScrollingDisplayRequest: " + displayLineItem + ", " + displaySubtotal + ", " + displayTax + ", " + displayTotal);

        if (scrollDisplayMode == ScrollDisplayMode.START)
        {
            displayList.clear();
        }

        int lastSpaceIndex = displayLineItem.lastIndexOf(" ");
        String lineItemName = (lastSpaceIndex != -1) ? displayLineItem.substring(0, lastSpaceIndex) : displayLineItem;
        String lineItemAmount = (lastSpaceIndex != -1) ? displayLineItem.substring(lastSpaceIndex + 1) : "";
        displayList.add(new ScrollLineItem(lineItemName, lineItemAmount));
        adapter.notifyDataSetChanged();

        // Update the subtotal, tax, and total text views
        textSubTotal.setText(displaySubtotal);
        textTax.setText(displayTax);
        textTotal.setText(displayTotal);
    }
}