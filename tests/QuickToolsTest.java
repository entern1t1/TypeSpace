package com.xz1.typespace;
public final class QuickToolsTest {
 static int n;static void ck(boolean b,String label){if(!b)throw new AssertionError(label);n++;}
 public static void main(String[] args){
  for(boolean zh:new boolean[]{false,true})for(boolean sym:new boolean[]{false,true})for(boolean clip:new boolean[]{false,true})ck(QuickTools.visible(zh,sym,clip)==(!clip&&(!zh||sym)),"candidate/quick modes");
  for(boolean edit:new boolean[]{false,true})for(boolean num:new boolean[]{false,true})for(boolean sym:new boolean[]{false,true})ck(QuickTools.showDigits(edit,num,sym)==(!edit||!(num||sym)),"restricted or non-duplicated numbers");
  for(int i=0;i<6;i++)ck(QuickTools.validAction(QuickTools.action(i)),"allow-listed native action");
  ck(!QuickTools.validAction(-1)&&!QuickTools.validAction(0),"no arbitrary native action");
  ck(QuickTools.DIGITS.equals("1234567890"),"direct digits");
  ck(QuickTools.PUNCTUATION.length()==8,"compact punctuation");
  for(float d:new float[]{1f,1.5f,2f,2.625f,3f}){int total=StableInput.dp(18,d)+StableInput.dp(42,d);ck(StableInput.rowHeight(total,2,0)+StableInput.rowHeight(total,2,1)==total,"both quick rows occupy original pixels");}
  System.out.println(n+" quick-mode / native action / layout checks passed");
 }
}
