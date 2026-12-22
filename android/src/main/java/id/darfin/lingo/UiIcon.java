package id.darfin.lingo;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Small, consistent native line icons; never depends on emoji or an icon font. */
final class UiIcon extends Drawable {
    private final String name;
    private final int color, dim;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    UiIcon(String name,int color,int dim){this.name=name;this.color=color;this.dim=dim;setBounds(0,0,dim,dim);}
    @Override public int getIntrinsicWidth(){return dim;}
    @Override public int getIntrinsicHeight(){return dim;}
    private void line(Canvas c,float... v){Path path=new Path();path.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)path.lineTo(v[i],v[i+1]);c.drawPath(path,p);}
    private void circle(Canvas c,float x,float y,float r){c.drawCircle(x,y,r,p);}
    private void rect(Canvas c,float l,float t,float r,float b,float radius){c.drawRoundRect(l,t,r,b,radius,radius,p);}
    private void curve(Canvas c, float x,float y,float ... v){Path a=new Path();a.moveTo(x,y);for(int i=0;i<v.length;i+=6)a.cubicTo(v[i],v[i+1],v[i+2],v[i+3],v[i+4],v[i+5]);c.drawPath(a,p);}
    @Override public void draw(Canvas c){
      c.save();Rect b=getBounds();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
      p.setColor(color);p.setStrokeWidth(1.8f);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
      switch(name){
        case "home":line(c,3,10,12,3,21,10,21,20,14.8f,20,14.8f,14,9.2f,14,9.2f,20,3,20,3,10);break;
        case "book":curve(c,12,6,9,3,5,3,3,4,3,9,3,15,3,20,7,18,10,19,12,21,14,19,17,18,21,20,21,15,21,9,21,4,19,3,15,3,12,6);line(c,12,6,12,21);break;
        case "search":circle(c,10.5f,10.5f,6.6f);line(c,15.4f,15.4f,21,21);break;
        case "headphones":curve(c,4,13,4,1,20,1,20,13);rect(c,3,12,7,20,2);rect(c,17,12,21,20,2);break;
        case "globe":circle(c,12,12,9);c.drawOval(8,3,16,21,p);line(c,3.5f,12,20.5f,12);break;
        case "arrow":line(c,4,12,20,12,14,6);line(c,20,12,14,18);break;
        case "chevron":line(c,9,5,16,12,9,19);break;
        case "down":line(c,6,9,12,15,18,9);break;
        case "back":line(c,20,12,4,12,10,6);line(c,4,12,10,18);break;
        case "bolt":line(c,13,2,4,14,11,14,10,22,20,10,13,10,13,2);break;
        case "target":circle(c,12,12,9);circle(c,12,12,5);circle(c,12,12,1);break;
        case "trophy":rect(c,7,3,17,13,3);curve(c,7,5,0,3,2,13,8,11);curve(c,17,5,24,3,22,13,16,11);line(c,12,13,12,20);line(c,7,21,17,21);break;
        case "keyboard":rect(c,2,5,22,19,3);for(int y=9;y<=13;y+=4)for(int x=6;x<=18;x+=4)line(c,x,y,x+.4f,y);line(c,8,16,16,16);break;
        case "repeat":line(c,18,3,21,6,18,9);line(c,21,6,7,6);curve(c,7,6,4,6,3,9,3,12);line(c,6,21,3,18,6,15);line(c,3,18,17,18);curve(c,17,18,20,18,21,15,21,12);break;
        case "bookmark":line(c,6,3,18,3,18,21,12,17,6,21,6,3);break;
        case "close":line(c,6,6,18,18);line(c,18,6,6,18);break;
        case "play":line(c,8,4,20,12,8,20,8,4);break;
        case "sound":line(c,3,9,7,9,12,4,12,20,7,15,3,15,3,9);curve(c,16,8,19,10,19,14,16,16);curve(c,19,5,24,9,24,15,19,19);break;
        case "info":circle(c,12,12,9);line(c,12,11,12,17);circle(c,12,7,0.5f);break;
        case "download":line(c,12,3,12,15,7,10);line(c,12,15,17,10);line(c,4,17,4,21,20,21,20,17);break;
        case "check":line(c,4,12,9,17,20,6);break;
        case "lock":rect(c,5,11,19,21,2);curve(c,8,11,8,3,16,3,16,11);break;
        case "list":line(c,9,6,21,6);line(c,9,12,21,12);line(c,9,18,21,18);circle(c,4,6,0.6f);circle(c,4,12,0.6f);circle(c,4,18,0.6f);break;
        case "clock":circle(c,12,12,9);line(c,12,6,12,12,16,14);break;
        default:circle(c,12,12,7);
      }c.restore();
    }
    @Override public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
