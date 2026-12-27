package com.shumtugle.calasal;
/** Roams on foot for hours of chance fingers: watches the feet for holes in the floor and the camera for walls. */
public final class Roam { public static void main(String[] a){ Place pl=new Place(); pl.build();
 java.util.Random r=new java.util.Random(7); float dt=1/60f; long n=0,below=0,inwall=0,eyein=0,blind=0,near=0,jumpcut=0; int stuck=0,checks=0; long[] st=new long[4]; float top=0; int rides=0,refuse=0; int shown=0; float maxTurn=0;
 float[][] starts={{20,-9},{-74,-80},{-3,15},{100,-10},{-58,-100},{-200,30},{120,30},{-64,-88}};
 for(int life=0;life<160;life++){ World w=new World(); w.screen(1096,2560); w.mood(life%4); w.shore=pl; w.tale.pup=pl.pup; w.landing(); float[] s=starts[life%8]; w.put(s[0],s[1],r.nextFloat()*6); if(life%3==0){ float[] f=Solid.ROOFS.get(r.nextInt(18)); w.x=(f[0]+f[1])/2; w.z=19; w.y=f[5]+1; w.feet.place(); w.eye.cut(); }
  float lx=w.x,lz=w.z,ly=w.y, oy=0,op=0,ex=0,ey=0,ez=0; boolean f0=true;
  for(int i=0;i<60*90;i++){ if(i%45==0){ int c=r.nextInt(10); if(c==0) w.release(); else if(c<7){ if(!w.down) w.press(500,500); w.move(500+(r.nextFloat()-.5f)*500,500+(r.nextInt(10)==0?320:0)); } else if(c==7){ w.release(); w.press(500,1200); } else if(c==8&&r.nextInt(6)==0){ boolean was=w.foot; w.onFoot(!w.foot); if(was==w.foot)refuse++; else rides++; f0=true; } }
   if(w.foot&&r.nextInt(110)==0) w.jump();
   w.update(dt); n++;
   if(Float.isNaN(w.x+w.y+w.z+w.eyeX+w.eyeY+w.eyeYaw+w.eyePitch)){System.out.println("NaN life "+life+" "+i);return;}
   float fl=Solid.floor(w.x,w.z,w.y+0.5f); if(w.y<fl-0.45&&!(w.water(w.x,w.z)>fl)) { below++; if(below<8)System.out.printf("below: %d/%d foot %b st %d at %.2f %.2f %.2f floor %.2f%n",life,i,w.foot,w.feet.state,w.x,w.y,w.z,fl);}
   if(w.foot){ st[w.feet.state]++; top=Math.max(top,w.y);
    for(float[] b:Solid.BLOCKS) if(w.feet.state!=3&&b[5]>w.y+0.45&&b[4]<w.y+2.3&&w.x>b[0]&&w.x<b[2]&&w.z>b[1]&&w.z<b[3]){inwall++; if(inwall%400==1)System.out.printf("inwall st %d %.2f %.2f %.2f block %s%n",w.feet.state,w.x,w.y,w.z,java.util.Arrays.toString(b)); break;}
    for(float[] b:Solid.BLOCKS) if(w.eyeX>b[0]&&w.eyeX<b[2]&&w.eyeZ>b[1]&&w.eyeZ<b[3]&&w.eyeY>b[4]&&w.eyeY<b[5]){eyein++; if(shown++<20)System.out.printf("eye in st %d %.2f %.2f %.2f eye %.2f %.2f %.2f %s%n",w.feet.state,w.x,w.y,w.z,w.eyeX,w.eyeY,w.eyeZ,java.util.Arrays.toString(b));break;}
    if(Solid.under(w.eyeX,w.eyeY,w.eyeZ)){eyein++; if(shown++<30)System.out.printf("eye under st %d at %.1f %.1f %.1f eye %.1f %.1f %.1f%n",w.feet.state,w.x,w.y,w.z,w.eyeX,w.eyeY,w.eyeZ);}
    if(Solid.open(w.x,w.y+1.9f,w.z,w.eyeX,w.eyeY,w.eyeZ,0.02f)<0.97f)blind++;
    float d=(float)Math.sqrt(Math.pow(w.eyeX-w.x,2)+Math.pow(w.eyeZ-w.z,2)+Math.pow(w.eyeY-w.y-1.9,2)); if(d<1.6)near++;
    if(!f0){ double m=Math.sqrt(Math.pow(w.eyeX-ex,2)+Math.pow(w.eyeY-ey,2)+Math.pow(w.eyeZ-ez,2)); if(m>0.9){jumpcut++; if(shown++<30)System.out.printf("cut %.2f st %d at %.1f %.1f %.1f eye %.1f %.1f %.1f was %.1f %.1f %.1f since %.2f%n",m,w.feet.state,w.x,w.y,w.z,w.eyeX,w.eyeY,w.eyeZ,ex,ey,ez,w.feet.since);} }
    f0=false; ex=w.eyeX;ey=w.eyeY;ez=w.eyeZ; }
   if(i%900==899){checks++; if(Math.hypot(w.x-lx,w.z-lz)+Math.abs(w.y-ly)<0.7){stuck++; System.out.printf("stuck %d st %d at %.1f %.1f %.1f yaw %.2f v %.1f%n",life,w.feet.state,w.x,w.y,w.z,w.yaw,w.speed);} lx=w.x;lz=w.z;ly=w.y;} } }
 System.out.printf("%.1f h: below %d inwall %d; eye in something %d, brum hidden %d (%.2f%%), nearer than 1.6 m %.2f%%, cuts %d; ground %d air %d swim %d climb %d; highest %.1f; stuck %d/%d; mounts %d refused %d%n",n/216000.,below,inwall,eyein,blind,100.*blind/n,100.*near/n,jumpcut,st[0],st[1],st[2],st[3],top,stuck,checks,rides,refuse); } }
