package com.xz1.typespace;
/** Policy and Android context-menu IDs. No clipboard data is read or retained. */
final class QuickTools {
 static final String DIGITS="1234567890",PUNCTUATION="@/:-_?!#";
 static final int[] ACTIONS={android.R.id.selectAll,android.R.id.copy,android.R.id.cut,android.R.id.paste,android.R.id.undo,android.R.id.redo};
 static boolean visible(boolean chinese,boolean symbol,boolean clipboard){return !clipboard&&(!chinese||symbol);}
 static boolean showDigits(boolean edit,boolean dedicatedNumberRow,boolean symbol){return !edit||!(dedicatedNumberRow||symbol);}
 static int action(int position){return ACTIONS[position];}
 static boolean validAction(int id){for(int a:ACTIONS)if(a==id)return true;return false;}
}
