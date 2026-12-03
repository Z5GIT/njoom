# Test plan

## Automated checks

- `testDebugUnitTest`: validates 24-hour time parsing, invalid time rejection, reminder offset and chronological ordering.
- `connectedDebugAndroidTest`: launches `MainActivity` in an Android emulator and verifies the main calendar surface and primary navigation are present.
- `assembleDebug`: compiles and packages the debug APK.

## Manual device checks before a public release

1. Change device language to Persian and English; confirm RTL layout remains readable.
2. Test month transitions around the end of Esfand and the start of Farvardin.
3. Create, edit and delete events, then force-close and reopen the app to verify persistence.
4. Schedule a reminder, grant notification permission, and check delivery with battery saver both on and off.
5. Reboot the phone and verify scheduled reminders are restored.
6. Test dark mode and each text-scale setting on a small display and a large display.

The repository includes automation for build and smoke tests. Real-device checks must be completed on physical Android hardware before production release.
