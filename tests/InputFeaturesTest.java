package com.xz1.typespace;
import java.util.*;
public class InputFeaturesTest {
 static int checks;
 static void ck(boolean ok,String n){if(!ok)throw new AssertionError(n);checks++;}
 public static void main(String[] args)throws Exception{
  ck(InputFeatures.deleteUnits("hi world")==5,"word");
  ck(InputFeatures.deleteUnits("hi world ")==6,"word space");
  ck(InputFeatures.deleteUnits("你好")==1,"CJK no overdelete");
  ck(InputFeatures.deleteUnits("hello😀")==2,"emoji codepoint");
  ck(InputFeatures.deleteUnits("   ")==3,"spaces");
  ck(InputFeatures.deleteUnits("")==0,"empty");
  ck(InputFeatures.deleteUnits("中文abc")==3,"mixed");
  ck(InputFeatures.fuzzy("zongguo").contains("zhongguo"),"fuzzy zh");
  ck(InputFeatures.fuzzy("neng").contains("leng"),"fuzzy n/l");
  ck(InputFeatures.fuzzy("shang").contains("shan"),"fuzzy n/ng");
  ck(InputFeatures.fuzzy("zzzzz").size()<=12,"bounded variants");
  ck(InputFeatures.english("mus").contains("music"),"English common prefix");
  ck(InputFeatures.english("m").isEmpty(),"short English prefix");
  ck(InputFeatures.longSymbol('a').equals("@"),"symbol");
  OfflineTest.Lex l=new OfflineTest.Lex(args[0]);
  ck(PinyinModel.candidates("nihao",l,false,true,true,true).get(0).text.equals("你好"),"exact before fuzzy/English");
  ck(OfflineTest.has(PinyinModel.candidates("zongguo",l,false,true,false,true),"中国"),"fuzzy Chinese real dictionary");
  ck(OfflineTest.has(PinyinModel.candidates("mus",l,false,false,true,true),"music"),"English real prefix");
  ck(OfflineTest.has(PinyinModel.candidates("hello",l,false,false,true,true),"hello"),"literal English");
  System.out.println(checks+" new gesture/candidate checks passed");
  String[] cases={"nihao","zhongguo","xuexiao","woxiangchifan","zgr","niha","mus","hello","zongguo"};
  for(int run=0;run<2;run++){
   ArrayList<Long> times=new ArrayList<>();
   for(int j=0;j<5;j++)for(String key:cases){long n=System.nanoTime();PinyinModel.candidates(key,l,false,run==1,run==1,true);times.add(System.nanoTime()-n);}
   Collections.sort(times);System.out.printf(Locale.ROOT,"%s host lexicon benchmark median %.2f ms, p95 %.2f ms, n=%d%n",run==0?"legacy settings":"fuzzy+mixed",times.get(times.size()/2)/1e6,times.get((int)(times.size()*.95))/1e6,times.size());
  }
 }
}
