package com.vantiv.sampleapp.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Switch;

import com.vantiv.sampleapp.R;
import com.vantiv.sampleapp.singlebuttoncomponent.SingleButtonFragment;
import com.vantiv.triposmobilesdk.BarcodeInputDevice;
import com.vantiv.triposmobilesdk.BarcodeInputListener;
import com.vantiv.triposmobilesdk.enums.BarcodeImageMode;
import com.vantiv.triposmobilesdk.enums.BarcodeLightingMode;
import com.vantiv.triposmobilesdk.enums.BarcodeType;
import com.vantiv.triposmobilesdk.exceptions.BarcodeInputDisableUsingTriggerException;
import com.vantiv.triposmobilesdk.exceptions.BarcodeInputEnableUsingTriggerException;
import com.vantiv.triposmobilesdk.exceptions.BarcodeInputPowerOffException;
import com.vantiv.triposmobilesdk.exceptions.BarcodeInputPowerOnException;
import com.vantiv.triposmobilesdk.exceptions.BarcodeInputStartScanException;
import com.vantiv.triposmobilesdk.exceptions.BarcodeInputStopScanException;
import com.vantiv.triposmobilesdk.exceptions.DeviceNotConnectedException;
import com.vantiv.triposmobilesdk.exceptions.DeviceNotInitializedException;

import java.util.ArrayList;

public class BarcodeInputFragment extends SingleButtonFragment implements BarcodeInputListener, AdapterView.OnItemSelectedListener, CompoundButton.OnCheckedChangeListener, View.OnTouchListener
{
    private final static String AimerLightsSwitchTag = "AimerLights";

    AlertDialog alertDialog;

    private boolean enableAimerLights = true;

    private final static String ScanLightsSwitchTag = "ScanLights";

    private boolean enableScanLights = true;

    private final static String PowerSwitchTag = "Power";

    private boolean powerEnabled = false;

    private final static String TriggerSwitchTag = "Trigger";

    private boolean triggerEnabled = false;

    private Switch triggerEnableSwitch;

    private Switch aimerSwitch;

    private Switch scanLightSwitch;

    private final static String ImageModeSpinnerTag = "ImageMode";

    private BarcodeImageMode imageMode = BarcodeImageMode.Mode2D;

    private final static String LightingModeSpinnerTag = "LightingMode";

    private BarcodeLightingMode lightingMode = BarcodeLightingMode.ShorterExposure;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View rootView = super.onCreateView(inflater, container, savedInstanceState);

        this.actionButton.setText("SCAN BARCODE");

        this.actionButton.setOnTouchListener(this);

        this.actionButton.setEnabled(false);

        this.addBarcodeControls(rootView);
        this.addScanQRButton(rootView);

        return rootView;
    }
    private void addScanQRButton(View view) {
        LinearLayout addedStuffLinearLayout = (LinearLayout) view.findViewById(R.id.addedStuffLinearLayout);

        Button scanQRButton = new Button(this.getActivity());
        scanQRButton.setText("SCAN QR CODE");
        scanQRButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        addedStuffLinearLayout.addView(scanQRButton);
        scanQRButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                device = sharedVtp.getDevice();
                try
                {
                    AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(BarcodeInputFragment.this.getContext());
                    View dialogLayout = getLayoutInflater().inflate(R.layout.dialog_barcode_scanner, null);
                    ViewGroup barcodeScannerContainer = dialogLayout.findViewById(R.id.barcode_scanner);
                    Button cancelButton = dialogLayout.findViewById(R.id.cancel_button);
                    cancelButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            alertDialog.dismiss();
                            handleResponse(String.format("Scanner Closed"));
                            // Dismiss the dialog
                        }
                    });
                    dialogBuilder.setView(dialogLayout);
                    alertDialog = dialogBuilder.create();
                    alertDialog.show();
                    device.readBarcodeOrQRCodeData(barcodeScannerContainer, BarcodeInputFragment.this);
                }
                catch (DeviceNotConnectedException | DeviceNotInitializedException e)
                {
                    handleResponse(e.getMessage());
                }
            }
        });
    }
    private void addBarcodeControls(View view)
    {
        LinearLayout addedStuffLinearLayout = (LinearLayout)view.findViewById(R.id.addedStuffLinearLayout);

        LinearLayout.LayoutParams addedStuffLinearLayoutParams = (LinearLayout.LayoutParams)addedStuffLinearLayout.getLayoutParams();

        addedStuffLinearLayoutParams.setMargins(0, 20, 0, 0);

        addedStuffLinearLayout.setLayoutParams(addedStuffLinearLayoutParams);

        this.setupImageModeSpinner(addedStuffLinearLayout);

        this.setupLightingModeSpinner(addedStuffLinearLayout);

        this.setupAimerLightsSwitch(addedStuffLinearLayout);

        this.setupScanLightsSwitch(addedStuffLinearLayout);

        this.setupPowerSwitch(addedStuffLinearLayout);

        this.setupTriggerSwitch(addedStuffLinearLayout);
    }

    private Spinner makeEnumSpinner(Class enumClass, Object enumValue, ViewGroup viewGroup)
    {
        ArrayList<String> spinnerArray = new ArrayList<String>();

        int index = 0;

        int selectedIndex = 0;

        for (Object value : enumClass.getEnumConstants())
        {
            if (value == enumValue)
            {
                selectedIndex = index;
            }

            spinnerArray.add(value.toString());

            index++;
        }

        Spinner spinner = new Spinner(this.getActivity());

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this.getActivity(), android.R.layout.simple_spinner_dropdown_item, spinnerArray);

        spinner.setAdapter(spinnerArrayAdapter);

        spinner.setSelection(selectedIndex);

        spinner.setOnItemSelectedListener(this);

        viewGroup.addView(spinner);

        return spinner;
    }

    private void setupImageModeSpinner(ViewGroup viewGroup)
    {
        Spinner spinner = this.makeEnumSpinner(BarcodeImageMode.class, this.imageMode, viewGroup);

        spinner.setTag(ImageModeSpinnerTag);
    }

    private void setupLightingModeSpinner(ViewGroup viewGroup)
    {
        Spinner spinner = this.makeEnumSpinner(BarcodeLightingMode.class, this.lightingMode, viewGroup);

        spinner.setTag(LightingModeSpinnerTag);
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
    {
        String tag =  (String)parent.getTag();

        if (tag == ImageModeSpinnerTag)
        {
            this.imageMode = BarcodeImageMode.class.getEnumConstants()[position];

            return;
        }

        if (tag == LightingModeSpinnerTag)
        {
            this.lightingMode = BarcodeLightingMode.class.getEnumConstants()[position];

            return;
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent)
    {

    }

    private RelativeLayout makeSwitchLayout(ViewGroup viewGroup)
    {
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        layoutParams.setMargins(20, 20, 20, 0);

        RelativeLayout relativeLayout = new RelativeLayout(this.getActivity());

        relativeLayout.setLayoutParams(layoutParams);

        viewGroup.addView(relativeLayout);

        return relativeLayout;
    }

    private Switch makeSwitch(ViewGroup viewGroup)
    {
        Switch theSwitch = new Switch(this.getActivity());

        RelativeLayout.LayoutParams switchLayoutParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        switchLayoutParams.setMargins(20, 20, 20, 0);

        theSwitch.setLayoutParams(switchLayoutParams);

        theSwitch.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f);

        theSwitch.setOnCheckedChangeListener(this);

        viewGroup.addView(theSwitch);

        return theSwitch;
    }

    private void setupAimerLightsSwitch(ViewGroup viewGroup)
    {
        RelativeLayout relativeLayout = this.makeSwitchLayout(viewGroup);

        aimerSwitch = this.makeSwitch(relativeLayout);

        aimerSwitch.setText("Aimer Lights");

        aimerSwitch.setChecked(this.enableAimerLights);

        aimerSwitch.setTag(AimerLightsSwitchTag);
    }

    private void setupScanLightsSwitch(ViewGroup viewGroup)
    {
        RelativeLayout relativeLayout = this.makeSwitchLayout(viewGroup);

        scanLightSwitch = this.makeSwitch(relativeLayout);

        scanLightSwitch.setText("Scan Lights");

        scanLightSwitch.setChecked(this.enableScanLights);

        scanLightSwitch.setTag(ScanLightsSwitchTag);
    }

    private void setupPowerSwitch(ViewGroup viewGroup)
    {
        RelativeLayout relativeLayout = this.makeSwitchLayout(viewGroup);

        Switch theSwitch = this.makeSwitch(relativeLayout);

        theSwitch.setText("Power");

        theSwitch.setChecked(this.powerEnabled);

        theSwitch.setTag(PowerSwitchTag);
    }

    private void setupTriggerSwitch(ViewGroup viewGroup)
    {
        RelativeLayout relativeLayout = this.makeSwitchLayout(viewGroup);

        this.triggerEnableSwitch = this.makeSwitch(relativeLayout);

        this.triggerEnableSwitch.setText("Trigger");

        this.triggerEnableSwitch.setChecked(this.triggerEnabled);

        this.triggerEnableSwitch.setTag(TriggerSwitchTag);

        this.triggerEnableSwitch.setEnabled(false);
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
    {
        String tag = (String)buttonView.getTag();

        if (tag == AimerLightsSwitchTag)
        {
            this.enableAimerLights = isChecked;

            return;
        }

        if (tag == ScanLightsSwitchTag)
        {
            this.enableScanLights = isChecked;
        }

        if (tag == PowerSwitchTag)
        {
            this.powerOnBarcodeReader(isChecked);
        }

        if (tag == TriggerSwitchTag)
        {
            this.enableBarcodeReaderTrigger(isChecked);
        }
    }

    private void powerOnBarcodeReader(boolean isChecked)
    {
        if (!sharedVtp.getIsInitialized())
        {
            handleResponse(getResources().getString(R.string.sdk_not_initialized));

            return;
        }

        device = sharedVtp.getDevice();

        if (device == null)
        {
            handleResponse(getResources().getString(R.string.device_was_null));

            return;
        }

        if (!(device instanceof BarcodeInputDevice))
        {
            handleResponse("Device is not barcode input device");

            return;
        }

        if (isChecked)
        {
            if (!this.powerEnabled)
            {
                try
                {
                    ((BarcodeInputDevice) device).powerOnBarcodeReader(this.enableAimerLights, this.enableScanLights, this.imageMode, this.lightingMode, this);

                    this.powerEnabled = true;

                    this.triggerEnableSwitch.setEnabled(true);

                    this.aimerSwitch.setEnabled(false);

                    this.scanLightSwitch.setEnabled(false);

                    this.actionButton.setEnabled(true);
                }
                catch (DeviceNotConnectedException | DeviceNotInitializedException | BarcodeInputPowerOnException | UnsupportedOperationException ex)
                {
                    handleResponse(ex.getMessage());

                    this.triggerEnableSwitch.setChecked(false);
                }
            }

            return;
        }

        if (this.powerEnabled)
        {
            try
            {
                ((BarcodeInputDevice) device).powerOffBarcodeReader();

                this.powerEnabled = false;

                this.triggerEnableSwitch.setChecked(false);

                this.triggerEnableSwitch.setEnabled(false);

                this.aimerSwitch.setEnabled(true);

                this.scanLightSwitch.setEnabled(true);

                this.actionButton.setEnabled(false);
            }
            catch (DeviceNotConnectedException | DeviceNotInitializedException | BarcodeInputPowerOffException | UnsupportedOperationException ex)
            {
                handleResponse(ex.getMessage());

                this.triggerEnableSwitch.setChecked(true);
            }
        }
    }

    private void enableBarcodeReaderTrigger(boolean isChecked)
    {
        if (isChecked)
        {
            if (!this.triggerEnabled)
            {
                try
                {
                    ((BarcodeInputDevice) device).enableBarcodeInputUsingTrigger();

                    this.triggerEnabled = true;
                }
                catch (DeviceNotConnectedException | DeviceNotInitializedException | BarcodeInputEnableUsingTriggerException | UnsupportedOperationException ex)
                {
                    handleResponse(ex.getMessage());

                    this.triggerEnableSwitch.setChecked(false);
                }
            }

            return;
        }

        if (this.triggerEnabled)
        {
            try
            {
                ((BarcodeInputDevice) device).disableBarcodeInputUsingTrigger();

                this.triggerEnabled = false;
            }
            catch (DeviceNotConnectedException | DeviceNotInitializedException | BarcodeInputDisableUsingTriggerException | UnsupportedOperationException ex)
            {
                handleResponse(ex.getMessage());

                this.triggerEnableSwitch.setChecked(true);
            }
        }
    }

    @Override
    public boolean onTouch(View v, MotionEvent event)
    {
        switch (event.getAction())
        {
            case MotionEvent.ACTION_DOWN:
                try
                {
                    ((BarcodeInputDevice) device).startBarcodeScan();
                }
                catch (DeviceNotConnectedException | DeviceNotInitializedException | BarcodeInputStartScanException| UnsupportedOperationException ex)
                {
                    handleResponse(ex.getMessage());
                }
                break;

            case MotionEvent.ACTION_UP:
                try
                {
                    ((BarcodeInputDevice) device).stopBarcodeScan();
                }
                catch (DeviceNotConnectedException | DeviceNotInitializedException | BarcodeInputStopScanException | UnsupportedOperationException ex)
                {
                    handleResponse(ex.getMessage());
                }
                break;
        }

        return true;
    }

    @Override
    public void onBarcodeInputCompleted(String barcodeData, BarcodeType barcodeDataType)
    {
        handleResponse(String.format("Barcode data is %s\nBarcode data type is %s", barcodeData, barcodeDataType));
        if(getActivity() != null){
            getActivity().runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    if (alertDialog != null) {
                        alertDialog.dismiss();
                    }
                }
            });
        }
    }

    @Override
    public void onBarcodeInputError(Exception exception)
    {
        handleResponse(exception.getMessage());
        if(getActivity() != null){
            getActivity().runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    if (alertDialog != null) {
                        alertDialog.dismiss();
                    }
                }
            });
        }
    }
}
