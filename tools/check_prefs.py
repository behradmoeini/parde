#!/usr/bin/env python3
"""The settings classes store their fields as one list and read them back by position.
Checks that every field is read from the position it is written to, and that no position is used twice."""
import glob, re, sys

bad = 0
for path in sorted(glob.glob('common/src/main/java/**/prefs/*Data.java', recursive=True)):
    text = re.sub(r'(?m)^\s*//.*$|\s//[^"\n]*$', '', open(path, encoding='utf-8').read())
    call = max(re.findall(r'mergeData\((.*?)\)\s*\)?;', text, re.S), key=len, default=None)
    if call is None:
        continue
    written = [a.strip() for a in re.split(r',(?![^(]*\))', call)]
    read = {}
    for name, index in re.findall(r'(\w+)\s*=\s*Helpers\.parse\w+\(\s*split,\s*(\d+)', text):
        read.setdefault(int(index), []).append(name)
    for index, names in sorted(read.items()):
        there = written[index] if index < len(written) else 'nothing'
        # Lists and maps are written through a helper; null is a field of an older version
        if len(set(names)) > 1 or (there != 'null' and names[0].lstrip('m').lower() not in there.lower()):
            bad += 1
            print(f'{path.split("/")[-1]}: position {index} is read into {names} but {there} is written there')
print('settings positions:', 'WRONG' if bad else 'ok')
sys.exit(bool(bad))
