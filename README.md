# Pocketly (Daily Student Budget)

ICT602 Mobile Technology and Development, Individual Assignment (Session 20264)

**Student:** Adam Fariz bin Muhamad Amin
**Student No:** 2025239224 | **Group:** CS2703B2 | **Programme:** CS270

## Problem and target user
Students often run out of money before their PTPTN funds or scholarships arrive, as they are unaware of their daily spending limit after accounting for fixed costs. Target users: UiTM Kuala Terengganu students who use their own funds.

## Features
- 5 inputs: current balance, fixed costs, next income date (date picker), today's spending, saving mode (switch)
- Rules: days remaining, usable balance, daily budget, saving mode (90% spend, 10% emergency fund), status (Safe up to 80%, Be Careful up to 100%, Exceeded above 100%), new budget when exceeded
- Notices: "Last day" and "balance only covers fixed costs"
- Validation with specific messages, no crash on invalid input
- 3 screens: Calculate, Last Record, About
- Latest valid record saved with SharedPreferences
- Share intent: short summary with no balance or personal data

## Setup
1. Install Android Studio and JDK 17.
2. Clone: `git clone https://github.com/adamfariz066-ops/Pocketly.git`
3. Open the folder in Android Studio and wait for Gradle sync.
4. Run on a device or emulator (minimum API 26).
5. Unit tests: right-click `BudgetCalculatorTest` and choose Run.

## Screenshots
| Phone (OPPO CPH2639)                 | Tablet (Pixel Tablet emulator, API 36) |
|--------------------------------------|----------------------------------------|
| ![](screenshots/phone_calculate.jpg) | ![](screenshots/tablet_calculate.png)  |

## Testing
8 unit tests (4 normal, 2 boundary, 2 invalid) in `BudgetCalculatorTest`, all passing.
Manual test results on device are in `TEST_CASES.md`.

## Assumptions and design decisions
- Exceeded on the last day: no new budget is shown, because it would divide by zero.
- Fixed costs greater than balance are rejected with an error message.
- Today's spending must be entered (enter 0 if nothing spent yet).
- The 90% saving factor is not re-applied to the re-planned budget (follows the approved concept).

## Known limitations
- Only the latest record is stored, not a full history.
- Result is not recalculated automatically; press Calculate again after changing inputs.
- Light theme only.
- Not financial advice and no real payment processing.