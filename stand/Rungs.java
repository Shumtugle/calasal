package com.shumtugle.calasal;
/** Ladders: every one run at, stood by, touched, taken out of the air, left by a leap and by letting go. */
public final class Rungs { static World w; static Place pl; static float dt=1/60f;
 static void fresh(float x,float z,float yaw){ w=new World(); w.screen(1096,2560); w.shore=pl; w.mood(1); w.tale.home=true; w.folk=pl.folk; w.brum=pl.brum; w.tale.pup=pl.pup; w.landing(); w.x=x; w.z=z; w.put(x,z,yaw); }
 static float yaw(float[] l){ return (float)Math.atan2(l[4],-l[5]); }
 static String st(){ return w.feet.state==0?"ground":w.feet.state==1?"air":w.feet.state==2?"swim":"climb"; }
 static int river,quay; static void out(float[] l){ river++; fresh(l[0]-l[4]*4,l[1]-l[5]*4,yaw(l)); w.y=Ways.water(w.x,w.z); w.feet.place(); String was=st(); w.press(500,500); boolean on=false; int i=0; for(;i<900;i++){ w.update(dt); if(w.feet.state==3) on=true; if(on&&w.feet.state==0) break; } if(on&&w.feet.state==0&&w.y>l[3]-0.8f) quay++; else System.out.printf("river %.1f %.1f: from %s to %s at %.1f %.1f %.1f of %.1f%n",l[0],l[1],was,st(),w.x,w.y,w.z,l[3]); }
 public static void main(String[] a) throws Exception { pl=new Place(); pl.moves=Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin"))); pl.build(); int n=0,run=0,stand=0,led=0,air=0,leap=0,drop=0,top=0;
  for(float[] l:Solid.LADDERS){ if(l[2]<0) continue; float y=yaw(l); float fx=l[0]-l[4]*3,fz=l[1]-l[5]*3; if(fz>41&&(Ways.open(fx,fz)<1.5f||Ways.open(l[0],l[1])<0f)) continue; if(Ways.river(l[0],l[1])<9f){ out(l); continue; } n++;
   fresh(fx,fz,y); w.press(500,500); for(int i=0;i<90&&w.feet.state!=3;i++) w.update(dt); boolean ok=w.feet.state==3; if(ok)run++; else System.out.printf("not run up %.1f %.1f at %.1f %.1f %s%n",l[0],l[1],w.x,w.z,st()); w.release();
   if(ok){ int i=0; for(;i<900&&w.feet.state==3;i++) w.update(dt); if(w.y>l[3]-0.6&&Solid.roofAt(w.x,w.z,w.y)>=0)top++; else System.out.printf("top %.1f %.1f: at %.1f %.1f %.1f of %.1f %s%n",l[0],l[1],w.x,w.y,w.z,l[3],st()); }
   fresh(l[0]-l[4]*0.9f,l[1]-l[5]*0.9f,y+2); for(int i=0;i<60;i++) w.update(dt); if(w.feet.state==3)stand++; else System.out.printf("not by standing %.1f %.1f%n",l[0],l[1]);
   fresh(l[0]-l[4]*2.6f-l[5]*1.5f,l[1]-l[5]*2.6f+l[4]*1.5f,y+2.5f); w.feet.lead(l); for(int i=0;i<300&&w.feet.state!=3;i++) w.update(dt); if(w.feet.state==3)led++; else System.out.printf("not led %.1f %.1f at %.1f %.1f%n",l[0],l[1],w.x,w.z);
   fresh(l[0]-l[4]*2.6f,l[1]-l[5]*2.6f,y); w.y=l[2]+5; w.feet.place(); w.y=l[2]+5; w.press(500,500); for(int i=0;i<120&&w.feet.state!=3;i++){ w.update(dt);} if(w.feet.state==3&&w.y>l[2]+0.8)air++; else System.out.printf("not from the air %.1f %.1f y %.1f %s%n",l[0],l[1],w.y-l[2],st());
   for(int i=0;i<60;i++) w.update(dt); if(w.feet.state==3){ float ly=w.y; w.jump(); boolean up=w.feet.state==1; float m=0; for(int i=0;i<50;i++){ w.update(dt); m=Math.max(m,-((w.x-l[0])*l[4]+(w.z-l[1])*l[5])); } if(up&&m>1.6)leap++; else System.out.printf("leap %.1f %.1f: out %.1f%n",l[0],l[1],m);} 
   fresh(l[0]-l[4]*0.9f,l[1]-l[5]*0.9f,y); w.press(500,500); for(int i=0;i<150;i++) w.update(dt); if(w.feet.state==3){ w.feet.slide(); boolean back=false; for(int i=0;i<240;i++){ w.update(dt); if(w.feet.state==3&&i<100&&w.y>l[2]+1)back=true; } if(!back)drop++; else System.out.printf("taken again %.1f %.1f%n",l[0],l[1]); }
  }
  System.out.printf("out of the river: %d of %d%n",quay,river);
  System.out.printf("%d ladders: run at %d, stood by %d, led to %d, from the air %d, to the roof %d, leapt off %d, let go %d%n",n,run,stand,led,air,top,leap,drop); } }
