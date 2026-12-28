package com.shumtugle.calasal;
/** A thumb that never brakes and corrects badly: the lessons on foot, the puppy, the landing. */
public final class Clumsy {
 public static void main(String[] a)throws Exception{ Place pl=new Place(); pl.moves=Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin"))); pl.build(); 
 for(int run=0;run<16;run++){ World w=new World(); w.screen(1096,2560); w.shore=pl; w.tale.pup=pl.pup; w.folk=pl.folk; w.brum=pl.brum; w.tale.begin(); float dt=1/60f; java.util.Random r=new java.util.Random(run);
  while(w.tale.step<Prologue.GO){ w.update(dt); if(r.nextInt(50)==0){w.tale.touch();} }
  StringBuilder says=new StringBuilder(); String last=null;
  float t=0; 
  // the lessons on foot: hold, turn, flick, the bench
  if(run<4){ boolean hop=false; for(;t<40&&!hop;t+=dt){ String h=w.tale.hint(); if(h!=null&&!h.equals(last)) says.append(String.format("%s@%.0f ",h.substring(6),t)); last=h; float[] o=new float[3]; int k=w.tale.goal(o);
    if("coach.jump".equals(h)){ w.lift(); if((int)(t*60)%80==0) w.jump(); }
    else if(k==15){ float dx=o[0]-w.x,dz=o[2]-w.z,d=(float)Math.hypot(dx,dz),to=(float)Math.IEEEremainder(Math.atan2(dx,-dz)-w.yaw,2*Math.PI); if(!w.down)w.press(500,1500); w.yaw+=Math.max(-.08f,Math.min(.08f,to)); if(d<2.6f+run*.4f&&w.feet.state==Foot.GROUND&&w.y<Land.WALK+.3f&&Math.abs(to)<.5f) w.jump(); if(w.feet.state==Foot.AIR||w.y>Land.WALK+.4f) w.lift(); }
    else if("coach.where".equals(h)||"coach.vets".equals(h)) hop=true;
    else { if(!w.down)w.press(500,1500); w.move(500+(t>1&&t<1.7f?-110:0),1500); } w.update(dt); }
    System.out.printf("on foot %d: %sat %.1f %.2f %.1f%n",run,says,w.x,w.y,w.z); }
  w.landing(); w.onFoot(false); w.update(dt); float in=-1; t=0; float off=0,near=99; last=null; says.setLength(0); w.press(500,1500);
  for(;t<200&&w.tale.step==Prologue.GO;t+=dt){ float dx=w.tale.pup.x-w.x,dz=w.tale.pup.z-w.z,d=(float)Math.hypot(dx,dz); if(in<0&&d<40)in=t; near=Math.min(near,d); String h=w.tale.hint(); if(h!=null&&!h.equals(last)) says.append(String.format("%s@%.0f ",h.substring(6),t)); last=h;
   // a thumb that corrects now and then, and badly; every other one lets it be altogether when close; it never brakes
   if((int)(t*60)%45==0){ float e=(float)Math.IEEEremainder(Math.atan2(dx,-dz)-w.yaw,2*Math.PI)+(r.nextFloat()-.5f)*.9f; off=run%2==1&&d<40?0:Math.max(-1,Math.min(1,e*1.3f))*300; if(run%4==3&&d<30)w.lift(); else if(!w.down) w.press(500,1500);} if(w.down) w.move(w.downX+off,1500); w.update(dt); }
  float took=t; for(t=0;t<200&&!(w.tale.moored()&&Math.abs(w.speed)<7);t+=dt){ float dx=Land.MOOR_X-w.x,dz=Land.MOOR_Z-w.z,d=(float)Math.hypot(dx,dz); if(!w.down)w.press(500,1500); if((int)(t*60)%45==0){ float e=(float)Math.IEEEremainder(Math.atan2(dx,-dz)-w.yaw,2*Math.PI)+(r.nextFloat()-.5f)*.9f; off=Math.max(-1,Math.min(1,e*1.3f))*300;} w.move(w.downX+off,1500); String h=w.tale.hint(); if(h!=null&&!h.equals(last)) says.append(String.format("%s@%.0f ",h.substring(6),t)); last=h; w.update(dt); }
  System.out.printf("ride %d: near after %.0f s, taken after %.1f more, nearest %.1f, step %d; to the landing %.0f s; %s%n",run,in,took-in,near,w.tale.step,t,says); } } }
