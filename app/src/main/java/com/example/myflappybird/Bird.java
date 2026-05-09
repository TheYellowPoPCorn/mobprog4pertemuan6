package com.example.myflappybird;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;

public class Bird {

    private Bitmap[] birds;
    private int x, y, velocity = 0;
    private static final int GRAVITY = 1;
    private static final int JUMP = -18;

    private int frame = 0;
    private int frameCount = 3;
    private int animationCounter = 0;
    private int birdWidth, birdHeight;
    private float rotation;

    public Bird(int screenY, Resources res) {
        birds = new Bitmap[3];
        Bitmap birdup = BitmapFactory.decodeResource(res, R.drawable.redbirdupflap);
        Bitmap birdmid = BitmapFactory.decodeResource(res, R.drawable.redbirdmidflap);
        Bitmap birddown = BitmapFactory.decodeResource(res, R.drawable.redbirddownflap);

        birdWidth = birdup.getWidth() * 2;
        birdHeight = birdup.getHeight() * 2;

        birds[0] = Bitmap.createScaledBitmap(birdup, birdWidth, birdHeight, false);
        birds[1] = Bitmap.createScaledBitmap(birdmid, birdWidth, birdHeight, false);
        birds[2] = Bitmap.createScaledBitmap(birddown, birdWidth, birdHeight, false);

        x = 100;
        y = screenY / 2;
    }

    public void update() {
        velocity += GRAVITY;
        y += velocity;

        rotation = velocity * 3f;
        if (rotation > 90) rotation = 90;
        if (rotation < -30) rotation = -30;

        animationCounter++;
        if (animationCounter >= 5) {
            frame = (frame + 1) % frameCount;
            animationCounter = 0;
        }
    }

    public void jump() {
        velocity = JUMP;
    }

    public Bitmap getBird() {
        return birds[frame];
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getHeight() {
        return birdHeight;
    }

    public float getRotation() {
        return rotation;
    }

    public Rect getCollisionShape() {
        int paddingX = birdWidth / 10;
        int paddingY = birdHeight / 10;
        return new Rect(x + paddingX, y + paddingY, x + birdWidth - paddingX, y + birdHeight - paddingY);
    }
}
