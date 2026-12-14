package cap.finance;

import android.graphics.*;
import android.graphics.drawable.Drawable;


/** Artwork in a 24-unit icon grid or a scalable twilight panorama. */
final class Palette extends Drawable {
 static Path vector(int i){
  Path v=new Path();
  switch(i){
   case 0:
    v.moveTo(3.0f,10.0f);
    v.lineTo(12.0f,3.0f);
    v.lineTo(21.0f,10.0f);
    v.lineTo(21.0f,20.0f);
    v.lineTo(15.0f,20.0f);
    v.lineTo(15.0f,14.0f);
    v.lineTo(9.0f,14.0f);
    v.lineTo(9.0f,20.0f);
    v.lineTo(3.0f,20.0f);
    v.lineTo(3.0f,10.0f);
    break;
   case 1:
    v.moveTo(20.0f,10.0f);
    v.cubicTo(20.799f,13.467f,19.193f,17.07f,16.081f,18.794f);
    v.cubicTo(12.969f,20.518f,9.063f,19.968f,6.547f,17.453f);
    v.cubicTo(4.032f,14.937f,3.482f,11.031f,5.206f,7.919f);
    v.cubicTo(6.93f,4.807f,10.533f,3.201f,14.0f,4.0f);
    v.lineTo(14.0f,10.0f);
    v.lineTo(20.0f,10.0f);
    v.moveTo(17.0f,2.0f);
    v.lineTo(17.0f,7.0f);
    v.lineTo(22.0f,7.0f);
    v.cubicTo(21.902f,6.376f,21.707f,5.772f,21.421f,5.209f);
    v.cubicTo(21.135f,4.646f,20.761f,4.132f,20.315f,3.685f);
    v.cubicTo(19.868f,3.239f,19.354f,2.865f,18.791f,2.579f);
    v.cubicTo(18.228f,2.293f,17.624f,2.098f,17.0f,2.0f);
    break;
   case 2:
    v.moveTo(4.0f,22.0f);
    v.lineTo(4.0f,3.0f);
    v.moveTo(5.0f,4.0f);
    v.cubicTo(10.0f,0.0f,14.0f,8.0f,20.0f,4.0f);
    v.lineTo(20.0f,15.0f);
    v.cubicTo(14.0f,19.0f,10.0f,11.0f,5.0f,15.0f);
    break;
   case 3:
    v.moveTo(2.0f,12.0f);
    v.quadTo(12.0f,-2.0f,22.0f,12.0f);
    v.quadTo(12.0f,26.0f,2.0f,12.0f);
    v.moveTo(15.0f,12.0f);
    v.cubicTo(15.0f,12.795f,14.684f,13.559f,14.121f,14.121f);
    v.cubicTo(13.559f,14.684f,12.795f,15.0f,12.0f,15.0f);
    v.cubicTo(11.205f,15.0f,10.441f,14.684f,9.879f,14.121f);
    v.cubicTo(9.316f,13.559f,9.0f,12.795f,9.0f,12.0f);
    v.cubicTo(9.0f,11.205f,9.316f,10.441f,9.879f,9.879f);
    v.cubicTo(10.441f,9.316f,11.205f,9.0f,12.0f,9.0f);
    v.cubicTo(12.795f,9.0f,13.559f,9.316f,14.121f,9.879f);
    v.cubicTo(14.684f,10.441f,15.0f,11.205f,15.0f,12.0f);
    break;
   case 4:
    v.moveTo(3.0f,3.0f);
    v.lineTo(21.0f,21.0f);
    v.moveTo(8.0f,6.0f);
    v.quadTo(16.0f,3.0f,22.0f,12.0f);
    v.lineTo(19.0f,16.0f);
    v.moveTo(4.0f,8.0f);
    v.lineTo(2.0f,12.0f);
    v.quadTo(9.0f,22.0f,16.0f,18.0f);
    break;
   case 5:
    v.moveTo(3.0f,7.0f);
    v.lineTo(6.0f,7.0f);
    v.moveTo(11.0f,7.0f);
    v.lineTo(21.0f,7.0f);
    v.moveTo(3.0f,17.0f);
    v.lineTo(13.0f,17.0f);
    v.moveTo(18.0f,17.0f);
    v.lineTo(21.0f,17.0f);
    v.moveTo(11.0f,7.0f);
    v.cubicTo(11.0f,7.663f,10.736f,8.299f,10.268f,8.768f);
    v.cubicTo(9.799f,9.236f,9.163f,9.5f,8.5f,9.5f);
    v.cubicTo(7.837f,9.5f,7.201f,9.236f,6.732f,8.768f);
    v.cubicTo(6.264f,8.299f,6.0f,7.663f,6.0f,7.0f);
    v.cubicTo(6.0f,6.337f,6.264f,5.701f,6.732f,5.232f);
    v.cubicTo(7.201f,4.764f,7.837f,4.5f,8.5f,4.5f);
    v.cubicTo(9.163f,4.5f,9.799f,4.764f,10.268f,5.232f);
    v.cubicTo(10.736f,5.701f,11.0f,6.337f,11.0f,7.0f);
    v.moveTo(18.0f,17.0f);
    v.cubicTo(18.0f,17.663f,17.736f,18.299f,17.268f,18.768f);
    v.cubicTo(16.799f,19.236f,16.163f,19.5f,15.5f,19.5f);
    v.cubicTo(14.837f,19.5f,14.201f,19.236f,13.732f,18.768f);
    v.cubicTo(13.264f,18.299f,13.0f,17.663f,13.0f,17.0f);
    v.cubicTo(13.0f,16.337f,13.264f,15.701f,13.732f,15.232f);
    v.cubicTo(14.201f,14.764f,14.837f,14.5f,15.5f,14.5f);
    v.cubicTo(16.163f,14.5f,16.799f,14.764f,17.268f,15.232f);
    v.cubicTo(17.736f,15.701f,18.0f,16.337f,18.0f,17.0f);
    break;
   case 6:
    v.moveTo(15.0f,6.0f);
    v.lineTo(9.0f,12.0f);
    v.lineTo(15.0f,18.0f);
    break;
   case 7:
    v.moveTo(9.0f,6.0f);
    v.lineTo(15.0f,12.0f);
    v.lineTo(9.0f,18.0f);
    break;
   case 8:
    v.moveTo(20.0f,10.0f);
    v.cubicTo(19.151f,6.29f,15.767f,3.674f,11.963f,3.787f);
    v.cubicTo(8.158f,3.901f,4.936f,6.714f,4.31f,10.468f);
    v.cubicTo(3.684f,14.223f,5.82f,17.929f,9.382f,19.27f);
    v.cubicTo(12.944f,20.612f,16.994f,19.234f,19.0f,16.0f);
    v.moveTo(20.0f,4.0f);
    v.lineTo(20.0f,10.0f);
    v.lineTo(14.0f,10.0f);
    break;
   case 9:
    v.moveTo(3.0f,20.0f);
    v.lineTo(14.0f,2.0f);
    v.lineTo(21.0f,20.0f);
    v.lineTo(13.0f,16.0f);
    v.lineTo(3.0f,20.0f);
    v.moveTo(14.0f,2.0f);
    v.lineTo(13.0f,16.0f);
    break;
   case 10:
    v.moveTo(3.0f,8.0f);
    v.lineTo(21.0f,8.0f);
    v.lineTo(19.0f,20.0f);
    v.lineTo(5.0f,20.0f);
    v.lineTo(3.0f,8.0f);
    v.moveTo(7.0f,8.0f);
    v.lineTo(10.0f,3.0f);
    v.moveTo(17.0f,8.0f);
    v.lineTo(14.0f,3.0f);
    v.moveTo(10.0f,12.0f);
    v.lineTo(10.0f,16.0f);
    v.moveTo(14.0f,12.0f);
    v.lineTo(14.0f,16.0f);
    break;
   case 11:
    v.moveTo(4.0f,3.0f);
    v.lineTo(4.0f,9.0f);
    v.quadTo(8.0f,13.0f,12.0f,9.0f);
    v.lineTo(12.0f,3.0f);
    v.moveTo(8.0f,3.0f);
    v.lineTo(8.0f,21.0f);
    v.moveTo(19.0f,21.0f);
    v.lineTo(19.0f,3.0f);
    v.quadTo(14.0f,6.0f,16.0f,13.0f);
    v.lineTo(19.0f,13.0f);
    break;
   case 12:
    v.moveTo(12.0f,3.0f);
    v.lineTo(15.0f,9.0f);
    v.lineTo(22.0f,10.0f);
    v.lineTo(17.0f,15.0f);
    v.lineTo(18.0f,22.0f);
    v.lineTo(12.0f,18.0f);
    v.lineTo(6.0f,22.0f);
    v.lineTo(7.0f,15.0f);
    v.lineTo(2.0f,10.0f);
    v.lineTo(9.0f,9.0f);
    v.lineTo(12.0f,3.0f);
    break;
   case 13:
    v.moveTo(4.0f,12.0f);
    v.lineTo(20.0f,12.0f);
    v.moveTo(14.0f,6.0f);
    v.lineTo(20.0f,12.0f);
    v.lineTo(14.0f,18.0f);
    break;
   case 14:
    v.moveTo(4.0f,5.0f);
    v.lineTo(20.0f,5.0f);
    v.lineTo(20.0f,19.0f);
    v.lineTo(4.0f,19.0f);
    v.lineTo(4.0f,5.0f);
    v.moveTo(4.0f,10.0f);
    v.lineTo(20.0f,10.0f);
    v.moveTo(8.0f,15.0f);
    v.lineTo(11.0f,15.0f);
    break;
   case 15:
    v.moveTo(160.0f,111.0f);
    v.lineTo(235.0f,64.0f);
    v.lineTo(257.0f,79.0f);
    v.lineTo(270.0f,72.0f);
    v.lineTo(298.0f,89.0f);
    v.lineTo(345.0f,54.0f);
    v.lineTo(360.0f,65.0f);
    v.lineTo(360.0f,127.0f);
    v.lineTo(160.0f,127.0f);
    v.lineTo(160.0f,111.0f);
    break;
   case 16:
    v.moveTo(150.0f,123.0f);
    v.lineTo(228.0f,90.0f);
    v.lineTo(257.0f,97.0f);
    v.lineTo(279.0f,81.0f);
    v.lineTo(305.0f,93.0f);
    v.lineTo(335.0f,78.0f);
    v.lineTo(360.0f,60.0f);
    v.lineTo(360.0f,126.0f);
    v.lineTo(150.0f,123.0f);
    break;
   case 17:
    v.moveTo(0.0f,128.0f);
    v.quadTo(130.0f,99.0f,206.0f,110.0f);
    v.quadTo(282.0f,121.0f,360.0f,86.0f);
    v.lineTo(360.0f,210.0f);
    v.lineTo(0.0f,210.0f);
    v.lineTo(0.0f,128.0f);
    break;
   case 18:
    v.moveTo(0.0f,108.0f);
    v.quadTo(70.0f,94.0f,204.0f,117.0f);
    v.quadTo(338.0f,140.0f,360.0f,103.0f);
    v.lineTo(360.0f,210.0f);
    v.lineTo(0.0f,210.0f);
    v.lineTo(0.0f,108.0f);
    break;
   case 19:
    v.moveTo(0.0f,106.0f);
    v.quadTo(90.0f,106.0f,174.0f,124.0f);
    v.quadTo(258.0f,142.0f,360.0f,119.0f);
    v.lineTo(360.0f,210.0f);
    v.lineTo(0.0f,210.0f);
    v.lineTo(0.0f,106.0f);
    break;
   case 20:
    v.moveTo(286.0f,80.0f);
    v.lineTo(286.0f,117.0f);
    v.lineTo(265.0f,117.0f);
    v.lineTo(286.0f,80.0f);
    v.moveTo(290.0f,91.0f);
    v.lineTo(305.0f,117.0f);
    v.lineTo(290.0f,117.0f);
    v.lineTo(290.0f,91.0f);
    break;
   case 21:
    v.moveTo(261.0f,120.0f);
    v.lineTo(310.0f,120.0f);
    v.lineTo(303.0f,126.0f);
    v.lineTo(270.0f,126.0f);
    v.lineTo(261.0f,120.0f);
    break;
  }
  return v;
 }
 final Paint p=new Paint(3);
 final Path path;
 final int index;
 Palette(int index,int color){
  this.index=index;p.setColor(color);p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  path=index<0?null:vector(index);
 }
 public void setAlpha(int a){p.setAlpha(a);}
 public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
 public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 public void draw(Canvas c){
  Rect b=getBounds();c.save();c.translate(b.left,b.top);
  if(index>=0){
   c.scale(b.width()/24f,b.height()/24f);p.setStyle(Paint.Style.STROKE);c.drawPath(path,p);
  }else{
   c.scale(b.width()/360f,b.height()/210f);
   Path clip=new Path();clip.addRoundRect(0,0,360,210,25,25,Path.Direction.CW);c.clipPath(clip);
   p.setAlpha(255);p.setShader(new LinearGradient(70,170,345,20,new int[]{0xff21204f,0xff5245b8,0xff9486fb},null,Shader.TileMode.CLAMP));c.drawPaint(p);p.setShader(null);
   p.setColor(0x24ffeece);c.drawCircle(299,63,45,p);c.drawCircle(299,63,34,p);
   p.setColor(0xffffd4a0);c.drawCircle(299,63,25,p);
   p.setColor(0xbbffffff);for(int i=1;i<20;i++)c.drawCircle(196+i*43%164,6+i*19%58,i%3==0?1.2f:.6f,p);
   layer(c,0xff7663ce,15);
   layer(c,0xff463d9d,16);
   layer(c,0xff292463,17);
   layer(c,0xff403787,18);
   layer(c,0xff252153,19);
   layer(c,0xfffff4dc,20);
   layer(c,0xffffbb89,21);
   p.setColor(0x99a79bfa);for(int i=0;i<9;i++)c.drawRoundRect(251+i*37%63,129+i*7%12,263+i*37%63,130+i*7%12,1,1,p);
  }
  c.restore();
 }
 void layer(Canvas c,int color,int data){p.setColor(color);c.drawPath(vector(data),p);}
}
