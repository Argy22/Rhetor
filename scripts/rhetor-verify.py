#!/usr/bin/env python3
"""Check binary Android package metadata using the Android SDK build tools."""
import pathlib, subprocess, re, sys, zipfile
def require(ok, msg):
    if not ok: raise SystemExit(msg)
def check(badging,permissions,apk):
    require("package: name='io.github.argy22.rhetor' versionCode='19' versionName='1.0.0'" in badging, 'Unexpected application identity')
    require("application-label:'Rhetor'" in badging,'Unexpected label')
    require('application-debuggable' not in badging and 'application-testOnly' not in badging, 'Test APK')
    require("application-label-el:'Ρήτωρ'" in badging, 'Greek app label missing')
    allowed={'android.permission.'+p for p in ['RECORD_AUDIO','POST_NOTIFICATIONS','FOREGROUND_SERVICE','FOREGROUND_SERVICE_MICROPHONE','WAKE_LOCK']}
    allowed.add('io.github.argy22.rhetor.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION')
    names=set()
    for line in permissions.splitlines():
        if line.strip().startswith('uses-permission'):
            m=re.search(r"name='([^']+)'",line)
            require(m, 'Unknown permission format: '+line)
            names.add(m.group(1))
    require('android.permission.RECORD_AUDIO' in names,'Missing microphone permission')
    require(not names-allowed,'Unexpected permissions: '+str(sorted(names-allowed)))
    with zipfile.ZipFile(apk) as z:
        files=z.namelist()
        require(z.testzip() is None and len(files)==len(set(files)), 'Invalid archive')
        require({f for f in files if f.startswith('assets/models/') and not f.endswith('/')} ==
                {'assets/models/'+s for s in ['el.tzf','en-ru-uk.tzf','tinylid.bin','silero_vad.onnx']},'Check bundled assets')
        require('lib/arm64-v8a/libtinyasr_jni.so' in files, 'Missing arm64 engine')
        require(not any(f.lower().endswith(('.keystore','.jks','.p12','.pem')) for f in files),'Unexpected key file')
    print('APK permission check passed:',sorted(names))
if __name__=='__main__':
    tool,apk=sys.argv[1:]
    def dump(kind): return subprocess.check_output([tool,'dump',kind,apk],text=True)
    check(dump('badging'),dump('permissions'),apk)
