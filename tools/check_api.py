"""Comprueba que la APK compilada solo use funciones de Android disponibles en la versión mínima."""
import glob, os, re, subprocess, xml.etree.ElementTree as ET
SDK = os.environ.get("ANDROID_HOME", os.path.expanduser("~/Library/Android/sdk"))
os.chdir(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MIN = int(re.search(r'minSdkVersion="(\d+)"', open("AndroidManifest.xml").read())[1])
api = {}
for c in ET.parse(SDK + "/platforms/android-34/data/api-versions.xml").getroot().iter("class"):
    since = int(c.get("since", 1))
    api[c.get("name")] = (since, [(e.get("name"), int(e.get("since", since))) for e in c if e.tag in ("extends", "implements")],
                          {e.get("name"): int(e.get("since", since)) for e in c if e.tag in ("method", "field")})
def since(cls, member):
    if cls not in api: return None
    s, parents, members = api[cls]
    found = [max(s, members[member])] if member in members else []
    for p, ps in parents:
        r = since(p, member)
        if r: found.append(max(s, ps, r))
    return min(found) if found else None
dump = subprocess.run([SDK + "/build-tools/36.1.0/dexdump", "-d", "build/apk/classes.dex"], capture_output=True, text=True).stdout
refs = set(re.findall(r"L((?:android|java|javax|dalvik)/[\w/$]+);\.([\w<>$]+):(\S+)", dump))
# Llamadas que el código solo hace tras comprobar la versión de Android.
GUARDED = {"android/widget/RemoteViews.setColorInt", "android/appwidget/AppWidgetManager.isRequestPinAppWidgetSupported",
           "android/appwidget/AppWidgetManager.requestPinAppWidget"}
bad, unknown = [], []
for cls, name, sig in sorted(refs):
    s = since(cls, name + sig if sig[0] == "(" else name)
    if s is None: unknown.append(f"{cls}.{name}{sig}")
    elif s > MIN and f"{cls}.{name}" not in GUARDED: bad.append(f"{cls}.{name} (Android API {s})")
for c in sorted(set(re.findall(r"L((?:android|java|javax)/[\w/$]+);", dump))):
    if c in api and api[c][0] > MIN: bad.append(f"clase {c} (API {api[c][0]})")
print(f"{len(refs)} funciones revisadas, mínimo API {MIN}; posteriores: {bad or 'ninguna'}; sin datos: {unknown or 'ninguna'}")
