package com.shumtugle.calasal;
import java.util.*;
public final class Edges { public static void main(String[] a) throws Exception { Place p=new Place(); p.moves=Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin"))); p.build();
 // where one may stand close to the end, and nothing solid or steep is between there and two meters past it
 TreeMap<String,Integer> m=new TreeMap<String,Integer>(); HashMap<String,float[]> c=new HashMap<String,float[]>();
 for(float x=-430;x<=210;x+=1f) for(float z=-10;z<=515;z+=1f){ float o=Ways.open(x,z); if(o<0||o>1.3f) continue; float g=Land.drive(x,z); if(Solid.floor(x,z,g+1f)>g+0.5f||Solid.inside(x,z,g+0.6f,g+1.8f,false)) continue;
  float gx=(Ways.open(x+1,z)-Ways.open(x-1,z)),gz=(Ways.open(x,z+1)-Ways.open(x,z-1)),l=(float)Math.sqrt(gx*gx+gz*gz); if(l<.1f) continue; gx/=-l; gz/=-l; boolean clear=true; for(float d=.5f;d<=3.5f;d+=.5f){ float h=Land.drive(x+gx*d,z+gz*d); if(Math.abs(h-g)>1.6f||Solid.inside(x+gx*d,z+gz*d,g+0.6f,g+1.8f,false)) clear=false; }
  if(!clear) continue; String k=Math.round(x/30)+":"+Math.round(z/30); m.merge(k,1,Integer::sum); float[] q=c.computeIfAbsent(k,s->new float[2]); q[0]+=x; q[1]+=z; }
 List<Map.Entry<String,Integer>> l=new ArrayList<>(m.entrySet()); l.sort((u,v)->v.getValue()-u.getValue()); int s=0; for(Map.Entry<String,Integer> e:l) s+=e.getValue(); System.out.println("cells "+s+" places "+l.size()); for(int i=0;i<Math.min(24,l.size());i++){ float[] q=c.get(l.get(i).getKey()); int n=l.get(i).getValue(); System.out.printf("X %.0f Z %.0f: %d m%n",-q[0]/n,q[1]/n,n);} } }
