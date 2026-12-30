package com.shumtugle.calasal;
/** A robot let loose on the roofs, running and leaping at random: it is never to be found under the tiles. */
public final class Attic {
 static float under(float x,float z,float y){ float best=0; for(int i=0;i<Solid.ROOFS.size();i++){ float[] r=Solid.ROOFS.get(i); float a=(x-r[9])*r[7]+(z-r[10])*r[8], b=(z-r[10])*r[7]-(x-r[9])*r[8]; if(a<r[0]+.05f||a>r[1]-.05f||b<r[2]+.05f||b>r[3]-.05f) continue; float mid=(r[2]+r[3])/2,h=(r[3]-r[2])/2,t=r[5]-(r[5]-r[4])*Math.abs(b-mid)/h; if(y>r[4]-0.6f&&y<t-0.9f) best=Math.max(best,t-y);} return best; }
 public static void main(String[] a) throws Exception {
 Place p=new Place(); p.moves=Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin"))); p.build();
 World w=new World(); w.shore=p; w.brum=p.brum; w.folk=p.folk; w.crowd=p.crowd; w.crowd.w=w; w.cars=p.cars; w.cars.w=w; w.tale.pup=p.pup; w.hunt.bring(p.runners,p.streets); w.folder.bring(p.runners); w.screen(1096,2560); w.landing(); w.mood(World.DAY); w.tale.step=Prologue.OVER; w.tale.rode=true; w.house.slept=true; w.hunt.done=w.folder.done=w.glass.done=true;
 java.util.Random r=new java.util.Random(3); int falls=0,runs=0; double frames=0,in=0; int said=0;
 for(int k=0;k<500;k++){ float[] q=Solid.ROOFS.get(r.nextInt(Solid.ROOFS.size())); float u=q[0]+(q[1]-q[0])*(.2f+.6f*r.nextFloat()), v=(q[2]+q[3])/2; float x=q[9]+u*q[7]-v*q[8], z=q[10]+u*q[8]+v*q[7];
  w.put(x,z,6.28f*r.nextFloat()); w.y=Solid.floor(x,z,q[5]+.2f); w.feet.place(); w.press(500,1800); boolean was=false; runs++;
  for(int i=0;i<60*14;i++){ if(r.nextInt(45)==0) w.feet.jump(); if(r.nextInt(20)==0) w.yaw+=(r.nextFloat()-.5f)*1.6f; w.update(1f/60f); if(w.feet.state==Foot.LIFT) continue; frames++; float d=under(w.x,w.z,w.y); if(d>0) in++; if(d>0&&!was){ falls++; if(said++<14) System.out.printf("under the tiles by %.1f at x %.0f z %.0f y %.1f state %d%n",d,-w.x,w.z,w.y,w.feet.state);} was=d>0; } w.lift(); }
 System.out.printf("%d runs, went under %d times, %.2f%% of the time%n",runs,falls,100*in/frames);
}}
