package com.xz1.typespace;
public final class StableInputTest{
 static int checks;static void ck(boolean b,String n){if(!b)throw new AssertionError(n);checks++;}
 public static void main(String[] args){
  for(float density:new float[]{1,1.5f,2,2.625f,3})for(int size:new int[]{42,48,55})for(boolean number:new boolean[]{false,true}){
   int body=StableInput.bodyHeight(size,number,density),total=StableInput.totalHeight(size,number,density);
   for(int rows:new int[]{4,5}){int sum=0;for(int i=0;i<rows;i++)sum+=StableInput.rowHeight(body,rows,i);ck(sum==body,"mode rows fit same body");}
   ck(total==StableInput.dp(3,density)+StableInput.dp(32,density)+StableInput.dp(18,density)+StableInput.dp(42,density)+body+StableInput.dp(5,density),"fixed total");
  }
  StableInput.Caret c=new StableInput.Caret();c.reset(0,0);c.ownCommit(2,100);c.ownCommit(2,110);
  ck(!c.external(0,0,2,2,120),"late first commit does not clear new raw");ck(!c.external(2,2,4,4,130),"latest commit");ck(c.restartMatches(2,2,140),"restart understands pending old selection");ck(c.external(4,4,1,1,150),"intentional caret change recognized");
  c.reset(3,7);c.ownCommit(2,200);ck(!c.external(3,7,5,5,210),"replace selected text");c.ownDelete(2,240);ck(!c.external(5,5,3,3,250),"delete Unicode code unit count");
  c.unknown(300);ck(!c.external(3,3,2,2,310),"explicit cursor movement");ck(c.external(2,2,0,0,320),"later external touch");
  c.reset(10,10);c.ownCommit(2,400);ck(!c.external(0,0,10,10,410),"stale focus callback does not erase raw");
  c.reset(0,0);c.ownCommit(2,500);c.ownCommit(3,510);ck(!c.external(0,0,5,5,520),"coalesced commit");ck(!c.external(0,0,2,2,530),"out of order callback");
  ck(StableInput.sameEditor("app",1,1,"app",1,1),"same restart");ck(!StableInput.sameEditor("app",1,1,"app",2,1),"different field");ck(!StableInput.sameEditor("app",1,1,"app",1,129),"password change");ck(!StableInput.sameEditor("app",1,1,"other",1,1),"different package");
  StableInput.OrderedKeys queue=new StableInput.OrderedKeys();String[] fast={"L:z","L:a","L:i","L:j","L:i","L:a","L:n","SPACE","DEL","P:，","ENTER"};
  for(String key:fast)ck(queue.addLast(key),"accept rapid key");for(String key:fast)ck(queue.removeFirst().equals(key),"FIFO including space/delete/punctuation/enter");ck(queue.isEmpty(),"all pending keys processed");
  ck(queue.addLast("L:a")&&queue.addFirst("P:，"),"deferred punctuation first");ck(queue.removeFirst().equals("P:，")&&queue.removeFirst().equals("L:a"),"punct order");
  for(int i=0;i<StableInput.MAX_QUEUE;i++)ck(queue.addLast("L:a"),"bounded queue");ck(!queue.addLast("L:b"),"capacity refusal explicit");queue.clear();ck(queue.isEmpty(),"new session invalidates queue");
  System.out.println(checks+" fixed geometry/caret/ordered key checks passed");
 }
}
