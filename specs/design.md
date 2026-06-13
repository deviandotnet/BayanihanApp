# Bayanihan Pantry - App Design & Behavior Specification

This document serves as the comprehensive design and behavioral specification for the Bayanihan Pantry project. It should be used by developers and AI agents as the primary reference when implementing features, handling UI states, and constructing the Jetpack Compose architecture.

## 1. Overview & Architecture

**Bayanihan Pantry** is a community surplus bridge application featuring two distinct user modes: **Consumer** and **Vendor**. 
- **Tech Stack:** Kotlin, Jetpack Compose, Material 3.
- **Architecture Pattern:** MVI (Model-View-Intent). Every screen should have a distinct `State`, `Action`, and `Event` defined in its ViewModel.
- **Design System:** All colors, typography, and components must adhere to the `Color.kt` and `Theme.kt` specifications. Avoid hardcoding colors; always use `MaterialTheme.colorScheme` or the defined brand colors.

---

## 2. Design System Tokens

Refer to `app/src/main/java/com/example/bayanihanapp/ui/theme/Color.kt`.

- **Primary Colors:** BayanihanGreen (`#2E7D32`), BayanihanGreenDark (`#1B5E20`), BayanihanGreenLight (`#81C784`).
- **Secondary/Surface Colors:** FreshLeaf (`#A5D66D`), SoftMint (`#E8F5E9`), CardBackground (`#F1F8E9`), SurfaceLight (`#F7F8F7`).
- **Status Colors:** SuccessGreen (`#4CAF50`), WarningOrange (`#FF9800`), ErrorRed (`#E53935`).
- **Typography:** `Inter` font family. Use `MaterialTheme.typography` (Heading 1, Heading 2, Body 1, Body 2, Caption).
- **Components:**
  - **Buttons:** Rounded edges (`16dp` radius), primary buttons use a green gradient (`GradientGreenStart` to `GradientGreenEnd`).
  - **Cards:** White or tinted background, subtle shadow (`4dp` elevation), `12dp` rounded corners.
  - **Status Tags:** Pill-shaped, background color with a low alpha (e.g., 20%), text color matching the status severity.

---

## 3. Consumer App Screens Behavior

### 3.1. Login Screen
- **Layout:** Full-screen gradient/white background, large hero image/icon, branded typography ("Save food. Share hope.").
- **Behavior:** 
  - Validates email and password format.
  - "Remember me" toggle persists user session.
  - Includes "Continue as Guest" for immediate onboarding without registration.
- **State Properties:** `email`, `password`, `isPasswordVisible`, `rememberMe`, `isLoading`, `errorMessage`.

### 3.2. Home / Discover Screen
- **Layout:** Contains a greeting header, promo banner ("Save Meals Today"), horizontally scrollable categories, and horizontally scrollable "Nearby Deals" and "Expiring Soon" food cards.
- **Behavior:**
  - **Categories:** Clicking a category chip navigates to the Search screen pre-filtered by that category.
  - **Food Cards:** Display original price (strikethrough) and discounted price. Stock/timer badges change color when stock is low (<3 items) or time is short (<1hr).
- **State Properties:** `userName`, `userLocation`, `nearbyDeals` (List), `expiringSoon` (List).

### 3.3. Search & Filter Screen
- **Layout:** Search bar at the top, followed by horizontal filter chips (Distance, Price, Time, Category), and a 2-column vertical grid of result cards.
- **Behavior:**
  - Real-time search debouncing (e.g., 300ms).
  - Clicking filter chips opens a bottom sheet or dropdown to adjust filter parameters.
  - Result cards load dynamically (pagination/lazy loading).
- **State Properties:** `searchQuery`, `activeFilters`, `searchResults` (List), `isSearching`.

### 3.4. Pantry Map Screen
- **Layout:** Full-screen map view with bottom sheet overlaid.
- **Behavior:**
  - Map displays custom pins with price labels (`₱50`, `₱60`).
  - Clicking a pin centers the map and brings up the corresponding deal in the bottom sheet.
  - Bottom sheet is draggable (anchors: peek, half-expanded, fully-expanded) and displays the closest deals sorted by distance.
- **State Properties:** `currentLocation`, `mapPins` (List), `selectedPinId`, `bottomSheetState`.

### 3.5. Orders Screen
- **Layout:** Top tab row (Active, Completed, Donations) and a vertical list of order cards.
- **Behavior:**
  - **Active Tab:** Shows orders currently preparing, ready for pickup, or on the way.
  - **QR Code:** Orders ready for pickup display a "Show QR Code" button. Clicking this triggers a dialog showing a scannable QR code for the vendor to scan.
  - Order card left-border color changes based on status (e.g., Green for Ready, Orange for Preparing).
- **State Properties:** `selectedTab`, `activeOrders`, `completedOrders`, `donationOrders`.

### 3.6. Profile Screen
- **Layout:** User avatar and info, "Your Impact" summary card, and a vertical list of menu items.
- **Behavior:**
  - **Impact Card:** Displays cumulative stats (`Meals Saved`, `Food Waste Reduced`, `Donations Made`).
  - Menu handles navigation to settings, payment methods, and toggling "Vendor Mode".
- **State Properties:** `userProfile`, `impactStats`.

### 3.7. Food Listing Details Screen
- **Layout:** Product Detail Page with a large hero image, an overlapping white content card with rounded top corners, and a sticky "Add to Basket" bottom bar.
- **Behavior:**
  - Displays comprehensive details: title, vendor, distance, rating, description, and crossed-out original price vs discounted price.
  - Interactive quantity selector (`[-] 1 [+]`).
  - The sticky bottom bar updates its total price dynamically based on the selected quantity.
- **State Properties:** `foodListing` (DTO), `quantity`, `isAddingToBasket`.

---

## 4. Vendor App Screens Behavior

### 4.1. Vendor Dashboard
- **Layout:** Greeting header with vendor logo, "Today's Impact" card, "Quick Actions" 2x2 grid, and a list of "Active Listings".
- **Behavior:**
  - Impact card updates in real-time based on today's sales and donations.
  - Quick Actions provide immediate navigation to primary tasks (Add Listing, Edit Inventory).
- **State Properties:** `vendorName`, `dailyEarnings`, `itemsSoldToday`, `itemsDonatedToday`, `activeListingsSummary`.

### 4.2. Listings Management
- **Layout:** Search and overflow menu top bar, Tabs (All, Active, Sold Out, Expired), and listing cards with toggle switches.
- **Behavior:**
  - Vendors can quickly toggle a listing's active status via the switch on the card.
  - "Sold out" and "Expired" tags automatically apply based on inventory count and time.
- **State Properties:** `selectedTab`, `listings` (List), `searchQuery`.

### 4.3. Create New Listing Screen
- **Layout:** Form layout with image upload area, text fields (Name, Prices, Quantity, Pickup Time), and a "Donate" toggle switch.
- **Behavior:**
  - Form validation: Discounted price must be less than original price. Pickup start time must be before end time.
  - If "Donate instead of selling" is toggled ON, price fields become disabled and are set to ₱0. Button changes to "Publish Donation".
- **State Properties:** `images`, `itemName`, `originalPrice`, `discountedPrice`, `quantity`, `pickupStartTime`, `pickupEndTime`, `isDonation`, `isValid`.

### 4.4. Orders (Vendor) Screen
- **Layout:** Tabs (New, Preparing, Ready, Completed) and order fulfillment cards.
- **Behavior:**
  - Vendors interact with these cards to move them through the pipeline.
  - A swipe-to-action or click expands options (e.g., Mark as Preparing, Mark as Ready).
  - Contains customer name and pickup time for easy reference.
- **State Properties:** `selectedTab`, `newOrders`, `preparingOrders`, `readyOrders`.

### 4.5. Insights Screen
- **Layout:** Time filter dropdown (This Week, This Month), overview stat cards, a line chart, and a "Top Selling Items" list.
- **Behavior:**
  - Line chart visualizes sales over the selected time period.
  - Top Selling items rank products by volume, displaying rank number, name, and total sold.
- **State Properties:** `timeFilter`, `totalEarned`, `totalSold`, `totalDonated`, `chartDataPoints`, `topSellingItems`.

---

## 5. Development Guidelines for Agents

1. **Jetpack Compose First:** Build UI strictly using declarative Jetpack Compose functions. Do not use legacy XML views unless absolutely necessary for external library compatibility.
2. **State Hoisting:** Keep UI components stateless where possible. Pass down state from the Screen-level Composable (which collects state from the ViewModel).
3. **Theming:** Use `BayanihanAppTheme` wrapper. Reference colors via `MaterialTheme.colorScheme` or custom extended palette objects.
4. **Modularity:** Reusable UI elements (like `FoodCard`, `StatusTag`, `SectionHeader`) must be extracted into their own Composable functions inside an `app/ui/components/` directory.
5. **State Management & Flow Coroutines:** See `specs/agents/skills/android-state-management/SKILL.md` for full details. Key rules:
   - **StateFlow** for UI state, **SharedFlow** for one-shot events. Never expose mutable flows.
   - Use `.update {}` for atomic state mutations. Never use `.value = ...`.
   - Maintain **per-section** loading/error fields (e.g., `isCategoriesLoading`, `categoriesError`) instead of a single global `isLoading`.
   - Handle all four UI states in every data section: **loading**, **error**, **empty**, and **content**.
   - Use `viewModelScope.launch` for all async work. Repositories wrap all calls in `try/catch` returning `Result<T>`.
   - Use `suspend fun` for one-time fetches. Reserve `Flow<T>` for continuous data streams only.
   - Collect `StateFlow` with `collectAsState()`. Collect `SharedFlow` events inside `LaunchedEffect(Unit)`.
