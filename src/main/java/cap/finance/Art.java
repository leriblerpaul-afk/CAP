package cap.finance;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;

final class Art extends View {
 static final int[] colors={0xff7863ef,0xff23b39f,0xffffa263,0xffea6895,0xff569aff,0xffce88fa,0xff95bd48};
 static int shade(int index){
  return index<colors.length?colors[index]:Color.HSVToColor(new float[]{(index*137.508f)%360,.59f,.86f});
 }
 final Paint p=new Paint(3);
 int tint;
 float phase=1;
 final double fraction;
 final List<Long> parts;
 final int style;
 Art(Context c,int style,double fraction,List<Long> parts){
  super(c);this.style=style;this.parts=parts;this.fraction=Math.min(1,Math.max(0,fraction));
  if(ValueAnimator.areAnimatorsEnabled()){
   ValueAnimator anim=ValueAnimator.ofFloat(0,1);anim.setDuration(850);
   anim.addUpdateListener(a->{phase=(float)a.getAnimatedValue();invalidate();});anim.start();
  }
 }
 void shape(Canvas c,int color,float... q){
  Path path=new Path();path.moveTo(q[0],q[1]);for(int i=2;i<q.length;i+=2)path.lineTo(q[i],q[i+1]);
  path.close();p.setColor(color);c.drawPath(path,p);
 }
 protected void onDraw(Canvas c){
  float w=getWidth(),h=getHeight(),f=(float)fraction*phase;
  p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.ROUND);
  if(style==0){
   p.setColor(0x307e9aab);c.drawRoundRect(0,0,w,h,h,h,p);
   p.setColor(tint!=0?tint:fraction>=1?0xffe89463:0xff7965ed);c.drawRoundRect(0,0,w*f,h,h,h,p);return;
  }
  if(style==1){
   float side=Math.min(w,h),cx=w/2,cy=h/2,r=side*.39f;
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(side*.135f);p.setStrokeCap(Paint.Cap.BUTT);
   p.setColor(0x25778899);c.drawCircle(cx,cy,r,p);
   long total=0;for(long n:parts)total+=Math.max(n,0);
   float angle=-90;int i=0;
   for(long n:parts)if(n>0){float sweep=360f*n/total*phase;p.setColor(shade(i++));c.drawArc(cx-r,cy-r,cx+r,cy+r,angle,sweep-Math.min(2,sweep*.09f),false,p);angle+=sweep;}
   return;
  }
  c.scale(w/360,h/155);Path clip=new Path();clip.addRoundRect(0,0,360,155,17,17,Path.Direction.CW);c.clipPath(clip);
  p.setShader(new LinearGradient(0,0,0,155,new int[]{0xff78d3e6,0xffffe3b4,0xff2ed7c6,0xff057f91},new float[]{0,.54f,.56f,1},Shader.TileMode.CLAMP));c.drawPaint(p);p.setShader(null);
  p.setColor(0xfffff3cc);c.drawCircle(264,44,22,p);
  shape(c,0xff648e98,0,90,52,54,78,66,103,49,121,59,157,31,177,49,190,43,246,88);
  shape(c,0xff196878,0,90,0,66,45,43,58,51,86,20,104,38,116,29,133,56,159,61,195,90);
  shape(c,0xff31947e,0,91,36,64,48,69,86,20,79,53,99,44,130,78,184,90);
  shape(c,0xff125865,0,91,0,63,38,74,60,55,80,74,98,63,149,91);
  shape(c,0xfffce5b5,0,96,0,87,88,87,143,93);
  shape(c,0xff207765,291,91,319,76,327,81,360,59,360,92);
  p.setColor(0x90ffffff);p.setStrokeWidth(1);
  for(int i=0;i<36;i++){float x=(i*89)%359,y=95+i*17%58;c.drawLine(x,y,x+4+i%15,y,p);}
  p.setColor(0xffeaf9ef);p.setStyle(Paint.Style.STROKE);p.setPathEffect(new DashPathEffect(new float[]{3,5},0));p.setStrokeWidth(2);
  Path route=new Path();route.moveTo(32,132);route.cubicTo(98,88,224,159,330,105);c.drawPath(route,p);p.setPathEffect(null);p.setStyle(Paint.Style.FILL);
  PathMeasure pm=new PathMeasure(route,false);float[] pos=new float[2];
  for(float step:new float[]{0,.1f,.25f,.5f,.75f,1}){pm.getPosTan(pm.getLength()*step,pos,null);p.setColor(f>=step?0xffffce72:Color.WHITE);c.drawCircle(pos[0],pos[1],3,p);}
  pm.getPosTan(pm.getLength()*f,pos,null);c.translate(pos[0],pos[1]);
  shape(c,0xff102f46,-15,-5,15,-5,9,1,-9,1);
  shape(c,Color.WHITE,-2,-37,-2,-8,-14,-8);shape(c,0xffffce72,1,-31,1,-8,14,-8);
 }
}
