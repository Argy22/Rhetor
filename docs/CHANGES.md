# Rhetor 1.0.0 · 2026-12-28

Rhetor is an independent Android fork of [Mumli](https://github.com/yshalsager/mumli) by yshalsager and contributors. [Argy22](https://github.com/Argy22) maintains Rhetor. This repository starts with the modified source tree. The changes are distributed under GPL-3.0-or-later.

## Changes from Mumli

- Added a Greek recognition model and Greek question marks for explicit Greek dictation. The bundled English pack also supports Russian and Ukrainian. The Arabic pack is no longer bundled.
- Added Greek and English menus, localized voice keyboard controls and a guide with examples and a spoken punctuation table.
- Added optional automatic listening when the voice keyboard opens. Live transcription and voice typing share spoken punctuation, paragraph commands and number formatting settings.
- Grouped menu actions by topic and added tools to remove individual models, restore bundled models and delete saved recordings individually or in bulk.
- Introduced the Rhetor / Ρήτωρ name, laurel icon and separate package ID `io.github.argy22.rhetor`. Added local signing and release checks and reduced logging of malformed speech events and import paths.

## Credits

The maintainer selected requirements and tested earlier versions. ChatGPT generated the modifications, icon and documentation. No endorsement by upstream, Telegram, FUTO or GrapheneOS is implied.

Engine and models: [TinyASR](https://github.com/dkaraush/tinyasr) and tinylid (GPL-3.0-or-later). Training data primarily [YODAS v3](https://huggingface.co/datasets/espnet/yodas3) (CC BY 3.0). Voice detection: [Silero VAD](https://github.com/snakers4/silero-vad) (MIT). Audio encoding: [libopus](https://opus-codec.org/) (BSD-3-Clause). See NOTICE for additional attributions.
