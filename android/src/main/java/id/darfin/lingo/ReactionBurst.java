package id.darfin.lingo;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** A bounded, decorative reaction. Only runs while attached and motion is enabled. */
final class ReactionBurst extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean correct,animate;
    private float time=0;
    private ValueAnimator animator;
    ReactionBurst(Context context,boolean correct,boolean animate){
        super(context);this.correct=correct;this.animate=animate;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();
        if(!animate||!ValueAnimator.areAnimatorsEnabled())return;
        animator=ValueAnimator.ofFloat(0,1);animator.setDuration(820);
        animator.setInterpolator(new DecelerateInterpolator(1.5f));
        animator.addUpdateListener(a->{time=(float)a.getAnimatedValue();invalidate();});animator.start();
    }
    @Override protected void onDetachedFromWindow(){if(animator!=null){animator.cancel();animator=null;}super.onDetachedFromWindow();}
    @Override protected void onDraw(Canvas c){
        if(!animate||time<=0||time>=.999f)return;
        float x=getWidth()/2f,y=getHeight()/2f,base=Math.min(x,y),alpha=1-time;
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,base*.045f));paint.setColor(correct?0xff57ac73:0xffd89b9a);paint.setAlpha((int)(alpha*145));
        c.drawCircle(x,y,base*(.47f+.48f*time),paint);
        if(!correct)return;
        int[] colors={0xff5cb979,0xffffc65a,0xff9cdabb,0xffd5ed8d};
        paint.setStyle(Paint.Style.FILL);
        for(int i=0;i<12;i++){
            double angle=i*Math.PI/6;float radius=base*(.43f+.53f*time),px=x+(float)Math.cos(angle)*radius,py=y+(float)Math.sin(angle)*radius;
            paint.setColor(colors[i%colors.length]);paint.setAlpha((int)(255*Math.min(1,alpha*1.8f)));
            float size=base*(i%3==0?.11f:.068f)*(1-.3f*time);
            c.save();c.rotate((float)(i*30+time*120),px,py);c.drawRoundRect(px-size,py-size,px+size,py+size,size*.35f,size*.35f,paint);c.restore();
        }
    }
}
