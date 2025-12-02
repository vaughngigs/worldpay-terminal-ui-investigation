# Terminal UI SDK - Screens & Components Usage Guide

**Package:** `com.fis.tripos.terminalui`  
**Documentation Date:** December 2, 2025  
**Status:** Reverse-engineered (no official docs available)

---

## Table of Contents

1. [Ready-to-Use Screens](#ready-to-use-screens)
2. [UI Components](#ui-components)
3. [State Classes](#state-classes)
4. [How to Use These Screens](#how-to-use-these-screens)
5. [Integration Patterns](#integration-patterns)
6. [Code Examples](#code-examples)

---

## Ready-to-Use Screens

These are complete, pre-built Compose screens for the payment flow. All are in `com.fis.tripos.terminalui.composables` package.

### Payment Flow Screens

| Class Name | Purpose | When Used | Key Features |
|------------|---------|-----------|--------------|
| **`ScreenPinpadKt`** | PIN entry screen | Customer needs to enter PIN | • Numeric keypad (0-9)<br>• Secure input display<br>• Amount display<br>• Cancel button |
| **`ScreenSwipeCardKt`** | Card presentation prompt | Waiting for card tap/swipe/insert | • Contactless animation<br>• "Tap, swipe, or insert" instructions<br>• Card scheme logos<br>• Cancel option |
| **`ScreenPaymentMethodsKt`** | Payment type selection | Multiple payment options available | • Credit/Debit selection<br>• Contactless/Chip/Swipe icons<br>• List of available methods |
| **`ScreenBusyKt`** | Processing indicator | Transaction processing | • Loading spinner<br>• Status message<br>• "Please wait" text<br>• Cannot be cancelled |
| **`ScreenResultKt`** | Transaction result | After transaction completes | • Success/Failure indicator<br>• Transaction details<br>• Amount<br>• Receipt option |
| **`ScreenRemoveCardKt`** | Remove card prompt | After chip/swipe read | • "Remove your card" message<br>• Visual card icon<br>• Countdown timer (optional) |

### Input Screens

| Class Name | Purpose | When Used | Key Features |
|------------|---------|-----------|--------------|
| **`ScreenCustomInputKt`** | Generic text input | Postal code, CVV, etc. | • Custom keyboard<br>• Input validation<br>• Label/hint text<br>• Character limit |
| **`ScreenTipKt`** | Tip selection | Restaurant/service transactions | • Percentage options (15%, 18%, 20%)<br>• Custom amount option<br>• No tip option<br>• Calculated amounts |
| **`ScreenTipCustomInputKt`** | Custom tip amount entry | User selects "Custom" tip | • Numeric keypad<br>• Currency input<br>• Tip preview<br>• Total calculation |
| **`ScreenChoiceSelectionKt`** | Multiple choice selection | AID selection, account type, etc. | • Scrollable list<br>• Radio button style<br>• Confirm button |
| **`ScreenConfirmationKt`** | Amount/action confirmation | Before processing payment | • Large amount display<br>• "Confirm" button<br>• "Cancel" button<br>• Transaction details |

### Error & Special Screens

| Class Name | Purpose | When Used | Key Features |
|------------|---------|-----------|--------------|
| **`ScreenGenericErrorKt`** | Generic error display | Any error occurs | • Error icon<br>• Error message<br>• Error code<br>• "Try Again" / "Cancel" buttons |
| **`ScreenCardErrorKt`** | Card reading errors | Card read fails | • "Card error" message<br>• Retry instructions<br>• Different card prompt<br>• Cancel option |
| **`ScreenCardClashKt`** | Multiple cards detected | More than one card near reader | • "Remove extra cards" message<br>• Icon showing card conflict<br>• Retry prompt |
| **`ScreenPrintDuplicateKt`** | Print duplicate receipt | Customer requests copy | • "Print duplicate?" prompt<br>• Yes/No buttons<br>• Receipt preview (optional) |

---

## UI Components

These are reusable building blocks that the screens are made from. You can use these to build custom screens.

### Interactive Components

| Class Name | Component | Purpose | Usage |
|------------|-----------|---------|-------|
| **`KeypadKt`** | Numeric keypad | PIN/amount entry | 0-9 buttons, backspace, enter |
| **`ButtonsKt`** | Styled buttons | Actions | Positive/negative buttons, loading states |
| **`SlideToCancelKt`** | Swipe-to-cancel widget | Cancel long operations | Slide gesture, visual feedback |
| **`TopBarKt`** | Navigation bar | Screen header | Back button, title, actions |

### Display Components

| Class Name | Component | Purpose | Usage |
|------------|-----------|---------|-------|
| **`TitledAmountKt`** | Formatted currency display | Show transaction amounts | Large currency text with label |
| **`LogoKt`** | Brand logo | Merchant/app branding | Custom logo display |
| **`ContactlessLightsKt`** | Contactless indicator | Card tap animation | Pulsing lights/waves |
| **`SpannableTextKt`** | Formatted text | Rich text display | Bold, colors, multiple styles |
| **`TextKt`** | Styled text | Standard text | Theme-aware text components |

### Dialogs

| Class Name | Component | Purpose | Usage |
|------------|-----------|---------|-------|
| **`WarningDialogKt`** | Warning popup | Show warnings | Alert with OK/Cancel |
| **`PrinterErrorDialogKt`** | Printer error | Printer issues | Out of paper, cover open, etc. |
| **`CashbackUnsupportedCardDialogKt`** | Cashback error | Card doesn't support cashback | Error message with dismiss |
| **`ExceptionUiKt`** | Exception display | Unexpected errors | Stack trace, error details |

### Layout Components

| Class Name | Component | Purpose | Usage |
|------------|-----------|---------|-------|
| **`TerminalFrameKt`** | Screen container | Consistent layout | Standard padding, background |
| **`Dx8000Kt`** | Axium-specific layout | DX8000 terminal optimization | 7" screen layout helpers |
| **`ChoiceSelectionKt`** | Choice list builder | Build selection screens | List with selection state |

---

## State Classes

These represent the different states in the payment flow. The SDK uses these to determine which screen to show.

All are in `com.fis.tripos.terminalui.model` package.

### State Flow

```
Initialising
    ↓
WaitingForCard
    ↓
PinEntry (if required)
    ↓
DisplayText (processing messages)
    ↓
RemoveCard
    ↓
CardRemoved
    ↓
SaleComplete / RefundComplete / AuthorizationComplete
    ↓
Finished
```

### State Classes Reference

| State Class | Screen Shown | Description |
|-------------|--------------|-------------|
| **`Initialising`** | Loading screen | SDK initializing |
| **`WaitingForCard`** | `ScreenSwipeCardKt` | Waiting for card presentation |
| **`PinEntry`** | `ScreenPinpadKt` | PIN entry required |
| **`KeyedEntry`** | `ScreenCustomInputKt` | Manual card number entry |
| **`UserInputRequired`** | `ScreenCustomInputKt` | Generic input needed (ZIP, CVV) |
| **`UserSelectionRequired`** | `ScreenChoiceSelectionKt` | Choice selection (AID, account type) |
| **`AmountConfirmationRequired`** | `ScreenConfirmationKt` | Confirm transaction amount |
| **`DisplayText`** | `ScreenBusyKt` | Show processing message |
| **`RemoveCard`** | `ScreenRemoveCardKt` | Prompt to remove card |
| **`CardRemoved`** | Transition state | Card removed successfully |
| **`DisplaySecureCustomerAuthRequired`** | Special prompt | SCA (3D Secure) needed |
| **`SaleComplete`** | `ScreenResultKt` | Sale transaction finished |
| **`RefundComplete`** | `ScreenResultKt` | Refund transaction finished |
| **`AuthorizationComplete`** | `ScreenResultKt` | Pre-auth finished |
| **`DisplayError`** | `ScreenGenericErrorKt` | Error occurred |
| **`PrintDuplicate`** | `ScreenPrintDuplicateKt` | Print duplicate receipt |
| **`PrinterError`** | `PrinterErrorDialogKt` | Printer error |
| **`Finished`** | Exit | Flow complete |

---

## How to Use These Screens

There are **three approaches** to using the Terminal UI SDK screens:

### Approach 1: Launch Complete Flow (Easiest)

Use the SDK's `TerminalActivity` which handles everything for you.

**Pros:**
- ✅ Complete payment flow handled automatically
- ✅ All states managed by SDK
- ✅ Minimal code required
- ✅ Pre-tested and PCI compliant

**Cons:**
- ❌ Limited customization
- ❌ Must follow SDK's UX flow
- ❌ Black box - can't control individual steps

**When to use:** Quick integration, don't need custom branding

---

### Approach 2: State-Based Integration (Moderate)

Use `TerminalViewModel` to manage state, build your own UI that responds to states.

**Pros:**
- ✅ Full control over UI appearance
- ✅ Can customize individual screens
- ✅ Still use SDK's state management
- ✅ Mix custom and SDK screens

**Cons:**
- ❌ More complex integration
- ❌ Need to handle all state transitions
- ❌ Must understand state machine

**When to use:** Need custom branding, want some SDK features

---

### Approach 3: Component-Level Integration (Advanced)

Import individual composables and build everything yourself.

**Pros:**
- ✅ Total control over UX flow
- ✅ Cherry-pick components you want
- ✅ Full customization
- ✅ Can diverge from SDK patterns

**Cons:**
- ❌ Most work required
- ❌ Must implement state management yourself
- ❌ Bypassing SDK's built-in logic
- ❌ May not be PCI compliant without care

**When to use:** Unique requirements, full custom solution

---

## Integration Patterns

### Pattern 1: Launch TerminalActivity

**Setup Required:**
1. Add Terminal UI AAR to build.gradle
2. Enable Jetpack Compose
3. Ensure TriPOS SDK is initialized

**Code:**

```java
// In your Activity
public void startPayment() {
    try {
        // Create intent for TerminalActivity
        Class<?> terminalActivityClass = 
            Class.forName("com.fis.tripos.terminalui.TerminalActivity");
        Intent intent = new Intent(this, terminalActivityClass);
        
        // Pass transaction data (parameters discovered through experimentation)
        intent.putExtra("AMOUNT", "10.00");
        intent.putExtra("TRANSACTION_TYPE", "SALE");
        // More extras may be required - TBD through testing
        
        // Launch and wait for result
        startActivityForResult(intent, REQUEST_CODE_PAYMENT);
        
    } catch (ClassNotFoundException e) {
        Log.e(TAG, "Terminal UI not available", e);
    }
}

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    if (requestCode == REQUEST_CODE_PAYMENT) {
        if (resultCode == RESULT_OK) {
            // Payment successful
            // Extract result data from intent
        } else {
            // Payment cancelled or failed
        }
    }
}
```

**Status:** ⚠️ **Untested** - Need to discover required extras through experimentation

---

### Pattern 2: Use TerminalViewModel

**Setup Required:**
1. Add Terminal UI AAR
2. Enable Jetpack Compose
3. Create Compose-based UI
4. Implement state observers

**Code:**

```kotlin
// In your Composable
@Composable
fun PaymentScreen(viewModel: TerminalViewModel) {
    val state by viewModel.terminalState.observeAsState()
    
    when (state) {
        is Initialising -> {
            // Show loading
            ScreenBusy(message = "Initializing...")
        }
        
        is WaitingForCard -> {
            // Show card prompt
            ScreenSwipeCard(
                amount = state.amount,
                onCancel = { viewModel.cancel() }
            )
        }
        
        is PinEntry -> {
            // Show PIN pad
            ScreenPinpad(
                amount = state.amount,
                onPinEntered = { pin -> viewModel.submitPin(pin) },
                onCancel = { viewModel.cancel() }
            )
        }
        
        is SaleComplete -> {
            // Show success
            ScreenResult(
                success = true,
                amount = state.amount,
                onDone = { viewModel.finish() }
            )
        }
        
        is DisplayError -> {
            // Show error
            ScreenGenericError(
                error = state.errorMessage,
                onRetry = { viewModel.retry() },
                onCancel = { viewModel.cancel() }
            )
        }
        
        // Handle other states...
    }
}
```

**Status:** ⚠️ **Theoretical** - Method signatures need to be discovered

---

### Pattern 3: Use Individual Composables

**Setup Required:**
1. Add Terminal UI AAR
2. Enable Jetpack Compose
3. Import specific composables

**Code:**

```kotlin
// Use just the keypad component in your custom screen
@Composable
fun MyCustomPinScreen() {
    var pinValue by remember { mutableStateOf("") }
    
    Column {
        Text("Enter PIN")
        
        // Use Terminal UI's keypad
        Keypad(
            onKeyPressed = { key ->
                when (key) {
                    is KeypadKey.Digit -> pinValue += key.value
                    is KeypadKey.Backspace -> pinValue = pinValue.dropLast(1)
                    is KeypadKey.Enter -> submitPin(pinValue)
                }
            }
        )
        
        // Your custom UI elements
        MyCustomButton("Cancel") { /* ... */ }
    }
}
```

**Status:** ⚠️ **Needs Discovery** - Need to find actual Keypad API

---

## Code Examples

### Example 1: Minimal Test Setup

This is the **first thing to try** - just see if we can launch it.

```java
// TerminalUiTestActivity.java
public class TerminalUiTestActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Button btnTest = new Button(this);
        btnTest.setText("Launch Terminal UI");
        btnTest.setOnClickListener(v -> launchTerminalUI());
        setContentView(btnTest);
    }
    
    private void launchTerminalUI() {
        try {
            Class<?> cls = Class.forName("com.fis.tripos.terminalui.TerminalActivity");
            startActivity(new Intent(this, cls));
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("TerminalUI", "Launch failed", e);
        }
    }
}
```

### Example 2: With Transaction Data

Once we know it launches, try passing data:

```java
private void launchTerminalUIWithData() {
    try {
        Class<?> cls = Class.forName("com.fis.tripos.terminalui.TerminalActivity");
        Intent intent = new Intent(this, cls);
        
        // Experiment with different extras
        intent.putExtra("amount", "10.00");
        intent.putExtra("transactionType", "SALE");
        intent.putExtra("currency", "USD");
        
        startActivityForResult(intent, 1001);
    } catch (Exception e) {
        handleError(e);
    }
}
```

### Example 3: Using Reflection to Access Composables

If direct imports don't work, use reflection:

```java
private void showPinPadViaReflection() {
    try {
        // Try to access the PIN pad composable
        Class<?> pinpadClass = Class.forName(
            "com.fis.tripos.terminalui.composables.ScreenPinpadKt"
        );
        
        // List all methods to understand the API
        Method[] methods = pinpadClass.getDeclaredMethods();
        for (Method method : methods) {
            Log.d(TAG, "Method: " + method.getName() + 
                  " Params: " + Arrays.toString(method.getParameterTypes()));
        }
        
        // Try to invoke (parameters TBD)
        // ...
        
    } catch (ClassNotFoundException e) {
        Log.e(TAG, "Class not found", e);
    }
}
```

---

## Discovery Roadmap

To fully document this SDK, we need to discover:

### Phase 1: Basic Launch ✅ Ready to Test
- [ ] Can we launch `TerminalActivity`?
- [ ] What extras does it require?
- [ ] Does it need TriPOS SDK initialized first?
- [ ] What does it return in `onActivityResult`?

### Phase 2: ViewModel Integration
- [ ] How to create `TerminalViewModel`?
- [ ] What methods does it expose?
- [ ] How to observe state changes?
- [ ] How to trigger transitions?

### Phase 3: Composable Access
- [ ] Are composables accessible directly?
- [ ] What are their function signatures?
- [ ] What parameters do they require?
- [ ] Can we use them standalone?

### Phase 4: Component Details
- [ ] Keypad: How to use, what callbacks?
- [ ] Buttons: Styling options, events?
- [ ] Custom input: Validation, formatting?
- [ ] Amount display: Currency formatting?

### Phase 5: Advanced Features
- [ ] Printer integration: How to print receipts?
- [ ] Branding: How to customize logos/colors?
- [ ] Theme: Can we override colors?
- [ ] Error handling: Custom error screens?

---

## Testing Strategy

### Step 1: Verify AAR Integration
```bash
# In build.gradle.kts, add:
implementation(files("libs/terminalui-release.aar"))

# Sync and verify no errors
```

### Step 2: Enable Compose
```kotlin
android {
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
}
```

### Step 3: Create Test Activity
- Simple activity with one button
- Try to launch TerminalActivity
- Log all errors and results

### Step 4: Iterate and Document
- Try different extras
- Observe behavior
- Document what works
- Note what fails

---

## Known Limitations

⚠️ **No Official Documentation**
- Everything is discovered through experimentation
- APIs may change without notice
- No support from FIS/Worldpay

⚠️ **Closed Source**
- Cannot modify SDK behavior
- Must work within SDK constraints
- Limited debugging capability

⚠️ **Compose Required**
- Must enable Jetpack Compose
- Increases app size
- Requires Kotlin support

⚠️ **Axium-Centric**
- Many features require Axium DX 8000
- Printer/scanner won't work on phones
- Some screens may be terminal-specific

---

## Next Steps

1. **Implement basic test** (Pattern 1 example)
2. **Run and observe** what happens
3. **Document findings** (errors, behavior, results)
4. **Iterate** based on what we learn
5. **Update this guide** with actual working code

---

## Questions to Answer Through Testing

1. **Can we launch TerminalActivity at all?**
   - If yes: What's required to make it work?
   - If no: What error do we get?

2. **What data does it need?**
   - Amount? Transaction type? Device info?
   - How is data passed? Intent extras? Bundle?

3. **How does it integrate with TriPOS?**
   - Does it call TriPOS internally?
   - Do we need to initialize TriPOS first?
   - Does it return TriPOS response objects?

4. **Can we customize it?**
   - Can we change colors/branding?
   - Can we skip certain screens?
   - Can we inject our own logic?

5. **What does it return?**
   - Transaction result?
   - Error codes?
   - Receipt data?

---

**Documentation Status:** 🟡 **In Progress**  
This guide will be updated as we discover more through testing and experimentation.

**Last Updated:** December 2, 2025  
**Next Update:** After first successful test run
