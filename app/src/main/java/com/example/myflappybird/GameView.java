package com.example.myflappybird;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class GameView extends View {

    private boolean isPlaying = false;
    private boolean isGameStarted = false;
    private boolean isGameOver = false;

    private Bird bird;
    private List<Pipe> pipes;
    private final Paint scorePaint;
    private int score = 0;
    private final Context context;
    private SoundPool soundPool;
    private int jumpSound, hitSound, pointSound, dieSound;
    private MediaPlayer mediaPlayer;
    private Bitmap background, base;
    private int screenX, screenY;

    private final int PIPE_DISTANCE = 1100; 

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;

        screenY = getResources().getDisplayMetrics().heightPixels;
        screenX = getResources().getDisplayMetrics().widthPixels;

        bird = new Bird(screenY, getResources());
        initPipes();

        background = BitmapFactory.decodeResource(getResources(), R.drawable.backgroundday);
        background = Bitmap.createScaledBitmap(background, screenX, screenY, false);
        base = BitmapFactory.decodeResource(getResources(), R.drawable.base);
        base = Bitmap.createScaledBitmap(base, screenX, base.getHeight() * 2, false);

        scorePaint = new Paint();
        scorePaint.setColor(Color.WHITE);
        scorePaint.setTextSize(100);
        scorePaint.setFakeBoldText(true);
        scorePaint.setTextAlign(Paint.Align.CENTER);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            soundPool = new SoundPool.Builder()
                    .setMaxStreams(5)
                    .setAudioAttributes(audioAttributes)
                    .build();
        } else {
            soundPool = new SoundPool(5, AudioManager.STREAM_MUSIC, 0);
        }

        jumpSound = soundPool.load(context, R.raw.wing, 1);
        hitSound = soundPool.load(context, R.raw.hit, 1);
        pointSound = soundPool.load(context, R.raw.point, 1);
        dieSound = soundPool.load(context, R.raw.die2, 1);

        mediaPlayer = MediaPlayer.create(context, R.raw.bgm);
        mediaPlayer.setLooping(true);
        mediaPlayer.setVolume(0.4f, 0.4f);
    }

    private void initPipes() {
        pipes = new ArrayList<>();
        pipes.add(new Pipe(screenX, screenY, getResources(), screenX));
        pipes.add(new Pipe(screenX, screenY, getResources(), screenX + PIPE_DISTANCE));
        pipes.add(new Pipe(screenX, screenY, getResources(), screenX + PIPE_DISTANCE * 2));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawBitmap(background, 0, 0, null);

        if (isGameStarted) {
            update();

            for (Pipe p : pipes) {
                canvas.drawBitmap(p.getTopPipe(), p.getX(), p.getTopY(), null);
                canvas.drawBitmap(p.getBottomPipe(), p.getX(), p.getBottomY(), null);
            }
            
            canvas.drawBitmap(base, 0, getHeight() - base.getHeight(), null);
            
            canvas.save();
            canvas.rotate(bird.getRotation(), bird.getX() + bird.getBird().getWidth() / 2f, bird.getY() + bird.getBird().getHeight() / 2f);
            canvas.drawBitmap(bird.getBird(), bird.getX(), bird.getY(), null);
            canvas.restore();

            canvas.drawText(String.valueOf(score), getWidth() / 2f, 200, scorePaint);

        } else {
            canvas.drawBitmap(base, 0, getHeight() - base.getHeight(), null);
            
            canvas.save();
            canvas.rotate(bird.getRotation(), bird.getX() + bird.getBird().getWidth() / 2f, bird.getY() + bird.getBird().getHeight() / 2f);
            canvas.drawBitmap(bird.getBird(), bird.getX(), bird.getY(), null);
            canvas.restore();
        }

        if (isPlaying && !isGameOver) {
            postInvalidateOnAnimation();
        }
    }

    private void update() {
        bird.update();
        
        for (Pipe p : pipes) {
            p.update();

            if (Rect.intersects(bird.getCollisionShape(), p.getTopCollisionShape()) ||
                Rect.intersects(bird.getCollisionShape(), p.getBottomCollisionShape())) {
                soundPool.play(hitSound, 0.5f, 0.5f, 0, 0, 1);
                gameOver();
                return;
            }

            if (p.getX() + p.getWidth() < bird.getX() && !p.pipePassed) {
                score++;
                p.pipePassed = true;
                soundPool.play(pointSound, 0.5f, 0.5f, 0, 0, 1);
            }

            if (p.getX() + p.getWidth() < 0) {
                int maxX = 0;
                for (Pipe other : pipes) {
                    if (other.getX() > maxX) maxX = other.getX();
                }
                p.reset(maxX + PIPE_DISTANCE);
            }
        }
        
        if (bird.getY() + bird.getHeight() > getHeight() - base.getHeight() || bird.getY() < 0) {
            soundPool.play(dieSound, 0.5f, 0.5f, 1, 0, 1);
            gameOver();
        }
    }
    
    private void gameOver() {
        isGameOver = true;
        isPlaying = false;
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }

        ((Activity) context).runOnUiThread(() -> {
            ((Activity) context).findViewById(R.id.gameOverLayout).setVisibility(View.VISIBLE);
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (!isGameStarted) {
            } else if (!isGameOver) {
                bird.jump();
                soundPool.play(jumpSound, 0.5f, 0.5f, 0, 0, 1);
            }
        }
        return true;
    }

    public void startGame() {
        isGameStarted = true;
        isGameOver = false;
        resume();
    }

    public void resetGame() {
        bird = new Bird(getHeight(), getResources());
        initPipes();

        score = 0;
        isGameOver = false;
        resume();
    }

    public void resume() {
        isPlaying = true;
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
        invalidate();
    }

    public void pause() {
        isPlaying = false;
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }
}
