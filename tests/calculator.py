"""Smoke test using only example calculations on a disposable emulator."""
from pathlib import Path
import re, subprocess, time
from xml.etree import ElementTree as ET

def adb(*args):
    return subprocess.check_output(['adb',*args])

def nodes():
    time.sleep(.6)
    for _ in range(4):
        try:
            adb('shell','uiautomator','dump','/sdcard/calc.xml')
            tree=ET.fromstring(adb('exec-out','cat','/sdcard/calc.xml'))
            return [n.attrib for n in tree.iter('node')]
        except (ET.ParseError,subprocess.CalledProcessError):
            time.sleep(1)
    raise RuntimeError('UI dump failed')

def rect(label):
    items=nodes()
    item=next((n for n in reversed(items) if label in (n['text'],n['content-desc'])),None)
    assert item,(label,[(n['text'],n['content-desc']) for n in items][:35])
    return list(map(int,re.findall(r'\d+',item['bounds'])))

def tap(label):
    l,t,r,b=rect(label)
    adb('shell','input','tap',str((l+r)//2),str((t+b)//2))

def frame(name):
    time.sleep(1)
    png=adb('exec-out','screencap','-p')
    jpg=subprocess.check_output(['convert','png:-','-resize','432x','-quality','92','jpg:-'],input=png)
    folder=Path('test-screens')
    folder.mkdir(exist_ok=True)
    (folder/(name+'.jpg')).write_bytes(jpg)

assert adb('get-serialno').startswith(b'emulator-')
adb('shell','am','start','-W','-n','com.flux.calc/.MainActivity')
time.sleep(3)
try:
    l,t,r,b=rect('Calculator keypad')
    for expression in ['999999+1=', '48*25=', '144/12=', '36+64=', '128*4=']:
        for key in 'C'+expression:
            i='C_%/789*456-123+_0.='.index(key)
            x=int(l+(i%4+.5)*(r-l)/4)
            y=int(t+(i//4+.5)*(b-t)/5)
            adb('shell','input','tap',str(x),str(y))
            time.sleep(.18)
        if expression=='999999+1=':
            rect('1,000,000')
            frame('millions')
    rect('512')
    tap('History')
    tap('Pin calculation')
    frame('history')
    tap('Pinned')
    rect('Unpin calculation')
    tap('All')
    tap('Calculator')
    tap('Scientific')
    frame('scientific')
    tap('Graph')
    frame('graph')
    tap('Convert')
    frame('convert')
    tap('Ask math')
    tap('Menu')
    tap('Calculator')
    tap('Basic')
    rect('Calculator keypad')
    print('Calculator navigation PASSED')
except Exception:
    frame('blocked')
    print(adb('logcat','-d','-b','crash').decode()[:1800])
    raise
