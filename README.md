# SariSync 1.2.1

## Install
Copy SariSync.apk to an Android 8.0 or newer phone, open it in Files and follow the Android installation prompts. The package is ph.sarisync.store. SariSync.aab is for a store upload, not direct installation. Download both from [GitHub Releases](https://github.com/nhickjonel-ctrl/SariSync/releases/latest).

## Scan products on Android
In Inventory, tap Scan and allow camera access. Center one barcode in the frame. The app reads one code per tap with the bundled ZXing scanner. You can also enter the number and tap Go. Assign codes to older products in Edit. Each variation can have its own code.

A match opens the price and restock form. Tap the quantity buttons to add up a delivery or enter the quantity directly. Update stock saves the change. In Sell, scanning adds a unit to the cart or opens the quantity picker for measured goods.

For an unknown retail code, the app sends the barcode to Open Food Facts when online. Review the suggested name, size, brand and photo. Enter your selling price and stock, then save. Supply any missing details yourself. Saved products and images remain available offline. Open Food Facts contributors provide data under ODbL and images under CC BY-SA 3.0. See https://world.openfoodfacts.org/data for attribution and reuse terms.

## Multiple stores
Tap the store name at the top to rename or switch stores or create a new one. My store holds your original records. Stores share the device and storage quota. The switcher provides separate records without password protection. Export a separate backup for each store. Restore replaces records in the selected store.

## Run a store
New products require a photo. In Add or Edit, tap Take photo to open the phone camera, or Gallery to choose a saved image. Accept the picture, adjust the crop if needed and tap Save product. Existing records can keep their original details. Tap a product to add a variation with its own stock and price. Variations use the main photo unless you choose another one. Use Qty to sell by weight or volume. Five units or fewer triggers the low stock label. Use Inventory > Edit to change the remaining quantity after restocking. Sample products are saved as ordinary inventory, so skip samples when setting up real records.

Use Sell to adjust quantities and review the cart. Leave the customer blank for cash, or enter a unique customer name for credit. Names differing only in capitalization share a balance. Sales are final in this version. Use Utang > Collect for full or partial payments. Sales includes credit sales on the sale date. Cash received includes cash sales and repayments on their payment dates. Reports use the device clock.

## Protect your records
Sales > Export saves a plain JSON file containing all inventory, photos, sales and customers. Store a private copy off the phone regularly and before uninstalling or clearing app storage. Sales > Restore replaces all records after confirmation. Export first. The browser and Android editions have separate storage. There is no cloud sync. The Android app uses WebView local storage, so verify free storage and exports before extended use.

## Build and test
Use Android Studio with JDK 17 or newer and Android SDK 35. Open the project root or run gradlew.bat assembleDebug. Run release.ps1 in PowerShell to build the signed APK and bundle. Increase versionCode for each update. Keep the original release.p12 and password under %LOCALAPPDATA%\SariSyncSigning private. password.xml is protected by the current Windows account and machine. Securely back up the key and its password separately before changing computers. Do not commit them.

For web testing run node server.cjs then open http://127.0.0.1:4173. Stop the server before running node test.cjs with playwright-core installed and Chrome available. Bump the cache name in sw.js after changing the web app.

Run node barcode-test.cjs separately with internet access to test a live lookup, offline reuse, restocking and store isolation. The browser test covers offline reload, cash and credit sales, inventory entry, partial payment, reporting and export/restore. Test Android file selection and restore with disposable records on the intended phone before live use.

