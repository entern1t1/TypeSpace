package com.xz1.typespace;
import java.util.*;
/** Local IME state; no editor reads or platform dependencies. */
final class StableInput {
 static final int MAX_QUEUE=96;
 static final int TOOLBAR_DP=32,PREEDIT_DP=18,CANDIDATES_DP=42,PAD_TOP_DP=3,PAD_BOTTOM_DP=5;
 static int dp(int n,float density){return Math.round(n*density);}
 static int bodyHeight(int keyHeight,boolean number,float density){return (number?5:4)*(dp(keyHeight,density)+2*dp(2,density));}
 static int totalHeight(int keyHeight,boolean number,float density){return dp(PAD_TOP_DP,density)+dp(TOOLBAR_DP,density)+dp(PREEDIT_DP,density)+dp(CANDIDATES_DP,density)+bodyHeight(keyHeight,number,density)+dp(PAD_BOTTOM_DP,density);}
 static int rowHeight(int body,int count,int index){return body/count+(index<body%count?1:0);}
 /** Expected caret updates from explicit local commits. Previously sent transitions
  * may be coalesced or delivered after the next key, so don't turn them into
  * external-cursor resets. Never send editing commands in response to a callback. */
 static final class Caret{
  static final class Step{final int a,b,c,d;final long at;Step(int a,int b,int c,int d,long at){this.a=a;this.b=b;this.c=c;this.d=d;this.at=at;}}
  final ArrayDeque<Step> expected=new ArrayDeque<>();int start=-1,end=-1;long unknownUntil=-1;
  void reset(int a,int b){start=a;end=b;expected.clear();unknownUntil=-1;}
  void ownCommit(int length,long now){if(start<0||end<0){unknown(now);return;}long next=(long)Math.min(start,end)+Math.max(0,length);if(next>Integer.MAX_VALUE){unknown(now);return;}record((int)next,(int)next,now);}
  void ownDelete(int units,long now){if(start<0||end<0){unknown(now);return;}int next=start!=end?Math.min(start,end):Math.max(0,start-Math.max(0,units));record(next,next,now);}
  void record(int a,int b,long now){expected.addLast(new Step(start,end,a,b,now));while(expected.size()>16)expected.pollFirst();start=a;end=b;}
  void unknown(long now){unknownUntil=now+500;start=end=-1;}
  boolean external(int oldA,int oldB,int a,int b,long now){
   if(a<0||b<0)return false;
   while(!expected.isEmpty()&&now-expected.peekFirst().at>1800)expected.pollFirst();
   if(a==start&&b==end)return false;
   if(start<0||end<0){start=a;end=b;unknownUntil=-1;return false;}
   // Exact old->new own edits; some hosts coalesce multiple commits.
   for(Step s:expected)if(s.a==oldA&&s.b==oldB&&s.c==a&&s.d==b)return false;
   if(now<=unknownUntil){start=a;end=b;unknownUntil=-1;return false;}
   if(oldA==a&&oldB==b)return false;
   boolean established=expected.isEmpty()||(oldA==start&&oldB==end);start=a;end=b;expected.clear();unknownUntil=-1;return established;
  }
  boolean restartMatches(int a,int b,long now){if(a<0||b<0||start<0||end<0)return true;if(start==a&&end==b)return true;for(Step s:expected)if(now-s.at<=1800&&((s.a==a&&s.b==b)||(s.c==a&&s.d==b)))return true;return false;}
 }
 static final class OrderedKeys{
  private final ArrayDeque<String> list=new ArrayDeque<>();
  int size(){return list.size();}
  boolean isEmpty(){return list.isEmpty();}
  void clear(){list.clear();}
  boolean addLast(String s){if(s==null||size()>=MAX_QUEUE)return false;list.addLast(s);return true;}
  boolean addFirst(String s){if(s==null||size()>=MAX_QUEUE)return false;list.addFirst(s);return true;}
  String removeFirst(){return list.removeFirst();}
 }
 static boolean sameEditor(String oldPackage,int oldField,int oldType,String p,int f,int t){return Objects.equals(oldPackage,p)&&oldField==f&&oldType==t;}
}
