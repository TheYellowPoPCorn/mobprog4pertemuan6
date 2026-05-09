package com.example.myflappybird;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import java.util.Random;

public class Pipe {

    private Bitmap topPipe, bottomPipe;
    private int x, topY, bottomY;
    private int screenX, screenY;
    private int velocity = 14;
    private int minGap = 600; 
    private int maxGap = 850;

    private Random random;
    private int pipeWidth;
    public boolean pipePassed = false;

    public Pipe(int screenX, int screenY, Resources res, int startX) {
        this.screenX = screenX;
        this.screenY = screenY;

        Bitmap rawTop = BitmapFactory.decodeResource(res, R.drawable.pipegreentop);
        Bitmap rawBottom = BitmapFactory.decodeResource(res, R.drawable.pipegreenbottom);

        pipeWidth = rawTop.getWidth() * 2;
        int pipeHeight = rawTop.getHeight() * 2;

        topPipe = Bitmap.createScaledBitmap(rawTop, pipeWidth, pipeHeight, false);
        bottomPipe = Bitmap.createScaledBitmap(rawBottom, pipeWidth, pipeHeight, false);

        random = new Random();
        this.x = startX;
        setRandomY();
    }

    public void setRandomY() {
        int minPipeTopY = -topPipe.getHeight() + 300;
        int maxPipeTopY = -300;

        topY = random.nextInt(maxPipeTopY - minPipeTopY) + minPipeTopY;
        
        int currentGap = random.nextInt(maxGap - minGap) + minGap;
        bottomY = topY + topPipe.getHeight() + currentGap;
    }

    public void update() {
        x -= velocity;
    }

    public void reset(int newX) {
        this.x = newX;
        setRandomY();
        pipePassed = false;
    }

    public Bitmap getTopPipe() {
        return topPipe;
    }

    public Bitmap getBottomPipe() {
        return bottomPipe;
    }

    public int getX() {
        return x;
    }

    public int getTopY() {
        return topY;
    }

    public int getBottomY() {
        return bottomY;
    }

    public int getWidth() {
        return pipeWidth;
    }

    public Rect getTopCollisionShape() {
        int padding = pipeWidth / 15;
        return new Rect(x + padding, topY, x + pipeWidth - padding, topY + topPipe.getHeight());
    }

    public Rect getBottomCollisionShape() {
        int padding = pipeWidth / 15;
        return new Rect(x + padding, bottomY, x + pipeWidth - padding, bottomY + bottomPipe.getHeight());
    }
}
