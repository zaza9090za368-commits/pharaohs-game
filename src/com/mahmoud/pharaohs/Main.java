package com.mahmoud.pharaohs;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Main extends Activity {
    private GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        gameView = new GameView(this);
        setContentView(gameView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.pause();
    }

    public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
        private SurfaceHolder holder;
        private Thread thread;
        private volatile boolean running = false;
        private float playerX = 300f;
        private float playerY = 800f;
        private int score = 0;
        private List<Obstacle> obstacles = new ArrayList<>();
        private long lastTime = System.currentTimeMillis();
        private Paint paint = new Paint();
        private Random random = new Random();

        public GameView(Context context) {
            super(context);
            holder = getHolder();
            holder.addCallback(this);
            setFocusable(true);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                playerX = event.getX();
            }
            return true;
        }

        public void resume() {
            running = true;
            lastTime = System.currentTimeMillis();
            thread = new Thread(this);
            thread.start();
        }

        public void pause() {
            running = false;
            while (true) {
                try {
                    thread.join();
                    break;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        @Override
        public void surfaceCreated(SurfaceHolder holder) {}

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {}

        @Override
        public void run() {
            while (running) {
                long now = System.currentTimeMillis();
                float dt = (now - lastTime) / 1000.0f;
                lastTime = now;
                update(dt);
                draw();
                try { Thread.sleep(16); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        private void update(float dt) {
            if (obstacles.size() < 5 && random.nextFloat() < 0.02f) {
                obstacles.add(new Obstacle(getWidth()));
            }
            Iterator<Obstacle> it = obstacles.iterator();
            while (it.hasNext()) {
                Obstacle obs = it.next();
                obs.y += 350f * dt;
                if (obs.y > getHeight()) {
                    it.remove();
                    score++;
                } else if (Math.abs(obs.x - playerX) < 55f && Math.abs(obs.y - playerY) < 90f) {
                    running = false;
                }
            }
        }

        private void draw() {
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                canvas.drawColor(Color.parseColor("#0B1A2A"));
                paint.setColor(Color.parseColor("#FFD700"));
                canvas.drawCircle(playerX, playerY, 42f, paint);
                paint.setColor(Color.RED);
                for (Obstacle obs : obstacles) {
                    canvas.drawRect(obs.x - 30f, obs.y - 30f, obs.x + 30f, obs.y + 30f, paint);
                }
                paint.setColor(Color.WHITE);
                paint.setTextSize(40f);
                canvas.drawText("الفراعنة — النقاط: " + score, 20f, 70f, paint);
                if (!running) {
                    paint.setTextSize(64f);
                    canvas.drawText("انتهت اللعبة", getWidth() / 2f - 200f, getHeight() / 2f, paint);
                }
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private class Obstacle {
            float x, y;
            Obstacle(float screenWidth) {
                this.x = random.nextInt((int)(screenWidth - 100)) + 50;
                this.y = -100f;
            }
        }
    }
}