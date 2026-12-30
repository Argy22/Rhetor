# Rhetor

<img src="docs/rhetor.png" align="right" width="100" alt="Rhetor">

[Ελληνικά](README.el.md) · [Updates](#updates) · [APK downloads](https://github.com/Argy22/Rhetor/releases) · [Build guide](docs/BUILD.md) · [Privacy](PRIVACY.md#english)

<br>
**Rhetor** turns Greek and English speech into text on Android. You can dictate into other apps, follow a live transcript as you speak or transcribe audio files.

<br>
Speech recognition runs **on your device, without an internet connection**. The APK includes the [TinyASR](https://github.com/dkaraush/tinyasr) engine and the models you need to get started.

<br>

## Screenshots

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="31%" alt="Completed English transcript in light mode"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="31%" alt="The same transcript in dark mode"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/52934.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/52934.png" width="31%" alt="Rhetor main menu"></a>
</p>

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/52936.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/52936.png" width="31%" alt="English voice typing while listening"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="31%" alt="Voice typing options for auto-start, spoken punctuation and number format"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/52935.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/52935.png" width="31%" alt="Contents of the in-app guide"></a>
</p>

<br>

## Installation and first dictation

You will need an **ARM64** device running **Android 6 or later**.

1. Download the signed APK from [GitHub Releases](https://github.com/Argy22/Rhetor/releases/latest) and install it.

2. Open Rhetor and wait for the models to finish installing. If the menus appear in Greek, select **⋮ → Εφαρμογή και σύστημα → Γλώσσα εφαρμογής → English**.

3. Open **⋮ → App and system → Enable voice keyboard / microphone**. Allow microphone access and enable **Rhetor Voice Input** in Android settings. You can keep your usual keyboard enabled.

4. Open a note, tap the text field and select Rhetor from the Android keyboard switcher.

5. Select **English**, tap **Start** and say “Good morning comma how are you question mark”. Tap **Stop** to insert the text into your note.

<br>
With the default punctuation settings, the result should read **“Good morning, how are you?”** In messaging apps, you decide when to send the message.

<br>

### Using FUTO Keyboard

In FUTO Keyboard settings, turn on **Voice Input → Disable built-in voice input**. If the microphone button opens a different service, select Rhetor from the Android keyboard switcher.

<br>

### Auto-start

To start listening as soon as the voice keyboard appears, enable **⋮ → Auto-start** in the keyboard menu. This option is off by default. If Rhetor is already listening, tap **Cancel** to discard the current dictation and open the menu.

<br>

## Updates

Rhetor has no internet permission and does not check for updates itself.

<br>
**With [Obtainium](https://obtainium.imranr.dev/)**

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.argy22.rhetor%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FArgy22%2FRhetor%22%2C%22author%22%3A%22Argy22%22%2C%22name%22%3A%22Rhetor%22%7D"><img src="docs/obtainium.png" width="190" alt="Get it on Obtainium"></a>

On your Android device, tap the badge and confirm that you want to add Rhetor. If the link does not open, select **Add app** in Obtainium and paste `https://github.com/Argy22/Rhetor`. Allow Obtainium to send notifications for new releases.

<br>
**Without Obtainium**

Download the APK from the [latest release](https://github.com/Argy22/Rhetor/releases/latest), open it and select **Update**. Leave the existing app installed to keep your settings and recordings. For GitHub notifications, open the [repository](https://github.com/Argy22/Rhetor) and select **Watch → Custom → Releases → Apply**.

<br>

## Dictation settings

The interface language is independent of the language you speak. For Greek dictation, we recommend selecting **Greek** manually. Automatic detection may select a different language, particularly for short phrases.

<br>
The voice keyboard and **Live** share the same punctuation and number settings. You can access them under **⋮ → Dictation** in the app or directly from the **⋮** menu on the voice keyboard.

<br>

### Spoken punctuation

| Mode | What you say | Result |
|---|---|---|
| **Direct** (default) | Good morning comma how are you question mark | Good morning, how are you? |
| **With prefix** | Add a period symbol period | Add a period. |
| **Off** | A period is a punctuation mark | A period is a punctuation mark |

<br>
If you select **With prefix**, say “symbol” before each command. This lets you dictate both the word “period” and the punctuation mark in the same sentence. The model may still add punctuation when commands are off. When you select **Greek** manually, Rhetor converts English question marks to Greek question marks.

<br>
You can also say “exclamation mark”, “semicolon”, “colon”, “ellipsis”, “dash”, “open parenthesis”, “close parenthesis”, “open quote” or “close quote”. Use **“new line”** and **“new paragraph”** to format your text. Say each command in full within a single dictation.

<br>

### Number format

| Mode | Example |
|---|---|
| **As recognized** (default) | Numbers keep the format returned by the model. |
| **Digits** | “One-two, test, test” → “1-2, test, test” |
| **Words** | “I have 25 messages.” → “I have twenty-five messages.” |

<br>
Conversion supports whole numbers from **0 to 999** in Greek and English. Greek number words use the neuter form. In Greek, **Digits** may also convert the indefinite article “ένα” to “1”.

<br>

## Transcription and recordings

- **Live transcription** — Tap **Live** to follow the transcript as you speak. The last few words may change until you tap **Stop**.

- **Audio file** — Select a file on your device or share it with Rhetor from another app.

- **New recording** — Open **⋮ → Recordings and files → Saved recordings → New recording**. Recording can continue with the screen off.

<br>
In **Saved recordings**, you can play, transcribe, export, share or delete a recording. Rhetor asks for confirmation before deleting one or all recordings. Copies saved outside the app remain available.

<br>

## Managing models

- **Import** — Select **Download more models** below **Import models**. Download the `.tzf.gz` file for your language from GitHub. Return to Rhetor and select **Import models**. You can import the file without extracting it.

- **Remove** — Open **⋮ → Dictation → Remove models**. Review the languages and filename before confirming. Removing a pack removes all the languages it contains. Other packs and recordings remain available.

- **Restore** — In the same menu, tap **Restore** next to a bundled pack to restore it offline. For packs you added yourself, use **Import models** again.

<br>

## Privacy and storage

Rhetor does not request internet access. It may store recordings, the last transcript, pending exports and diagnostic information locally. When you insert text into another app, that app handles the text according to its own settings. For details, please see the [privacy notes](PRIVACY.md#english).

<br>
The application ID is `io.github.argy22.rhetor`. Rhetor installs separately from Mumli and early test builds with a different application ID. Previous recordings remain in the app that created them.

<br>

## Help and feedback

Open **⋮ → Help → How it works** for detailed instructions and examples. Please review proper names and technical terms carefully, particularly when switching languages within a sentence.

<br>
When reporting an issue, please include your Android version, Rhetor version, keyboard and the steps needed to reproduce the problem. You can copy diagnostic information from **⋮ → Help → Copy log**. Remove personal information before sharing any logs. Please avoid sharing private recordings or transcripts.

<br>

## Credits and license

Rhetor is an independent fork of [Mumli](https://github.com/yshalsager/mumli). [Argy22](https://github.com/Argy22) defined the requirements and tested earlier versions on a Pixel 8 running GrapheneOS with FUTO Keyboard. ChatGPT generated the code changes, artwork and documentation for this fork.

<br>
[Changes and attribution](docs/CHANGES.md) · [GPL-3.0-or-later license](LICENSE) · [Third-party notices](NOTICE)
