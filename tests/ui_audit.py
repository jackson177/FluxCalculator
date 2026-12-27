"""Static guardrails for the shared vector icon library and graph controls."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/com/flux/calc'
draw=root/'app/src/main/res/drawable'
ns='{http://schemas.android.com/apk/res/android}'
java='\n'.join(p.read_text() for p in src.glob('*.java'))
# Arrow glyphs should not be used anywhere in UI source; mathematical ^ remains valid.
assert not re.search(r'[⌃⌄›‹→←↑↓↔↕⇅▾▴▸◂⇄⟷▼▲]',java)
icons=set(re.findall(r'R\.drawable\.(ic_[a-z_]+|nav_[a-z_]+)',java))
for name in sorted(icons):
    vector=ET.parse(draw/(name+'.xml')).getroot()
    assert vector.tag=='vector',name
    # Header artwork is a 120-unit crop of the original launcher vector.
    expected=120 if name in ('ic_header_themed','ic_header_unthemed') else 24
    assert float(vector.attrib[ns+'viewportWidth'])==expected and float(vector.attrib[ns+'viewportHeight'])==expected,name
    assert any(x.attrib.get(ns+'pathData') for x in vector.iter('path')),name
assert 'Ui.Chip[][] actions={{addCurve,toggles[0]},{toggles[1],reset}}' in java
assert 'Ui.pillRipple' in java
assert (draw/'nav_history_outline.xml').read_bytes()!=(draw/'nav_history_filled.xml').read_bytes()
print(f'UI source audit passed: {len(icons)} vector resource references, no text-glyph arrows, graph pill grouping, distinct History states.')
# Only the shared DeviceFont resolver can derive the system bold face.
screens='\n'.join(p.read_text() for p in src.glob('*.java') if p.name!='DeviceFont.java')
assert not re.search(r'Typeface\.create\(|systemTypeface\(|fontFamily\s*=',screens)
font=(src/'DeviceFont.java').read_text()
assert 'Typeface.DEFAULT' in font and 'Typeface.createFromFile' in font
for name in ('KeypadView','GraphView','SegmentView','NavView'):
    assert 'DeviceFont.paint(' in (src/(name+'.java')).read_text(),name
for name in ('ExpressionEdit','MainActivity','ScannerActivity'):
    assert 'DeviceFont.apply(' in (src/(name+'.java')).read_text(),name
print('Typography source audit passed: single system-default or optionally imported font, shared font resolver.')

assert (draw/'nav_menu_outline.xml').read_bytes() != (draw/'nav_menu_filled.xml').read_bytes()
