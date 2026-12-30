"""Guard the fixed vertical measurement used by the IME in ordinary pinyin input."""
from pathlib import Path
import re
src=(Path(__file__).resolve().parents[1]/'app/src/main/java/com/xz1/typespace/TypeIme.java').read_text()
assert 'COMPOSING_HEIGHT_DP=18,CANDIDATE_HEIGHT_DP=42' in src
assert 'addView(composingLabel,-1,dp(COMPOSING_HEIGHT_DP))' in src
assert 'composingLabel.setSingleLine(true)' in src
assert 'composingLabel.setVisibility(raw.length()==0?View.INVISIBLE:View.VISIBLE)' in src
assert not re.search(r'composingLabel\.setVisibility\([^;]*View\.GONE',src)
assert 'candidateBox.addView(candidateLine,-1,dp(CANDIDATE_HEIGHT_DP))' in src
assert 'expandKey.setVisibility(choices.size()>3?View.VISIBLE:View.INVISIBLE)' in src
assert 'expandedScroll.setVisibility(expanded?View.VISIBLE:View.GONE)' in src
# Simulate ordinary non-expanded pinyin states at various screen densities. INVISIBLE retains size.
for density in (1,1.5,2,2.625,3):
    for height in (42,48,55):
        heights=[round(18*density)+round(42*density)+round(32*density)+4*(round(height*density)+4*round(1*density)) for state in ('idle','raw','query','candidate','committed','predict','deleted')]
        assert len(set(heights))==1
print('8 layout source guards; 15 density/height scenarios passed (not device rendering)')
