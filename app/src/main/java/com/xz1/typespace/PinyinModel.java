package com.xz1.typespace;
import java.util.*;
final class PinyinModel {
 static final class Entry{final String key,word;final int weight,syllables;Entry(String k,String w,int n,int s){key=k;word=w;weight=n;syllables=s;}}
 static final class Choice{final String text;final int consume;final String learnedKey;Choice(String t,int c,String key){text=t;consume=c;learnedKey=key;}}
 interface Lexicon{List<Entry> exact(String key,int limit);List<Entry> prefix(String key,int limit);List<Entry> abbr(String key,int limit);Map<String,Entry> best(List<String> keys);List<Entry> predict(String previous);List<Entry> learned(String key);default List<Entry> custom(String key){return Collections.emptyList();}}
 static String norm(String raw){return raw.toLowerCase(Locale.ROOT).replace("ü","v").replace("'","").replaceAll("[^a-z]","");}
 static int rawConsumed(String raw,int normalized){int n=0,i=0;while(i<raw.length()&&n<normalized){char c=raw.charAt(i++);if(c!='\'')n++;}while(i<raw.length()&&raw.charAt(i)=='\'')i++;return i;}
 static String leftover(String raw,int consumed){return raw.substring(Math.min(raw.length(),rawConsumed(raw,consumed)));}
 static void add(LinkedHashMap<String,Choice> result,String text,int consumed,String key){if(text!=null&&!text.isEmpty()&&!result.containsKey(text)&&result.size()<50)result.put(text,new Choice(text,consumed,key));}
 static List<Choice> candidates(String raw,Lexicon dict,boolean learning){return candidates(raw,dict,learning,false,false,false);}
 static List<Choice> candidates(String raw,Lexicon dict,boolean learning,boolean fuzzy,boolean mixed,boolean custom){String key=norm(raw);int count=key.length();LinkedHashMap<String,Choice> out=new LinkedHashMap<>();if(key.isEmpty())return new ArrayList<>();if(custom)for(Entry e:dict.custom(key))add(out,e.word,count,"");if(learning)for(Entry e:dict.learned(key))add(out,e.word,count,key);
  List<Entry> exact=dict.exact(key,28);int marks=raw.length()-raw.replace("'","").length();if(marks>0){for(Entry e:exact)if(e.syllables>=marks+1)add(out,e.word,count,key);}for(int i=0;i<Math.min(exact.size(),4);i++)add(out,exact.get(i).word,count,key);
  boolean abbreviation=count>=2&&count<=10&&key.matches("[bcdfghjklmnpqrstvwxyz]+");if(abbreviation){for(Entry e:dict.abbr(key,24))add(out,e.word,count,key);}
  if(count>=3&&count<=40&&exact.size()<=3){String composed=compose(key,dict);add(out,composed,count,key);}
  if(mixed){add(out,raw,count,"");for(String e:InputFeatures.english(key))add(out,e,count,"");}
  if(fuzzy&&count<=20){for(String alt:InputFeatures.fuzzy(key))for(Entry e:dict.exact(alt,3))add(out,e.word,count,key);}
  for(Entry e:exact)add(out,e.word,count,key);
  if(!abbreviation&&count>=2&&count<=9&&out.size()<8)for(Entry e:dict.abbr(key,15))add(out,e.word,count,key);
  if(count<=16)for(Entry e:dict.prefix(key,22))add(out,e.word,count,key);
  if(out.size()<5&&count>=2){for(int i=Math.min(16,count-1);i>=1&&out.size()<12;i--){String first=key.substring(0,i);for(Entry e:dict.exact(first,4))add(out,e.word,i,first);}}
  add(out,raw,count,"");return new ArrayList<>(out.values());
 }
 static String compose(String input,Lexicon dict){int length=input.length();String[] best=new String[length+1];double[] scores=new double[length+1];Arrays.fill(scores,Double.NEGATIVE_INFINITY);best[length]="";scores[length]=0;
  for(int i=length-1;i>=0;i--){List<String> keys=new ArrayList<>();for(int j=i+1;j<=Math.min(length,i+30);j++)if(best[j]!=null)keys.add(input.substring(i,j));if(keys.isEmpty())continue;Map<String,Entry> matches=dict.best(keys);for(String k:keys){Entry e=matches.get(k);if(e==null)continue;int j=i+k.length();double score=scores[j]+Math.log1p(Math.max(1,e.weight))*.5+Math.max(1,e.syllables)*3.0-11.5;if(score>scores[i]){scores[i]=score;best[i]=e.word+best[j];}}}return best[0];
 }
 static List<Choice> predictions(String word,Lexicon dict){LinkedHashMap<String,Choice> out=new LinkedHashMap<>();if(word==null||word.isEmpty())return new ArrayList<>();int n=word.length();for(int len=Math.min(2,n);len>=1;len--){String prefix=word.substring(n-len);if(!prefix.matches("[\\u3400-\\u9fff]+"))continue;for(Entry e:dict.predict(prefix)){if(e.word.length()>prefix.length()&&e.word.startsWith(prefix))add(out,e.word.substring(prefix.length()),0,"");}if(out.size()>=6)break;}return new ArrayList<>(out.values());}
}

