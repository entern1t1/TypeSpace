"""Static safeguards for fixed-bound local-preedit IME."""
from pathlib import Path
import re
src=(Path(__file__).resolve().parents[1]/'app/src/main/java/com/xz1/typespace/TypeIme.java').read_text(encoding='utf8')
guards=[
 'COMPOSING_HEIGHT_DP=18,CANDIDATE_HEIGHT_DP=42' in src,
 'addView(composingLabel,-1,dp(COMPOSING_HEIGHT_DP))' in src,
 'composingLabel.setSingleLine(true)' in src,
 'raw.length()>0?View.VISIBLE:View.INVISIBLE' in src,
 'root.addView(candidateArea,-1,dp(COMPOSING_HEIGHT_DP)+dp(CANDIDATE_HEIGHT_DP))' in src,
 'candidateBox.setVisibility(show?View.INVISIBLE:View.VISIBLE)' in src,
 'candidateBox.setVisibility(visible?View.VISIBLE:View.GONE)' not in src,
 'root.addView(keyBody,-1,bodyHeight)' in src,
 'keyBody.addView(expandedScroll,new FrameLayout.LayoutParams(-1,-1))' in src,
 'keyWrap.setVisibility(expanded?View.INVISIBLE:View.VISIBLE)' in src,
 'expandedScroll.setVisibility(expanded?View.VISIBLE:View.GONE)' in src,
 'class FixedRoot extends LinearLayout' in src,
 'MeasureSpec.EXACTLY' in src,
 'setComposingText(' not in src,
 'finishComposingText(' not in src,
 'generation==epoch&&resultEpoch==generation&&choices.contains(choice)' in src,
 'session!=editorSession||generation!=epoch' in src,
 'viewActive=false;editorSession++;clearState()' in src,
 'if(same)return;' in src,
 'StableInput.OrderedKeys queued' in src,
 'drainQueue()' in src,
 'cell.getTag()' in src,
 'down!=v.getTag()' in src,
 'langLabel.setText(clipboard?' in src,
 'displayedChoices=new ArrayList<>(choices)' in src,
 'final int generation=displayEpoch,session=displaySession' in src,
 '正在找词' not in src,
 'else if(fresh)candidateScroll.scrollTo(0,0)' in src
]
assert all(guards),[i for i,x in enumerate(guards) if not x]
print(len(guards),'local-preedit/layout source guards passed')
