<div align="center">

# Device Recovery & Collection Management App

**Native Android application for structured, SMS-based recovery reporting**

Java · Android SDK · XML · Gradle · Android Studio

[Overview](#overview) · [Features](#key-features) · [Architecture](#system-architecture) · [Getting Started](#getting-started)

</div>

---

## Overview

The **Device Recovery and Collection Management App** is a native Android project designed to simplify device collection and recovery reporting for authorized telecom field operations.

Instead of manually typing a complete recovery message, users enter the required information into dedicated forms. The application prepares an SMS in a consistent format using predefined templates, providing a focused workflow for reporting customer references and equipment details.

The project demonstrates Android development, form-based data collection, mobile interface design, and SMS framework integration.

## Why This Project?

Manual recovery reporting often requires repeated data entry and consistent message formatting. Missing fields, incorrectly entered references, and inconsistent formats can lead to unnecessary clarification.

| Manual reporting | Application approach |
| --- | --- |
| Compose each message manually | Prepare messages with predefined templates |
| Remember the required fields | Enter details through labelled forms |
| Repeatedly type similar information | Select a dedicated recovery module |
| Review free-text entries | Use structured input and validation |

The goal is to improve message preparation and consistency. No measured performance improvement or delivery guarantee is claimed.

## Key Features

- **CP Recovery:** Dedicated form for customer reference (RTN) entry and recovery reporting.
- **Wi-Fi Recovery:** Structured equipment recovery form with request and device category selections.
- **Multiple Device Categories:** Supports the documented FWA, FTTH, IPTV and DTH selections.
- **Extended Details:** Captures relevant equipment identifiers, unit information and additional remarks.
- **SMS Template Integration:** Prepares standardized text messages using the entered information.
- **SMS-Based Communication:** Uses the Android SMS framework for submission to an authorized destination.
- **Simple Navigation:** Recovery modules are accessible from a dedicated dashboard.

## Application Modules

| Module | Purpose |
| --- | --- |
| Splash Screen | Introduces the application |
| Recovery Dashboard | Provides access to CP and Wi-Fi Recovery |
| CP Recovery | Collects the required customer reference |
| Wi-Fi Recovery | Collects reference, request type, device category and unit information |
| Extended Details | Captures serial number and additional information when required |

### Supported Device Categories

| Category | Full Form |
| --- | --- |
| FWA | Fixed Wireless Access |
| FTTH | Fiber to the Home |
| IPTV | Internet Protocol Television |
| DTH | Direct to Home |

<!-- Optional: add privacy-safe screenshots of the five screens to a screenshots folder, then link them here. Do not include real customer records or confidential configurations. -->

## System Architecture

The following diagram represents the project's documented logical design, rather than verified Java class names or source-file structure.

```mermaid
flowchart TD
    A["Launch application"] --> B["Recovery dashboard"]
    B --> C["CP Recovery"]
    B --> D["Wi-Fi Recovery"]
    D --> E["Extended details, if required"]
    C --> F["Validate and format input"]
    D --> F
    E --> F
    F --> G{"Input valid?"}
    G -- No --> H["Correct the required fields"]
    H --> F
    G -- Yes --> I["Prepare structured SMS"]
    I --> J{"Authorized destination and SMS capability?"}
    J -- No --> K["Stop and show appropriate feedback"]
    J -- Yes --> L["Submit through Android SMS framework"]
    L --> M["Carrier and receiving service"]
```

> The application prepares and submits the report locally. Message submission, carrier delivery, and receiving-service acceptance are separate events.

## Technology Stack

| Technology | Role |
| --- | --- |
| Java | Application logic and event handling |
| XML | Android layouts and interface components |
| Android Studio | Development, debugging and build environment |
| Android SDK | Native application APIs |
| Gradle | Build automation and dependency management |
| Android SMS framework | Structured SMS submission |
| Android Manifest | Application components and permission declarations |

## Getting Started

### Prerequisites

- Android Studio
- A compatible JDK and Android SDK
- A compatible Android device or emulator
- An approved test SIM and destination when testing real SMS behavior

### Installation and Execution

1. Open this repository on GitHub and select **Code > Download ZIP**, or clone it using its repository URL.
2. Extract the downloaded archive, if applicable.
3. In Android Studio, select **Open** and choose the project directory containing its Gradle build configuration.
4. Wait for Gradle synchronization to finish.
5. Install any missing SDK components requested by Android Studio.
6. Select an emulator or connected Android device.
7. Click **Run** to build and launch the application.

An emulator is suitable for testing screen navigation and form behavior. Use a compatible physical device and an authorized testing environment for actual SMS testing. The project's Gradle files should be consulted for the exact SDK and dependency requirements.

## Testing Checklist

These are recommended verification scenarios, not recorded pass results.

- [ ] Application launches and navigates correctly.
- [ ] CP Recovery and Wi-Fi Recovery forms open correctly.
- [ ] Required fields and reference formats are checked.
- [ ] Generated SMS follows the approved template.
- [ ] Permission denial is handled appropriately.
- [ ] Unavailable SIM or cellular network is handled safely.
- [ ] Repeated submission and uncertain send outcomes are reviewed.
- [ ] Real customer data is excluded from test records and logs.

## Scope and Limitations

- The application focuses on **SMS-based reporting**, not remote device control, GPS tracking or physical recovery.
- No cloud backend, live location tracking or database integration is established by the project documentation.
- SMS functionality requires a compatible device, appropriate permissions, an active SIM and available carrier service.
- Successful local submission does not guarantee reception or processing by the destination.

## Future Enhancements

- Improved field-level validation and error feedback.
- Additional approved recovery categories and message templates.
- Accessibility and interface improvements.
- Privacy-aware local reporting history.
- More comprehensive automated and device compatibility testing.

## Privacy and Responsible Use

This project is intended for educational and authorized reporting purposes. Use fictional references while testing. Never publish customer data, credentials, private contact information, signing keys or confidential service destinations in a public GitHub repository. Review SMS permissions and destination authorization before real-world use.

---

<div align="center">

**Academic Android Development Project**  
Focused on native mobile interfaces, structured data collection, and SMS integration.

</div>
