// SPDX-License-Identifier: GPL-3.0-only
// KeeBoard – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.keeboard;
import android.content.Context;
import android.graphics.*;
import android.view.*;
/** Original vector toolbar icons drawn from geometric primitives. */
public final class ToolIcon extends View {
 private final int kind,colour,accent;private final Paint p=new Paint(3);
 public ToolIcon(Context c,int kind,int colour,int accent,String label,Runnable click){super(c);this.kind=kind;this.colour=colour;this.accent=accent;setContentDescription(label);setClickable(true);setFocusable(true);setOnClickListener(v->click.run());setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
 @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
 @Override protected void onDraw(Canvas c){float s=Math.min(getWidth(),getHeight())/48f;c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(s,s);p.setColor(colour);p.setStrokeWidth(2.2f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
  if(kind==5){p.setStyle(Paint.Style.FILL);p.setColor((accent&0xffffff)|0x18000000);c.drawCircle(0,0,22,p);p.setColor(colour);p.setStyle(Paint.Style.STROKE);}
  if(isPressed()){p.setStyle(Paint.Style.FILL);p.setColor((accent&0xffffff)|0x30000000);c.drawCircle(0,0,21,p);p.setColor(colour);p.setStyle(Paint.Style.STROKE);}
  if(kind==0){p.setStyle(Paint.Style.FILL);for(int x=-1;x<=0;x++)for(int y=-1;y<=0;y++)c.drawRoundRect(x*12+1,y*12+1,x*12+10,y*12+10,2,2,p);}
  else if(kind==1){Path path=new Path();path.moveTo(-11,-11);path.lineTo(11,-11);path.lineTo(11,4);path.lineTo(4,11);path.lineTo(-11,11);path.close();c.drawPath(path,p);c.drawLine(4,11,4,4,p);c.drawLine(4,4,11,4,p);p.setStyle(Paint.Style.FILL);c.drawCircle(-4,-3,1.4f,p);c.drawCircle(4,-3,1.4f,p);p.setStyle(Paint.Style.STROKE);c.drawArc(-5,-2,5,5,5,165,false,p);}
  else if(kind==2){p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(19);c.drawText("GIF",0,7,p);}
  else if(kind==3){for(int i=0;i<8;i++){c.save();c.rotate(i*45);c.drawLine(0,-10,0,-14,p);c.restore();}c.drawCircle(0,0,10,p);c.drawCircle(0,0,4,p);}
  else if(kind==4){c.drawRoundRect(-10,-10,10,12,2,2,p);p.setStyle(Paint.Style.FILL);c.drawRoundRect(-5,-13,5,-7,2,2,p);p.setStyle(Paint.Style.STROKE);for(int i=-3;i<=6;i+=4)c.drawLine(-5,i,5,i,p);}
  else{c.drawRoundRect(-4,-13,4,3,4,4,p);c.drawArc(-9,-7,9,9,0,180,false,p);c.drawLine(-9,0,-9,-3,p);c.drawLine(9,0,9,-3,p);c.drawLine(0,9,0,14,p);c.drawLine(-5,14,5,14,p);}
  c.restore();
 }
}
