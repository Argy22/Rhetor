#!/usr/bin/env python3
"""Run two clean fullRelease builds. Usage: python3 scripts/check-repro.py [ref] (default: HEAD)

Requires Python 3.11+. Uses local Git history, the Android SDK and the normal build dependencies.
Only build/repro-* is written in this checkout. No release key is required.
"""
import hashlib
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "build" / "rhetor"


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def compare(a, b):
    if digest(a) == digest(b):
        print(f"MATCH: {a.name} / {b.name}")
        return True
    print(f"DIFFER: {a.name} / {b.name}")
    with zipfile.ZipFile(a) as left, zipfile.ZipFile(b) as right:
        names = set(left.namelist()) | set(right.namelist())
        changed = []
        for name in sorted(names):
            try:
                if left.read(name) == right.read(name):
                    continue
            except KeyError:
                pass
            changed.append(name)
        if changed:
            print("Changed or missing entries:", len(changed))
            print("\n".join(changed[:30]))
        else:
            print("Entry contents match. Inspect ZIP order, metadata, compression and alignment.")
    return False


def main():
    if len(sys.argv) > 2:
        raise SystemExit(__doc__)
    ref = sys.argv[1] if len(sys.argv) == 2 else "HEAD"
    commit = subprocess.check_output(
        ["git", "rev-parse", "--verify", "--end-of-options", ref + "^{commit}"],
        cwd=ROOT, text=True).strip()
    env = os.environ.copy()
    env.pop("TINYASR_TEST_X86_64", None)
    env.pop("RHETOR_MODEL_DIR", None)
    jdk = Path.home() / ".local/opt/jdk17"
    if (jdk / "bin/java").is_file():
        env["JAVA_HOME"] = str(jdk)
        env["PATH"] = str(jdk / "bin") + os.pathsep + env["PATH"]
    sdk = Path(env.get("ANDROID_HOME") or Path.home() / "Android/Sdk").resolve()
    env["ANDROID_HOME"] = str(sdk)
    bt = sdk / "build-tools/36.0.0"
    for tool in ["java", "rustup", "rustc", "cargo", "bash", "gzip", str(bt / "aapt"), str(bt / "zipalign")]:
        if not shutil.which(tool, path=env["PATH"]):
            raise SystemExit("Missing tool: " + tool)

    (ROOT / "build").mkdir(exist_ok=True)
    out = Path(tempfile.mkdtemp(prefix="repro-", dir=ROOT / "build"))
    print("Commit:", commit, "\nResults:", out, flush=True)
    for tool in ["java", "rustc", "cargo"]:
        subprocess.run([tool, "--version"], env=env, check=True)

    leaked = []

    def build(label):
        apk = out / (label + ".apk")
        log = out / (label + ".log")
        print("Building", label, flush=True)
        with tempfile.TemporaryDirectory(dir=out, prefix=label) as folder, log.open("w") as stream:
            src = Path(folder) / "Rhetor"

            def run(*cmd, cwd=src):
                subprocess.run(cmd, cwd=cwd, env=env, check=True,
                               stdout=stream, stderr=subprocess.STDOUT)

            try:
                run("git", "clone", "--quiet", "--no-checkout", "--no-hardlinks",
                    str(ROOT), str(src), cwd=folder)
                run("git", "checkout", "--quiet", "--detach", commit)
                run("bash", "scripts/build-engine.sh")
                rust_lib = src / "app/src/main/cpp/prebuilt/arm64-v8a/libtinyasr.a"
                print("Rust archive SHA-256:", digest(rust_lib), flush=True)
                if shutil.which("ar", path=env["PATH"]):
                    members = subprocess.check_output(["ar", "t", rust_lib], env=env, text=True)
                    (out / (label + ".members")).write_text(members)
                    print("Rust objects:", [m for m in members.splitlines()
                                            if m.startswith("tinyasr")][:4], flush=True)
                shutil.copyfile(rust_lib, out / (label + ".a"))
                run("bash", "gradlew", ":app:assembleFullRelease", "--no-build-cache",
                    "--no-configuration-cache", "--no-daemon", "--console=plain")
                unsigned = src / "app/build/outputs/apk/full/release/app-full-release-unsigned.apk"
                run(bt / "zipalign", "-P", "16", "-f", "4", unsigned, apk)
                run(sys.executable, "scripts/rhetor-verify.py", bt / "aapt", apk)
            except subprocess.CalledProcessError:
                stream.flush()
                print("\n".join(log.read_text(errors="replace").splitlines()[-35:]))
                raise SystemExit(f"Build failed. See {log}")
        with zipfile.ZipFile(apk) as archive:
            native = archive.read("lib/arm64-v8a/libtinyasr_jni.so")
        print("Native SHA-256:", hashlib.sha256(native).hexdigest())
        if os.fsencode(src) in native or os.fsencode(src.resolve()) in native:
            print("CHECKOUT PATH FOUND:", apk.name)
            leaked.append(label)
        else:
            print("No checkout path detected in native library.")
        print(digest(apk), apk.name, flush=True)
        return apk

    a = build("first")
    b = build("second-clean")
    if digest(a.with_suffix(".a")) == digest(b.with_suffix(".a")):
        print("MATCH: Rust archives")
    else:
        print("DIFFER: Rust archives (before JNI linking)")
    ok = compare(a, b)
    original = OUT / "aligned.apk"
    revision = OUT / "revision"
    if original.is_file() and revision.is_file() and revision.read_text().strip() == commit:
        print("Local release reference:", digest(original))
        ok = compare(a, original) and ok
    else:
        print("Skipped local aligned.apk (missing or different revision).")
    signed = OUT / "Rhetor-1.0.0.apk"
    if commit == "5bd52bc41ce1c99da2ba91e087c0dda0fe31482e" and signed.is_file():
        expected = "d6deee28ad7e2de7b3ad5774c78b730db2b490a6e9b7b71f29af1379051f2b4d"
        if digest(signed) != expected:
            raise SystemExit("Local signed APK differs from the recorded v1.0.0 checksum.")
        if shutil.which("apksigcopier", path=env["PATH"]):
            env["PATH"] = str(bt) + os.pathsep + env["PATH"]
            subprocess.run(["apksigcopier", "compare", "--unsigned", signed, a],
                           check=True, env=env)
            print("Signed release comparison passed.")
        else:
            print("Signed APK checksum matches. Install apksigcopier for signature comparison.")
    else:
        print("Skipped signed v1.0.0 comparison.")
    raise SystemExit(0 if ok and not leaked else 1)


if __name__ == "__main__":
    main()
