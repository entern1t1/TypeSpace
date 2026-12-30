package com.xz1.typespace;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import java.io.*;
final class LocalStoreTest {
 static int checks=0;
 static void ok(boolean value){if(!value)throw new AssertionError("test "+checks);checks++;}
 public static void main(String[] args)throws Exception{
  ok(LocalStore.phraseCode("  Nǐ  ").isEmpty());
  ok(LocalStore.phraseCode("N'HAO").equals("nhao"));
  ok(LocalStore.phraseCode("lü").equals("lv"));
  ok(LocalStore.phraseCode("ab12").isEmpty());
  ok(LocalStore.validText("你好",120));ok(!LocalStore.validText("  ",120));ok(!LocalStore.validText("a\0b",120));ok(!LocalStore.validText("123",2));
  ok(LocalStore.validLearned("nihao|你好",1));ok(!LocalStore.validLearned("nihao|hello",1));ok(!LocalStore.validLearned("nihao|你好",10001));ok(!LocalStore.validLearned("123|你好",1));
  ok(LocalStore.allowedInt("theme",2));ok(!LocalStore.allowedInt("oneHanded",3));ok(LocalStore.allowedInt("height",55));ok(!LocalStore.allowedInt("height",99));
  ok(LocalStore.clipboardAllowed(InputType.TYPE_CLASS_TEXT,0));
  ok(!LocalStore.clipboardAllowed(InputType.TYPE_CLASS_TEXT,EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING));
  ok(!LocalStore.clipboardAllowed(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD,0));
  ok(!LocalStore.clipboardAllowed(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,0));
  ok(!LocalStore.clipboardAllowed(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,0));
  ok(!LocalStore.clipboardAllowed(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD,0));
  ok(!LocalStore.clipboardAllowed(InputType.TYPE_NULL,0));
  ok(LocalStore.boundedRead(new ByteArrayInputStream(new byte[128])).length==128);
  try{LocalStore.boundedRead(new ByteArrayInputStream(new byte[LocalStore.MAX_BACKUP+1]));throw new AssertionError("too large");}catch(IOException expected){checks++;}
  System.out.println("LocalStore "+checks+" validation/privacy/size checks passed.");
 }
}
