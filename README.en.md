<img src="docs/rhetor.png" align="right" width="100" alt="Rhetor">

# Rhetor

[Ελληνικά](README.el.md) · [APK downloads](https://github.com/Argy22/Rhetor/releases) · [Build guide](docs/BUILD.md) · [Privacy](PRIVACY.md#english)

**Rhetor** turns Greek and English speech into text on Android. You can dictate into other apps, follow a live transcript as you speak or transcribe audio files.

Speech recognition runs **on your device, without an internet connection**. The APK includes the [TinyASR](https://github.com/dkaraush/tinyasr) engine and the models you need to get started.

## Installation and first dictation

You will need an **ARM64** device running **Android 6 or later**.

1. Download the signed `Rhetor-1.0.0.apk` from [GitHub Releases](https://github.com/Argy22/Rhetor/releases) and install it.
2. Open Rhetor and wait for the models to finish installing. If the menus appear in Greek, select **⋮ → Εφαρμογή και σύστημα → Γλώσσα εφαρμογής → English**.
3. Open **⋮ → App and system → Enable voice keyboard / microphone**. Allow microphone access and enable **Rhetor Voice Input** in Android settings. You can keep your usual keyboard enabled.
4. Open a note, tap the text field and select Rhetor from the Android keyboard switcher.
5. Select **English**, tap **Start** and say “Good morning comma how are you question mark”. Tap **Stop** to insert the text into your note.

With the default punctuation settings, the result should read **“Good morning, how are you?”** In messaging apps, you decide when to send the message.

### Using FUTO Keyboard

In FUTO Keyboard settings, turn on **Voice Input → Disable built-in voice input**. If the microphone button opens a different service, select Rhetor from the Android keyboard switcher.

### Auto-start

To start listening as soon as the voice keyboard appears, enable **⋮ → Auto-start** in the keyboard menu. This option is off by default. If Rhetor is already listening, tap **Cancel** to discard the current dictation and open the menu.

## Dictation settings

The interface language is independent of the language you speak. For Greek dictation, we recommend selecting **Greek** manually. Automatic detection may select a different language, particularly for short phrases.

The voice keyboard and **Live** share the same punctuation and number settings. You can access them under **⋮ → Dictation** in the app or directly from the **⋮** menu on the voice keyboard.

### Spoken punctuation

| Mode | What you say | Result |
|---|---|---|
| **Direct** (default) | Good morning comma how are you question mark | Good morning, how are you? |
| **With prefix** | Add a period symbol period | Add a period. |
| **Off** | A period is a punctuation mark | A period is a punctuation mark |

If you select **With prefix**, say “symbol” before each command. This lets you dictate both the word “period” and the punctuation mark in the same sentence. The model may still add punctuation when commands are off. When you select **Greek** manually, Rhetor converts English question marks to Greek question marks.

You can also say “exclamation mark”, “semicolon”, “colon”, “ellipsis”, “dash”, “open parenthesis”, “close parenthesis”, “open quote” or “close quote”. Use **“new line”** and **“new paragraph”** to format your text. Say each command in full within a single dictation.

### Number format

| Mode | Example |
|---|---|
| **As recognized** (default) | Numbers keep the format returned by the model. |
| **Digits** | “One-two, test, test” → “1-2, test, test” |
| **Words** | “I have 25 messages.” → “I have twenty-five messages.” |

Conversion supports whole numbers from **0 to 999** in Greek and English. Greek number words use the neuter form. In Greek, **Digits** may also convert the indefinite article “ένα” to “1”.

## Transcription and recordings

- **Live transcription** — Tap **Live** to follow the transcript as you speak. The last few words may change until you tap **Stop**.
- **Audio file** — Select a file on your device or share it with Rhetor from another app.
- **New recording** — Open **⋮ → Recordings and files → Saved recordings → New recording**. Recording can continue with the screen off.

In **Saved recordings**, you can play, transcribe, export, share or delete a recording. Rhetor asks for confirmation before deleting one or all recordings. Copies saved outside the app remain available.

## Managing models

- **Import** — Select **Download more models** below **Import models**. Download the `.tzf.gz` file for your language from GitHub. Return to Rhetor and select **Import models**. You can import the file without extracting it.
- **Remove** — Open **⋮ → Dictation → Remove models**. Review the languages and filename before confirming. Removing a pack removes all the languages it contains. Other packs and recordings remain available.
- **Restore** — In the same menu, tap **Restore** next to a bundled pack to restore it offline. For packs you added yourself, use **Import models** again.

## Privacy and storage

Rhetor does not request internet access. It may store recordings, the last transcript, pending exports and diagnostic information locally. When you insert text into another app, that app handles the text according to its own settings. For details, please see the [privacy notes](PRIVACY.md#english).

The application ID is `io.github.argy22.rhetor`. Rhetor installs separately from Mumli and early test builds with a different application ID. Previous recordings remain in the app that created them.

## Help and feedback

Open **⋮ → Help → How it works** for detailed instructions and examples. Please review proper names and technical terms carefully, particularly when switching languages within a sentence.

When reporting an issue, please include your Android version, Rhetor version, keyboard and the steps needed to reproduce the problem. You can copy diagnostic information from **⋮ → Help → Copy log**. Remove personal information before sharing any logs. Please avoid sharing private recordings or transcripts.

## Credits and license

Rhetor is an independent fork of [Mumli](https://github.com/yshalsager/mumli). [Argy22](https://github.com/Argy22) defined the requirements and tested earlier versions on a Pixel 8 running GrapheneOS with FUTO Keyboard. ChatGPT generated the code changes, artwork and documentation for this fork.

[Changes and attribution](docs/CHANGES.md) · [GPL-3.0-or-later license](LICENSE) · [Third-party notices](NOTICE)
