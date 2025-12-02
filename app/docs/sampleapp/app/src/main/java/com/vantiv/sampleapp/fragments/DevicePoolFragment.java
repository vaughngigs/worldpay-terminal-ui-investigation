package com.vantiv.sampleapp.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.vantiv.sampleapp.R;
import com.vantiv.sampleapp.singlebuttoncomponent.SingleButtonFragment;
import com.vantiv.sampleapp.triPOSConfig;
import com.vantiv.triposmobilesdk.CloseSessionListener;
import com.vantiv.triposmobilesdk.DeviceConnectionInfo;
import com.vantiv.triposmobilesdk.DevicePoolSetupListener;
import com.vantiv.triposmobilesdk.DeviceSetupResult;
import com.vantiv.triposmobilesdk.OTAUpdateListener;
import com.vantiv.triposmobilesdk.OTAUpdateType;
import com.vantiv.triposmobilesdk.StartSessionConfirmationListener;
import com.vantiv.triposmobilesdk.StartSessionListener;
import com.vantiv.triposmobilesdk.UsbConfiguration;
import com.vantiv.triposmobilesdk.VTP;
import com.vantiv.triposmobilesdk.enums.DeviceType;
import com.vantiv.triposmobilesdk.enums.DisplayTextIdentifiers;
import com.vantiv.triposmobilesdk.exceptions.DeviceDisconnectionException;
import com.vantiv.triposmobilesdk.triPOSMobileSDK;
import com.vantiv.triposmobilesdk.utilities.DateTimeUtility;

import java.util.ArrayList;
import java.util.Hashtable;

public class DevicePoolFragment extends SingleButtonFragment implements  DevicePoolSetupListener, StartSessionListener, CloseSessionListener, OTAUpdateListener
{
    private static final String TAG = "DevicePoolFragment";

    private Button initPoolBtn;

    private Button btnStartSessionBtn;

    private Button deInit;

    private  Button closeSessionInfo;

    private VTP sharedVtp;

    private ArrayList<DeviceSetupResult> deviceSetupResultArrayList = new ArrayList<>();

    private AlertDialog alertDialog;

    private TextView activityLogText;

    private StringBuilder stringBuilder;

    ArrayList<DeviceConnectionInfo> deviceConnectionInfos = null;

    DeviceConnectionInfo deviceConnectionInfo;

    private final String DEFAULT_SERIAL_NUMBER = "MOB55-K0186612";

    private AlertDialog.Builder dialogBuilder = null;

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        sharedVtp = triPOSMobileSDK.getSharedVtp();

        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View rootView = inflater.inflate(R.layout.action_device_pool_detail, container, false);

        initPoolBtn = rootView.findViewById(R.id.initPoolBtn);
        deInit = rootView.findViewById(R.id.deInitializedBtn);
        btnStartSessionBtn = rootView.findViewById(R.id.startSessionBtn);
        closeSessionInfo = rootView.findViewById(R.id.closeBtn);

        activityLogText = rootView.findViewById(R.id.activityLogsValueText);

        // for Activity log
        stringBuilder = new StringBuilder();

        // Creating Device pool
        if(deviceConnectionInfos == null)
        {
            deviceConnectionInfos = new ArrayList<>();
        }

        // Add devices with different serialNumber and types
        addDevices();

        // Step 2 - Init device pool
        initPoolBtn.setOnClickListener(initPoolOnClickListener);

        // Step 3 - Start session with the serial number that is added as part of Initialize Device pool
        btnStartSessionBtn.setOnClickListener(startSessionButtonOnClickListener);

        // Step 4 - Perform Sale so go out of this screen and navigate Sale screen

        // Step 5 - Close session
        closeSessionInfo.setOnClickListener(closeSessionButtonOnClickListener);

        // Step 6 - Deinitialize SDK
        deInit.setOnClickListener(deInitOnClickListener);

        return rootView;
    }

    private void addDevices() {
        UsbConfiguration usbConfiguration = new UsbConfiguration(DEFAULT_SERIAL_NUMBER);
        deviceConnectionInfo = new DeviceConnectionInfo(DeviceType.IngenicoRuaUsb, usbConfiguration, "Lane 1", 0);
        deviceConnectionInfos.add(deviceConnectionInfo);
    }

    private View.OnClickListener deInitOnClickListener = new View.OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            if (sharedVtp != null && sharedVtp.getIsInitialized())
            {
                try
                {
                    sharedVtp.deinitialize();
                    deviceSetupResultArrayList.clear();
                    addDevices();
                    createDevicePoolMessage("triPOS Mobile deInitialized");
                }
                catch (Exception e)
                {
                    createDevicePoolMessage(e.getMessage());
                }
            }
            else
            {
                createDevicePoolMessage("triPOS Mobile is not initialized");
            }
        }
    };

    private View.OnClickListener initPoolOnClickListener = new View.OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            if (sharedVtp != null)
            {
                try
                {
                    Log.d("Init Pool", "Initialization");
                    deviceSetupResultArrayList.clear();
                    triPOSConfig.getSharedConfig().getDeviceConfiguration().setDevicePool(deviceConnectionInfos);

                    // without OTA update listener
                    sharedVtp.initializeDevicePool(getActivity().getApplicationContext(), triPOSConfig.getSharedConfig(),DevicePoolFragment.this);

                    // with OTA update listener
//                    sharedVtp.initializeDevicePool(getActivity().getApplicationContext(), triPOSConfig.getSharedConfig(),DevicePoolFragment.this, DevicePoolFragment.this);

                    Log.d("Init Pool", "Initialization");
                }
                catch (Exception e)
                {
                    createDevicePoolMessage(e.getMessage());
                }
            }
        }
    };

    private final View.OnClickListener startSessionButtonOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v)
        {
            try
            {
                if (!triPOSConfig.getSharedConfig().getDeviceConfiguration().getDevicePool().isEmpty())
                {
                    sharedVtp.startSession(getActivity().getApplicationContext(), triPOSConfig.getSharedConfig().getDeviceConfiguration().getDevicePool().get(0), DevicePoolFragment.this);
                }
                else
                {
                    createDevicePoolMessage("Device pool is empty");
                }
            }
            catch (Exception e)
            {
                createDevicePoolMessage(e.getMessage());
            }
        }
    };

    private final View.OnClickListener closeSessionButtonOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            try
            {
                sharedVtp.closeSession(DevicePoolFragment.this);
            }
            catch (Exception e)
            {
                createDevicePoolMessage(e.getMessage());
            }
        }
    };

    @Override
    public void onDeviceSetupCompleted(@NonNull String description, @NonNull String model, @NonNull String serialNumber, @NonNull String firmwareVersion, @NonNull String batteryLevel, @NonNull String deviceDescription, @NonNull String address)
    {
        createDevicePoolMessage("onDeviceSetupCompleted--->"+description +"--->"+deviceDescription);
    }

    @Override
    public void onDeviceSetupError(@NonNull Exception exception, @NonNull String description, @NonNull String address)
    {
        createDevicePoolMessage(description +"\n"+exception.getMessage());
    }

    @Override
    public void onDevicePoolSetupCompleted(@NonNull ArrayList<DeviceSetupResult> deviceSetupResult)
    {
        this.deviceSetupResultArrayList.clear();
        this.deviceSetupResultArrayList.addAll(deviceSetupResult);
        Log.d(TAG, "deviceSetupResult :: "+deviceSetupResultArrayList.toString());
        createDevicePoolMessage("onDevicePoolSetupCompleted: "+deviceSetupResultArrayList.toString());
        dismissAlertDialog();
    }

    private void createDevicePoolMessage(final String message)
    {
        stringBuilder.append(DateTimeUtility.INSTANCE.dateTimeForLogging().concat(" ").concat(message)).append("\n\n");
        if(getActivity() != null)
        {
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    activityLogText.setText(stringBuilder.toString());
                }
            });
        }
    }

    @Override
    public void onConnected(@NonNull String description, @NonNull String model, @NonNull String serialNumber, @NonNull String firmwareVersion, @NonNull String batteryLevel, @NonNull String deviceDescription, @NonNull String address)
    {
        createDevicePoolMessage("Device Session started");
    }

    @Override
    public void onError(@NonNull Exception exception, @NonNull String description, @NonNull String address)
    {
        dismissAlertDialog();
        createDevicePoolMessage(exception.getMessage());
    }

    @Override
    public void onRequestConfigureDeviceOnStartSession (@NonNull DisplayTextIdentifiers displayTextIdentifier, String confirmationMessage, @NonNull StartSessionConfirmationListener startSessionConfirmationListener)
    {
        getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(getActivity());
                String dialogTitle = "Configuration";
                dialogBuilder.setTitle(dialogTitle);
                dialogBuilder.setMessage(confirmationMessage);
                dialogBuilder.setCancelable(true);
                dialogBuilder.setNegativeButton("Cancel", (dialog, which) -> startSessionConfirmationListener.setDeviceConfigurationConfirmation(false));

                dialogBuilder.setPositiveButton("Confirm", (dialog, which) -> startSessionConfirmationListener.setDeviceConfigurationConfirmation(true));

                alertDialog = dialogBuilder.create();
                alertDialog.setCancelable(true);
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.show();
            }
        });
    }

    @Override
    public void onSessionClosed()
    {
        createDevicePoolMessage("Session closed successfully");
    }

    @Override
    public void onError(@NonNull DeviceDisconnectionException exception)
    {
        createDevicePoolMessage(exception.getMessage());
    }

    @Override
    public void onOverTheAirUpdateStarted(OTAUpdateType otaUpdateType, Hashtable hashtable)
    {
        Log.d(TAG, "onOverTheAirUpdateStarted");
        createDevicePoolMessage("Starting OTA update: "+otaUpdateType.toString());
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(dialogBuilder == null)
                {
                    dialogBuilder = new AlertDialog.Builder(getActivity());
                    dialogBuilder.setCancelable(true);
                }
                if(alertDialog == null)
                {
                    alertDialog = dialogBuilder.create();
                    alertDialog.setCancelable(true);
                    alertDialog.setCanceledOnTouchOutside(true);
                }

                alertDialog.setMessage("Starting OTA update: "+ otaUpdateType);
                if (!alertDialog.isShowing())
                {
                    alertDialog.show();
                }
            }
        });
    }

    @Override
    public void onOverTheAirUpdateFinished(OTAUpdateType otaUpdateType, Hashtable hashtable)
    {
        Log.d(TAG, "onOverTheAirUpdateFinished");
        dismissAlertDialog();
        createDevicePoolMessage("Completed OTA update: "+otaUpdateType.toString());
    }

    @Override
    public void onOverTheAirUpdateProgress(OTAUpdateType otaUpdateType, double currentProgress, Hashtable hashtable)
    {
        Log.d(TAG, "onOverTheAirUpdateProgress");
        getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                alertDialog.setMessage("OTA update in progress: "+otaUpdateType.toString()+".  Progress:" + currentProgress);
            }
        });
    }

    private void dismissAlertDialog()
    {
        getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run() {
                if (alertDialog != null && alertDialog.isShowing()) {
                    alertDialog.dismiss();
                    alertDialog = null;
                }
            }
        });
    }
}