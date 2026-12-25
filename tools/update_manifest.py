"""The file the app reads to find a new version: update_manifest.py <owner/repo> <code> <name> <notes as JSON list>"""
import json
import sys

repo, code, name, notes = sys.argv[1:]
url = f"https://github.com/{repo}/releases/download/v{name}/Parde_{name}_%s.apk"
package = {"downloadUrl": url % "universal", "downloadUrlList": [url % "universal"]}
for abi in ("armeabi-v7a", "arm64-v8a", "x86"):
    package["downloadUrlList_" + abi] = [url % abi]
print(json.dumps({"package": package, name: {"versionCode": int(code), "changelog": json.loads(notes)}}, ensure_ascii=False, indent=2))
