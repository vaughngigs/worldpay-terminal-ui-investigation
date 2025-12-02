package com.vantiv.sampleapp.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.vantiv.sampleapp.R;
import com.vantiv.sampleapp.singlebuttoncomponent.SingleButtonFragment;
import com.vantiv.triposmobilesdk.signature.SignatureFormat;
import com.vantiv.triposmobilesdk.signature.SignatureInputDevice;
import com.vantiv.triposmobilesdk.signature.SignatureResponseListener;

public class SignatureInput extends SingleButtonFragment {
    private LinearLayout addedStuffLinearLayout;
    private TextView headingTv;
    private TextView subHeadingTv;
    private TextView termsAndConditions;
    private Button clearButton;
    private Button doneButton;
    private Button cancelButton;
    private SignatureCaptureListener signatureCaptureListener;
    private ViewGroup signatureContainer;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View originalRootView = super.onCreateView(inflater, container, savedInstanceState);
        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.addView(originalRootView);

        actionButton.setOnClickListener(actionButtonOnClickListener);
        addedStuffLinearLayout = scrollView.findViewById(R.id.addedStuffLinearLayout);

        addInputOptions();

        // Show simple form for signature
       // showSimpleForm();

        // Show contact form for signature
        showContractForm();

        return scrollView;
    }

    private final View.OnClickListener actionButtonOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            hideOutputTextView();
            showProgressBarSpinner();
            sendAction();
        }
    };

    @SuppressLint("ClickableViewAccessibility")
    private void addInputOptions() {
        LinearLayout.LayoutParams addedStuffLinearLayoutParams = (LinearLayout.LayoutParams) addedStuffLinearLayout.getLayoutParams();
        addedStuffLinearLayoutParams.setMargins(0, 20, 0, 0);
        addedStuffLinearLayout.setLayoutParams(addedStuffLinearLayoutParams);

        View signatureView = LayoutInflater.from(getContext()).inflate(R.layout.signature_input_layout, null, false);

        headingTv = signatureView.findViewById(R.id.heading_tv);
        subHeadingTv = signatureView.findViewById(R.id.subheading_tv);
        termsAndConditions = signatureView.findViewById(R.id.terms_and_conditions_tv);
        clearButton = signatureView.findViewById(R.id.clear_button);
        doneButton = signatureView.findViewById(R.id.done_button);
        cancelButton = signatureView.findViewById(R.id.cancel_button);
        signatureContainer = signatureView.findViewById(R.id.signature_container);
        termsAndConditions.setMovementMethod(new ScrollingMovementMethod());
        addedStuffLinearLayout.addView(signatureView);

        // Set up the buttons
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Logic to clear the signature
                if (signatureCaptureListener != null) {
                    signatureCaptureListener.clearSignature();
                }
            }
        });

        doneButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Logic to finalize the signature
                if (signatureCaptureListener != null) {
                    signatureCaptureListener.getSignature();
                }
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (signatureCaptureListener != null) {
                    signatureCaptureListener.cancelSignature();
                }
            }
        });
    }

    private void showSimpleForm() {
        subHeadingTv.setVisibility(View.GONE);
        headingTv.setVisibility(View.GONE);
        termsAndConditions.setVisibility(View.GONE);
        if (signatureCaptureListener != null) {
            signatureCaptureListener.cancelSignature();
        }
        hideOutputTextView();
    }

    private void showContractForm() {
        subHeadingTv.setVisibility(View.VISIBLE);
        headingTv.setVisibility(View.VISIBLE);
        termsAndConditions.setVisibility(View.VISIBLE);
        if (signatureCaptureListener != null) {
            signatureCaptureListener.cancelSignature();
        }
        hideOutputTextView();
    }

    @Override
    public boolean sendAction() {
        if (!super.sendAction()) {
            return false;
        }
        sharedVtp.setDeviceInteractionListener(this);

        try {
            if (device instanceof SignatureInputDevice)
            {
                ((SignatureInputDevice)device).promptForSignature(new SignatureResponseListener() {
                    @Override
                    public void onSignatureCaptured(String signature) {
                        handleResponse(signature);
                    }

                    @Override
                    public void onSignatureError(Exception error) {
                        handleResponse(error.getMessage() != null ? error.getMessage() : "Unknown error");
                    }
                }, SignatureFormat.PointsLittleEndian, this);
            }
            else
            {
                handleResponse("Device is not a SignatureInputDevice");
            }
        } catch (Exception e) {
            handleResponse(e.getMessage() != null ? e.getMessage() : "Unknown error");
            return false;
        }

        return true;
    }

    @Override
    public void onSignatureViewEnabled(SignatureCaptureListener signatureCaptureListener) {
        if (signatureCaptureListener != null) {
            this.signatureCaptureListener = signatureCaptureListener;
        }
    }

    @Override
    public ViewGroup getSignatureViewGroup() {
        return signatureContainer;
    }
}