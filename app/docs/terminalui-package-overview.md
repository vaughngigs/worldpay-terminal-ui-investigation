# Terminal UI Package Overview

## Package: `com.fis.tripos.terminalui`

### What is it?

The `com.fis.tripos.terminalui` package is a **Jetpack Compose-based payment terminal UI SDK** from FIS/Worldpay that lives inside the **`terminalui-release.aar`** file.

---

## AAR File Details

**File**: `terminalui-release.aar`  
**Location**: `/app/libs/terminalui-release.aar`  
**Type**: Android Archive (AAR) - Android library package format  
**Size**: ~1.1 MB  
**Publisher**: FIS/Worldpay  
**Purpose**: Optional UI framework for TriPOS payment terminal applications

### What's Inside the AAR?

```
terminalui-release.aar
├── AndroidManifest.xml          # Library manifest
├── classes.jar                  # Compiled Java/Kotlin classes
├── res/                         # Android resources (layouts, drawables, etc.)
├── R.txt                        # Resource IDs
├── proguard.txt                 # ProGuard rules
└── META-INF/                    # Library metadata
```

The main code lives in **`classes.jar`** which contains all the compiled Kotlin classes in the `com.fis.tripos.terminalui` package.

---

## SDK vs Library: What is This?

### Answer: It's Both (but technically an **SDK**)

**It's a Library because:**
- ✅ Packaged as a reusable `.aar` file
- ✅ You add it to your project as a dependency
- ✅ Provides pre-built functionality you import and use
- ✅ Lives in your `libs/` folder

**It's an SDK because:**
- ✅ Provides a complete development framework (not just utilities)
- ✅ Includes UI components, state management, and APIs
- ✅ Has its own architecture and patterns to follow
- ✅ Comes with integration requirements and workflows
- ✅ Part of the larger "TriPOS Mobile SDK" ecosystem

**Terminology**: 
- **Formally**: It's the **"TriPOS Mobile SDK - Terminal UI Module"**
- **Technically**: It's an **Android library** (`.aar` format)
- **Functionally**: It's a **UI SDK/framework** for payment terminals

---

## How It Fits in Your Project

```
Neon Pay Terminal App
│
├── Your Custom Code
│   ├── MainActivity
│   ├── PinEntryActivity
│   └── Custom UI Components
│
└── Dependencies (libs/)
    ├── triposmobilesdk-release.aar       ← Core TriPOS SDK
    │   └── Handles: Transactions, EMV, card reading
    │
    └── terminalui-release.aar            ← Terminal UI SDK (THIS ONE)
        └── com.fis.tripos.terminalui.*
            └── Provides: Pre-built UI screens, state management
```

### Relationship to TriPOS SDK

| Component | What It Does | Required? |
|-----------|-------------|-----------|
| **triposmobilesdk-release.aar** | Core payment processing (transactions, EMV, card reading) | ✅ **Required** |
| **terminalui-release.aar** | Optional UI framework (pre-built screens, composables) | ❌ **Optional** |

The Terminal UI SDK **depends on** the core TriPOS SDK but **adds** the UI layer on top.

---

## What's Inside the Package

### Package Structure

```
com.fis.tripos.terminalui/
│
├── Core Classes
│   ├── TerminalActivity           # Main entry point
│   ├── TerminalUi                 # API interface
│   ├── TerminalViewModel          # State management
│   └── ViewModelFactory           # ViewModel creation
│
├── model/                         # State models
│   ├── WaitingForCard
│   ├── PinEntry
│   ├── SaleComplete
│   └── [20+ payment flow states]
│
├── composables/                   # UI Screens
│   ├── ScreenPinpadKt            # PIN entry screen
│   ├── ScreenSwipeCardKt         # Card prompt
│   ├── KeypadKt                  # Numeric keypad
│   └── [30+ composable screens]
│
├── printing/                      # Receipt printing
│   ├── PrintService
│   ├── AxiumReceiptMaker
│   └── PrintErrorCode
│
└── ui/                           # Theme system
    ├── ThemeKt
    ├── ColorKt
    └── TypeKt
```

---

## What You Can Use From This SDK

### 1. **Pre-Built Payment Screens** (Jetpack Compose)

Complete, ready-to-use screens:
- **PIN entry screen** with numeric keypad
- **Card reading prompts** ("Tap, swipe, or insert")
- **Transaction result screens** (success/failure)
- **Tip selection screens**
- **Processing indicators**
- **Error displays**

### 2. **UI Components** (Composables)

Reusable payment widgets:
- **Numeric keypad** (0-9, backspace, enter)
- **Amount display** (formatted currency)
- **Slide-to-cancel** gesture control
- **Contactless indicator** lights
- **Action buttons** (styled)

### 3. **State Management**

Payment flow state machine with 25+ states:
- Input states (`WaitingForCard`, `PinEntry`, `KeyedEntry`)
- Processing states (`DisplayText`, `RemoveCard`)
- Completion states (`SaleComplete`, `RefundComplete`)
- Error states (`DisplayError`, `Finished`)

### 4. **Receipt Printing** (Axium DX 8000)

APIs for physical terminal printers:
- Print receipts on built-in thermal printer
- Handle printer errors (out of paper, cover open)
- Format transaction receipts

### 5. **Device Integration**

Event listeners for:
- Card reading events
- PIN entry events
- Pre-authorization flows

### 6. **Customization**

Branding and theming:
- Logo configuration
- Color schemes
- Card brand logos (Visa, Mastercard, etc.)
- Custom typography

---

## Technical Details

### Requirements
- **Minimum Android SDK**: 29 (Android 10)
- **UI Framework**: Jetpack Compose
- **Dependencies**: Core TriPOS SDK
- **Permissions**: `INTERNET`, `ACCESS_NETWORK_STATE`

### Target Hardware
- **Primary**: Axium DX 8000 payment terminal
- **Secondary**: Android phones/tablets (software terminals)

### Architecture
- **Pattern**: MVVM (Model-View-ViewModel)
- **UI**: Declarative Jetpack Compose
- **State**: Sealed classes with reactive flows

---

## SDK Philosophy: What Problem Does It Solve?

### The Problem
Building payment terminal UIs from scratch is:
- ⏱️ **Time-consuming** - Lots of screens to build (PIN pad, card prompts, receipts)
- ⚠️ **Risk-prone** - PCI compliance requirements are strict
- 🔁 **Repetitive** - Every merchant app needs similar payment flows
- 🏗️ **Complex** - Hardware integration (printers, scanners) is difficult

### The Solution
FIS provides this SDK with:
- ✅ **Pre-built screens** - Ready-made, tested UI components
- ✅ **PCI-compliant** - Pre-certified for payment industry standards
- ✅ **Hardware optimized** - Built for Axium terminal integration
- ✅ **Consistent UX** - Standardized payment experience
- ✅ **State managed** - Robust state machine for payment flows

---

## When to Use This SDK

### ✅ Use It When:
- Building for **Axium DX 8000** terminals (primary use case)
- You want **faster development** with pre-built screens
- You need **printer/scanner integration** on Axium
- You prefer **FIS's standard UI** patterns
- You want **reduced PCI compliance burden**
- You're okay with **less UI customization**

### ❌ Skip It When:
- Building **software terminal on phones** (like your current approach)
- You want **full UI/UX control** (custom branding)
- You're comfortable building everything yourself
- You're using **Bluetooth terminals** (not Axium)
- You need **heavily customized payment flows**

---

## Your Neon Pay Terminal Project

### Current Status
- ✅ Library is included in your project (`app/libs/terminalui-release.aar`)
- ✅ Not currently being used (you're building custom UI)
- ✅ Available for future use if needed

### Current Approach: Custom UI
You're building your own UI:
- ✅ Full control over design
- ✅ Neon Pay branding
- ✅ Works on any Android device
- ✅ More development work

### Potential Future Use
When you get Axium DX 8000 terminals, you could:
- Use the **printing APIs** for receipt generation
- Reference the **composable screens** for UI patterns
- Adopt **specific components** (like the keypad)
- Keep your custom UI for branding-critical screens

---

## SDK Type Classification

| Characteristic | Terminal UI SDK |
|---------------|----------------|
| **Format** | Android Archive (`.aar`) |
| **Language** | Kotlin + Jetpack Compose |
| **Category** | UI Framework SDK |
| **Scope** | Payment terminal interfaces |
| **Integration** | Library dependency |
| **Distribution** | Pre-compiled binary |
| **Source** | Closed-source (proprietary) |
| **Documentation** | Limited (no official public docs) |

---

## Comparison: Library vs SDK

```
Library Example:
└── Gson (JSON parsing)
    └── Provides: Utility functions to parse JSON
    └── You call: gson.fromJson(...)
    └── Scope: Single purpose (JSON parsing)

SDK Example (This!):
└── Terminal UI SDK
    └── Provides: Complete UI framework + architecture + patterns
    └── You use: Activities, ViewModels, Composables, State machine
    └── Scope: Entire payment terminal UI domain
```

**Verdict**: It's an **SDK** packaged as an **Android library (`.aar`)**

---

## Real-World Analogy

Think of it like building a website:

**Without Terminal UI SDK** (Your Current Approach)
- = Building from scratch with HTML/CSS/JavaScript
- Full control, exactly what you want
- More work, more time
- You maintain everything

**With Terminal UI SDK**
- = Using a UI framework like Bootstrap or Material UI
- Pre-built components, faster development
- Less control, follow framework patterns
- Framework handles updates

Both are valid approaches - depends on your needs!

---

## Bottom Line

### What Is It?
The `com.fis.tripos.terminalui` package is a **comprehensive payment terminal UI SDK** from FIS/Worldpay, distributed as an Android library (`.aar` file).

### SDK or Library?
**Both** - but more accurately it's an **SDK**:
- Provides complete development framework
- Includes architecture, patterns, and best practices
- Packaged in library format (`.aar`)

### Should You Use It?
**Current answer: No** (you're building custom UI for software terminals)  
**Future answer: Maybe** (for Axium terminal printer/scanner integration)

### Key Takeaway
It's **Bootstrap for payment terminals** - an optional, opinionated framework that trades customization for speed. Currently in your project as a dependency but unused, which is the right approach for now.

---

**Documentation Date**: December 2, 2025  
**Status**: Extracted and documented, not actively used in project
