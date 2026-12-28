# Build from the release tag

Use Linux with JDK 17, Android SDK 36, Build Tools 36.0.0, NDK 27.0.12077973, CMake 3.22.1, Rust via rustup, Python 3, Git and gzip. Set ANDROID_HOME to your SDK. Gradle dependencies and pinned models require network access during a fresh build.

    git clone --branch v1.0.0 https://github.com/Argy22/Rhetor.git
    cd Rhetor
    bash scripts/build-engine.sh
    bash gradlew :app:assembleFullDebug

The debug build uses a separate package suffix. The full release is signed locally with an independent key by running the following command on a clean checkout.

    bash scripts/rhetor-release.sh

The script prompts for a private keystore password via Java tools. Keep the key and password outside Git and back them up separately. A separately signed build cannot update another signer’s installation. The script writes certificate.txt and SHA256SUMS to build/rhetor/ alongside the signed APK.

The tagged repository contains the engine source, wrapper, patches and build scripts. TinyASR model files come from revision 39021c5372df3d311c9968583c60331e03ab097b. To use a local copy of the compressed models instead, set RHETOR_MODEL_DIR to the absolute path of the directory containing the .gz files before running the build script.

## Offline formatter tests (JDK 17)

    tmp=$(mktemp -d)
    javac -encoding UTF-8 -d "$tmp" app/src/main/java/dev/tinyasr/app/{SpokenPunctuation,SpokenNumbers,RecordingDeletion}.java scripts/{SpokenPunctuationTest,FeatureTest}.java
    java -cp "$tmp" dev.tinyasr.app.SpokenPunctuationTest
    java -cp "$tmp" dev.tinyasr.app.FeatureTest
