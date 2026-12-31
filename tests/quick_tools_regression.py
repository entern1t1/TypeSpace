"""Source guards for the fixed-height, no clipboard monitor quick toolbar."""
from pathlib import Path
p=Path(__file__).resolve().parents[1]/'app/src/main/java/com/xz1/typespace'
ime=(p/'TypeIme.java').read_text(encoding='utf8')
q=(p/'QuickTools.java').read_text(encoding='utf8')
local=(p/'LocalStore.java').read_text(encoding='utf8')
block=ime[ime.index(' void quickEdit('):ime.index(' LinearLayout keyRow(')]
checks=[
'root.addView(candidateArea,-1,dp(COMPOSING_HEIGHT_DP)+dp(CANDIDATE_HEIGHT_DP))' in ime,
'candidateArea.addView(candidateBox,new FrameLayout.LayoutParams(-1,-1))' in ime,
'candidateArea.addView(quickTools,new FrameLayout.LayoutParams(-1,-1))' in ime,
'StableInput.rowHeight(total,2,0)' in ime and 'StableInput.rowHeight(total,2,1)' in ime,
'candidateBox.setVisibility(show?View.INVISIBLE:View.VISIBLE)' in ime,
'quickTools.setVisibility(show?View.VISIBLE:View.INVISIBLE)' in ime,
'quickEditing.setVisibility(edit?View.VISIBLE:View.INVISIBLE)' in ime,
'quickPrivateSymbols.setVisibility(edit?View.INVISIBLE:View.VISIBLE)' in ime,
'!sensitive&&LocalStore.clipboardAllowed(editor)' in ime,
'editor.imeOptions==info.imeOptions' in ime,
'IME_FLAG_NO_PERSONALIZED_LEARNING' in local,
'TYPE_TEXT_VARIATION_PASSWORD' in local and 'TYPE_NUMBER_VARIATION_PASSWORD' in local,
'!quickEditingAllowed()||!QuickTools.validAction(action)||raw.length()!=0' in block,
'caret.unknown(SystemClock.uptimeMillis())' in block,
'ic.performContextMenuAction(action)' in block,
'captureClipboard' not in block and 'getPrimaryClip' not in block and 'getSelectedText' not in block and 'commitHost' not in block,
'android.R.id.selectAll' in q and 'android.R.id.copy' in q and 'android.R.id.cut' in q and 'android.R.id.paste' in q,
'android.R.id.undo' in q and 'android.R.id.redo' in q,
'if(code.startsWith("EDIT:"))' in ime,
'if(pendingSpace>=0){queue(code);return;}' in ime,
'!clipboard&&(!chinese||symbol)' in q,
'!edit||!(dedicatedNumberRow||symbol)' in q,
'float glyphSize=hinted?18f:count>2?13f:count>1?16f:20f' in ime,
'k.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,glyphSize)' in ime,
'if(hinted)k.setMaxLines(2);else{k.setSingleLine(true)' in ime,
'v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,size);v.setSingleLine(true)' in ime,
' t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,12)' in ime or 't.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,12);t.setSingleLine(true)' in ime
]
assert all(checks),[i+1 for i,v in enumerate(checks) if not v]
print(len(checks),'quick toolbar source/privacy integration guards passed')
