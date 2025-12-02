# Terminal UI SDK - Extracted Contents

This directory contains the extracted contents of `terminalui-release.aar` for reference and documentation purposes.

## Structure

- `AndroidManifest.xml` - SDK manifest configuration
- `R.txt` - Resource IDs
- `proguard.txt` - ProGuard rules
- `res/` - UI resources (drawables, layouts, values)
- `classes/` - Compiled Java/Kotlin classes
  - `com/fis/tripos/terminalui/` - Main package
    - `TerminalActivity.class` - Entry point Activity
    - `TerminalViewModel.class` - State management
    - `composables/` - 50+ UI screen components
    - `model/` - 20+ state model classes
    - `printing/` - Receipt printing
    - `ui/` - Theme and styling

## Key Components

### Main Classes
- `TerminalActivity` - Main entry point for payment flows
- `TerminalViewModel` - Manages payment state machine
- `UiDeviceListener` - Device event handling
- `BaseUiDeviceListener` - Base listener implementation

### Composable Screens (in composables/)
- `ScreenPinpadKt` - PIN entry screen
- `ScreenSwipeCardKt` - Card presentation prompt
- `ScreenBusyKt` - Processing indicator
- `ScreenResultKt` - Transaction result
- `ScreenTipKt` - Tip selection
- `KeypadKt` - Numeric keypad component
- `ButtonsKt` - Styled buttons
- And 40+ more...

### State Models (in model/)
- `WaitingForCard`
- `PinEntry`
- `SaleComplete`
- `DisplayError`
- And 15+ more...

## Usage

This extracted content is for:
- Documentation and reference
- Understanding SDK structure
- Linking to specific classes in Confluence/documentation
- Verification of available APIs

**Note:** These are compiled .class files. Source code is not available as this is a closed-source SDK.

## See Also
- `TERMINAL_UI_SDK_PROOF.md` - Detailed component documentation
- `TERMINAL_UI_USAGE_EXAMPLES.md` - Integration examples
- `CONFLUENCE_INVESTIGATION_REPORT.md` - Investigation findings
