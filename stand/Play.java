package com.shumtugle.calasal;
/** Plays the prologue through by itself, twelve times: watched or skipped, by the machine or swimming. */
public final class Play { static World w; static void drive(float tx,float tz,boolean soft){ float dx=tx-w.x,dz=tz-w.z,to=(float)Math.atan2(dx,-dz),e=(float)Math.IEEEremainder(to-w.yaw,2*Math.PI); float d=(float)Math.hypot(dx,dz); if(!w.down)w.press(500,500); float back= soft&&d<22&&w.speed>4f?260:0; w.move(w.downX+Math.max(-1,Math.min(1,e*1.6f))*372f, w.downY+back); }
 public static void main(String[] a){ Place pl=new Place(); pl.build(); int won=0; for(int run=0;run<12;run++){ w=new World(); w.screen(1096,2560); w.shore=pl; w.tale.pup=pl.pup; w.tale.begin(); java.util.Random r=new java.util.Random(run); float dt=1/60f; float t=0,tGo=0,tHave=0; String hints=""; String last=null;
  // skipping or watching
  while(w.tale.step<Prologue.CALL&&t<60){ w.update(dt); t+=dt; if(run%3==1&&r.nextInt(200)==0) w.press(400,900); }
  float tCall=t; while(w.tale.step==Prologue.CALL&&t<200){ w.update(dt); t+=dt; if(r.nextInt(90)==0) {w.press(400,900);w.release();} }
  tGo=t; boolean swimmer=run%4==3;
  while(w.tale.step==Prologue.GO&&t<900){ if(w.foot&&!swimmer){ float dx=w.leftX-w.x,dz=w.leftZ-w.z; if(Math.hypot(dx,dz)<3.5) w.onFoot(false); else drive(w.leftX,w.leftZ,false);} else if(w.z>-36&&Math.abs(w.x)>1.5&&w.z<-8) drive(0,w.z-6,false); else if(w.z>-60) drive(0,-64,false); else drive(w.tale.pup.x,w.tale.pup.z,true); w.update(dt); t+=dt; if(swimmer&&run==99&&(int)(t*60)%600==0&&t<200)System.out.printf("  t %.0f at %.1f %.2f %.1f yaw %.2f v %.1f st %d down %b turning %b pup %.0f %.0f%n",t,w.x,w.y,w.z,w.yaw,w.speed,w.feet.state,w.down,w.feet.turning,w.tale.pup.x,w.tale.pup.z); String h=w.tale.hint(); if(h!=null&&!h.equals(last)){hints+=h.substring(5)+" ";} last=h; if(Float.isNaN(w.x+w.eyeX+w.tale.pup.x)){System.out.println("NaN");return;} }
  tHave=t; int leg=0; while(w.tale.step==Prologue.BACK&&t<1500){ if(leg==0){ drive(0,-78,false); if(Math.hypot(w.x,w.z+78)<9) leg=1; } else if(w.z<-14){ if(Math.abs(w.x)>3.2&&w.z>-64) leg=0; drive(0,w.z+14,false);} else w.release(); w.update(dt); t+=dt; }
  int st=w.tale.step; while(w.tale.step==Prologue.ASHORE&&t<1700){ w.update(dt); t+=dt; if(r.nextInt(100)==0){w.press(400,900);w.release();} }
  // the puppy follows for a while
  float far=0; if(!w.foot) w.onFoot(true); for(int i=0;i<60*60;i++){ if(i%60==0){ if(r.nextInt(3)==0)w.release(); else {w.press(500,500);w.move(500+(r.nextFloat()-.5f)*400,500);} } w.update(dt); if(i>600) far=Math.max(far,(float)Math.hypot(w.x-w.tale.pup.x,w.z-w.tale.pup.z)); }
  if(w.tale.step==Prologue.OVER)won++; System.out.printf("run %d: film %.0f s, card %.0f s, to the puppy %.0f s%s, back %.0f s, end step %d; at %.0f %.0f; puppy at most %.0f m off, y %.2f; hints: %s%n",run,tCall,tGo-tCall,tHave-tGo,swimmer?" swimming":"",t-tHave,w.tale.step,w.x,w.z,far,w.tale.pup.y,hints); }
  System.out.println(won+"/12"); } }
