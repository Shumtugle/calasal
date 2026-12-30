package com.shumtugle.calasal;

/** Off the machine at every spot where the sign says one may: always onto the planks, never into the water. */
public class Moor { public static void main(String[] a) throws Exception {
 Place p = new Place(); p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin"))); p.build();
 World w = new World(); w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars; w.cars.w = w; w.crowd.w = w; w.folder.bring(p.runners); w.glass.bring(p.runners); w.tale.pup = p.pup; w.screen(1096, 2560); w.landing();
 int n=0, dry=0, shore=0, sign=0;
 for (float x=-70f; x<=-50f; x+=1f) for (float z=-99f; z<=-77f; z+=1f) for (int k=0;k<3;k++) {
  w.tale.step = Prologue.BACK; w.tale.carried = true; w.foot = false; w.put(x, z, k*2.1f);
  for (int i=0;i<4;i++) w.update(1/60f);
  if (w.foot || w.tale.step != Prologue.BACK || !w.tale.moored()) continue;
  sign++; w.onFoot(true); if (!w.foot) continue; n++;
  boolean d = Math.abs(w.y - Land.LAND_Y) < 0.1f && w.x > Land.LAND_FOOT && w.x < Land.LAND_OUT;
  for (int i=0;i<90 && w.tale.step == Prologue.BACK;i++) w.update(1/60f);
  if (d) dry++; else if (n-dry<4) System.out.println("wet from "+x+" "+z+" now "+w.x+" "+w.y+" "+w.z);
  if (w.tale.step == Prologue.ASHORE) shore++;
 }
 System.out.println("sign "+sign+", got off "+n+", dry on the planks "+dry+", puppy ashore "+shore);
}}
