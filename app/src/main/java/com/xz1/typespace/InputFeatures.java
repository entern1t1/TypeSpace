package com.xz1.typespace;
import java.util.*;
/** Small, deterministic gesture and candidate helpers. No network or large data. */
final class InputFeatures {
 static int deleteUnits(String before){
  if(before==null||before.isEmpty())return 0;
  int i=before.length();
  while(i>0&&Character.isWhitespace(before.codePointBefore(i)))i-=Character.charCount(before.codePointBefore(i));
  if(i==0)return before.length();
  int c=before.codePointBefore(i);
  if(Character.UnicodeScript.of(c)==Character.UnicodeScript.HAN){i-=Character.charCount(c);return before.length()-i;}
  if(Character.isLetterOrDigit(c)||c=='_'){while(i>0){int k=before.codePointBefore(i);if(Character.UnicodeScript.of(k)==Character.UnicodeScript.HAN||!Character.isLetterOrDigit(k)&&k!='_')break;i-=Character.charCount(k);}}
  else i-=Character.charCount(c);
  return before.length()-i;
 }
 static List<String> fuzzy(String key){
  LinkedHashSet<String> out=new LinkedHashSet<>();
  String[][] pairs={{"zh","z"},{"ch","c"},{"sh","s"},{"n","l"},{"f","h"},{"ang","an"},{"eng","en"},{"ing","in"}};
  for(String[] pair:pairs){for(int d=0;d<2;d++){String from=pair[d],to=pair[1-d];for(int i=0;i<=key.length()-from.length();i++){if(!key.startsWith(from,i))continue;boolean onset=from.length()<=2&&(from.charAt(0)=='z'||from.charAt(0)=='c'||from.charAt(0)=='s'||from.equals("n")||from.equals("l")||from.equals("f")||from.equals("h"));if(onset&&i>0&&"aeioungv".indexOf(key.charAt(i-1))<0)continue;if(onset&&from.length()==1&&i+1<key.length()&&key.charAt(i+1)=='h'&&"zcs".indexOf(from.charAt(0))>=0)continue;String v=key.substring(0,i)+to+key.substring(i+from.length());if(!v.equals(key))out.add(v);if(out.size()>=12)return new ArrayList<>(out);}}}
  return new ArrayList<>(out);
 }
 static final String[] ENGLISH=("hello help thanks thank good great morning night welcome sorry please yes no okay music song album artist player reading read book library school study work today tomorrow yesterday message friend love time home file download upload open close settings data privacy keyboard android github cloud hello world world internet phone computer english china kazakhstan search start stop play pause next previous beautiful new old test offline online apple google windows python java linux spotify sony audio sound text password account").split(" ");
 static List<String> english(String prefix){ArrayList<String> found=new ArrayList<>();if(prefix.length()<2||prefix.length()>18)return found;for(String s:ENGLISH)if(!s.equals(prefix)&&s.startsWith(prefix)&&!found.contains(s)){found.add(s);if(found.size()==5)break;}return found;}
 static String longSymbol(char c){switch(c){case 'a':return "@";case 's':return "#";case 'd':return "$";case 'f':return "%";case 'g':return "&";case 'h':return "*";case 'j':return "-";case 'k':return "+";case 'l':return "=";case 'z':return "（";case 'x':return "）";case 'c':return "?";case 'v':return "!";case 'b':return ":";case 'n':return ";";case 'm':return "/";default:return "";}}
}
