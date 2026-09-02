package com.example.todolist.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.YuvImage;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Size;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.example.todolist.R;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult;
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GestureFocusTimerActivity extends AppCompatActivity {

    private static final String TAG = "GestureFocusTimer";
    private static final int CAMERA_PERMISSION_REQUEST = 200;
    private static final long GESTURE_DEBOUNCE_MS = 1500;

    // UI
    private TextView tvTimer;
    private TextView tvStatus;
    private TextView tvGestureInfo;
    private PreviewView previewView;
    private Button btnStart;
    private Button btnPause;
    private Button btnReset;
    private View gestureGuidePanel;

    // 计时器
    private CountDownTimer countDownTimer;
    private boolean isRunning = false;
    private boolean isPaused = false;
    private long timeLeftInMillis = 25 * 60 * 1000;
    private long focusDuration = 25 * 60 * 1000;
    private long shortBreak = 5 * 60 * 1000;
    private long longBreak = 15 * 60 * 1000;
    private int focusCount = 0;
    private boolean isBreakTime = false;

    // MediaPipe HandLandmarker
    private HandLandmarker handLandmarker;
    private ExecutorService cameraExecutor;
    private long lastGestureTime = 0;

    // 帧计数
    private int frameCount = 0;
    private int handDetectedCount = 0;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gesture_focus_timer);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("🤖 AI手势番茄钟");
        }
        cameraExecutor = Executors.newSingleThreadExecutor();
        initViews();
        initHandLandmarker();
        updateTimerDisplay();
    }

    private void initViews() {
        tvTimer = findViewById(R.id.tv_timer);
        tvStatus = findViewById(R.id.tv_status);
        tvGestureInfo = findViewById(R.id.tv_gesture_info);
        previewView = findViewById(R.id.preview_view);
        gestureGuidePanel = findViewById(R.id.gesture_guide);
        btnStart = findViewById(R.id.btn_start);
        btnPause = findViewById(R.id.btn_pause);
        btnReset = findViewById(R.id.btn_reset);

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());
    }

    /**
     * 初始化 MediaPipe HandLandmarker
     */
    private void initHandLandmarker() {
        try {
            Log.d(TAG, "=== 开始初始化 HandLandmarker ===");

            BaseOptions baseOptions = BaseOptions.builder()
                    .setModelAssetPath("hand_landmarker.task")
                    .build();

            HandLandmarker.HandLandmarkerOptions options = HandLandmarker.HandLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.VIDEO)
                    .setNumHands(1)
                    .setMinHandDetectionConfidence(0.3f)
                    .setMinHandPresenceConfidence(0.3f)
                    .setMinTrackingConfidence(0.3f)
                    .build();

            handLandmarker = HandLandmarker.createFromOptions(this, options);

            Log.d(TAG, "✅ HandLandmarker 初始化成功！");
            Toast.makeText(this, "手势识别已就绪", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ 初始化失败: " + e.getMessage(), e);
            Toast.makeText(this, "初始化失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 启动摄像头
     */
    private void startCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
            return;
        }

        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setTargetResolution(new Size(320, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                analysis.setAnalyzer(cameraExecutor, this::processImage);

                CameraSelector selector = CameraSelector.DEFAULT_FRONT_CAMERA;

                provider.unbindAll();
                provider.bindToLifecycle((LifecycleOwner) this, selector, preview, analysis);

                Log.d(TAG, "✅ 摄像头已启动");

            } catch (Exception e) {
                Log.e(TAG, "❌ 摄像头启动失败", e);
                Toast.makeText(this, "摄像头启动失败", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /**
     * 处理图像帧 - 最简版本，确保日志输出
     */
    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImage(ImageProxy imageProxy) {
        frameCount++;

        // 每30帧打印一次，确认方法被调用
        final boolean shouldLog = (frameCount % 30 == 0);

        if (shouldLog) {
            Log.d(TAG, "processImage called, frame=" + frameCount);
        }

        try {
            android.media.Image mediaImage = imageProxy.getImage();
            if (mediaImage == null) {
                if (shouldLog) Log.w(TAG, "mediaImage is null");
                imageProxy.close();
                return;
            }

            if (shouldLog) {
                Log.d(TAG, "Image format=" + mediaImage.getFormat()
                        + " width=" + imageProxy.getWidth()
                        + " height=" + imageProxy.getHeight());
            }

            // 尝试转换为 Bitmap
            Bitmap bitmap = null;

            // 方式1：尝试 toBitmap()
            try {
                bitmap = imageProxy.toBitmap();
                if (shouldLog) Log.d(TAG, "toBitmap() success=" + (bitmap != null));
            } catch (Exception e) {
                if (shouldLog) Log.w(TAG, "toBitmap() failed: " + e.getMessage());
            }

            // 方式2：如果失败，用 YUV 转换
            if (bitmap == null) {
                try {
                    bitmap = yuvToBitmap(imageProxy);
                    if (shouldLog) Log.d(TAG, "yuvToBitmap() success=" + (bitmap != null));
                } catch (Exception e) {
                    if (shouldLog) Log.e(TAG, "yuvToBitmap() failed: " + e.getMessage());
                }
            }

            if (bitmap == null) {
                if (shouldLog) Log.e(TAG, "所有 Bitmap 转换都失败");
                imageProxy.close();
                return;
            }

            // 检测手势
            if (handLandmarker != null) {
                try {
                    MPImage mpImage = new BitmapImageBuilder(bitmap).build();
                    long timestampMs = System.currentTimeMillis();
                    HandLandmarkerResult result = handLandmarker.detectForVideo(mpImage, timestampMs);

                    if (result != null && !result.handedness().isEmpty()) {
                        handDetectedCount++;

                        if (shouldLog) {
                            Log.d(TAG, "✅ 检测到手！count=" + handDetectedCount
                                    + " landmarks=" + result.landmarks().get(0).size());
                        }

                        GestureType gesture = recognizeGesture(result);
                        if (gesture != GestureType.NONE) {
                            Log.d(TAG, "🎯 识别到手势: " + gesture);
                            final GestureType finalGesture = gesture;
                            mainHandler.post(() -> handleGesture(finalGesture));
                        }
                    } else if (shouldLog) {
                        Log.d(TAG, "❌ 未检测到手");
                    }
                } catch (Exception e) {
                    if (shouldLog) Log.e(TAG, "检测失败: " + e.getMessage());
                }
            }

            imageProxy.close();

        } catch (Exception e) {
            Log.e(TAG, "processImage 外层异常: " + e.getMessage(), e);
            imageProxy.close();
        }
    }

    /**
     * YUV_420_888 转 Bitmap
     */
    @OptIn(markerClass = ExperimentalGetImage.class)
    private Bitmap yuvToBitmap(ImageProxy imageProxy) {
        android.media.Image image = imageProxy.getImage();
        if (image == null) return null;

        int width = imageProxy.getWidth();
        int height = imageProxy.getHeight();

        // 只支持 YUV_420_888
        if (image.getFormat() != ImageFormat.YUV_420_888) {
            Log.w(TAG, "不支持的格式: " + image.getFormat());
            return null;
        }

        try {
            byte[] nv21 = yuv420888ToNv21(image);
            YuvImage yuvImage = new YuvImage(nv21, ImageFormat.NV21, width, height, null);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            yuvImage.compressToJpeg(new Rect(0, 0, width, height), 100, out);
            byte[] imageBytes = out.toByteArray();
            return android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
        } catch (Exception e) {
            Log.e(TAG, "YUV转换失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * YUV_420_888 转 NV21
     */
    private byte[] yuv420888ToNv21(android.media.Image image) {
        int width = image.getWidth();
        int height = image.getHeight();

        android.media.Image.Plane[] planes = image.getPlanes();
        ByteBuffer yBuffer = planes[0].getBuffer();
        ByteBuffer uBuffer = planes[1].getBuffer();
        ByteBuffer vBuffer = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];

        // 复制 Y
        yBuffer.get(nv21, 0, ySize);

        // 复制 UV - 处理交错格式
        int pixelStride = planes[1].getPixelStride();
        if (pixelStride == 2) {
            // NV21 格式，VU 交错
            int pos = ySize;
            for (int i = 0; i < uSize; i += 2) {
                nv21[pos++] = vBuffer.get(i);  // V
                nv21[pos++] = uBuffer.get(i);  // U
            }
        } else {
            // 非交错，直接复制
            vBuffer.get(nv21, ySize, vSize);
            uBuffer.get(nv21, ySize + vSize, uSize);
        }

        return nv21;
    }

    /**
     * 手势识别
     */
    private GestureType recognizeGesture(HandLandmarkerResult result) {
        if (result.landmarks().isEmpty()) return GestureType.NONE;

        List<NormalizedLandmark> landmarks = result.landmarks().get(0);
        if (landmarks.size() < 21) return GestureType.NONE;

        NormalizedLandmark wrist = landmarks.get(0);
        NormalizedLandmark thumbTip = landmarks.get(4);
        NormalizedLandmark indexTip = landmarks.get(8);
        NormalizedLandmark indexPip = landmarks.get(6);
        NormalizedLandmark middleTip = landmarks.get(12);
        NormalizedLandmark middlePip = landmarks.get(10);
        NormalizedLandmark ringTip = landmarks.get(16);
        NormalizedLandmark ringPip = landmarks.get(14);
        NormalizedLandmark pinkyTip = landmarks.get(20);
        NormalizedLandmark pinkyPip = landmarks.get(18);

        boolean thumbExtended = isFingerExtended(wrist, thumbTip, landmarks.get(2));
        boolean indexExtended = isFingerExtended(wrist, indexTip, indexPip);
        boolean middleExtended = isFingerExtended(wrist, middleTip, middlePip);
        boolean ringExtended = isFingerExtended(wrist, ringTip, ringPip);
        boolean pinkyExtended = isFingerExtended(wrist, pinkyTip, pinkyPip);

        Log.d(TAG, "手指: 拇=" + (thumbExtended ? "伸" : "弯")
                + " 食=" + (indexExtended ? "伸" : "弯")
                + " 中=" + (middleExtended ? "伸" : "弯")
                + " 无=" + (ringExtended ? "伸" : "弯")
                + " 小=" + (pinkyExtended ? "伸" : "弯"));

        int extendedCount = 0;
        if (thumbExtended) extendedCount++;
        if (indexExtended) extendedCount++;
        if (middleExtended) extendedCount++;
        if (ringExtended) extendedCount++;
        if (pinkyExtended) extendedCount++;

        if (extendedCount >= 4) {
            Log.d(TAG, "🖐 张开手掌");
            return GestureType.OPEN_PALM;
        }

        if (thumbExtended && !indexExtended && !middleExtended && !ringExtended && !pinkyExtended) {
            Log.d(TAG, "👍 竖大拇指");
            return GestureType.THUMBS_UP;
        }

        if (extendedCount == 0) {
            Log.d(TAG, "✊ 握拳");
            return GestureType.FIST;
        }

        return GestureType.NONE;
    }

    private boolean isFingerExtended(NormalizedLandmark wrist, NormalizedLandmark tip, NormalizedLandmark pip) {
        float tipDist = distance(wrist, tip);
        float pipDist = distance(wrist, pip);
        return tipDist > pipDist * 1.1f;
    }

    private float distance(NormalizedLandmark p1, NormalizedLandmark p2) {
        float dx = p1.x() - p2.x();
        float dy = p1.y() - p2.y();
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * 处理手势
     */
    private void handleGesture(GestureType gesture) {
        long now = System.currentTimeMillis();
        if (now - lastGestureTime < GESTURE_DEBOUNCE_MS) return;
        lastGestureTime = now;

        String gestureName = getGestureName(gesture);
        String gestureAction = getGestureAction(gesture);

        tvGestureInfo.setText(gestureName + " " + gestureAction);
        Log.d(TAG, "执行: " + gesture + " running=" + isRunning + " paused=" + isPaused);

        switch (gesture) {
            case OPEN_PALM:
                if (isRunning && !isPaused) {
                    pauseTimer();
                    showGestureFeedback("✋ 已暂停", 0xFFFFA726);
                }
                break;
            case THUMBS_UP:
                if (isRunning && isPaused) {
                    startTimer();
                    showGestureFeedback("👍 继续", 0xFF4CAF50);
                } else if (!isRunning) {
                    startTimer();
                    showGestureFeedback("👍 开始", 0xFF4CAF50);
                }
                break;
            case FIST:
                resetTimer();
                showGestureFeedback("✊ 已重置", 0xFFE53935);
                break;
        }
    }

    // ===== 计时器 =====

    private void startTimer() {
        if (isRunning) return;
        isRunning = true;
        isPaused = false;
        tvStatus.setText(isBreakTime ? "休息中..." : "专注中...");
        btnStart.setEnabled(false);
        btnPause.setEnabled(true);
        gestureGuidePanel.setVisibility(View.VISIBLE);
        startCamera();
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override public void onTick(long ms) { timeLeftInMillis = ms; updateTimerDisplay(); }
            @Override public void onFinish() { isRunning = false; onTimerComplete(); }
        }.start();
    }

    private void pauseTimer() {
        if (!isRunning) return;
        if (countDownTimer != null) countDownTimer.cancel();
        isRunning = false;
        isPaused = true;
        tvStatus.setText("已暂停 ✋");
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnStart.setText("继续");
    }

    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        isRunning = false;
        isPaused = false;
        isBreakTime = false;
        timeLeftInMillis = focusDuration;
        focusCount = 0;
        tvStatus.setText("准备开始");
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnStart.setText("开始专注");
        updateTimerDisplay();
        gestureGuidePanel.setVisibility(View.GONE);
    }

    private void onTimerComplete() {
        if (isBreakTime) {
            isBreakTime = false;
            timeLeftInMillis = focusDuration;
            tvStatus.setText("休息结束");
            btnStart.setText("开始专注");
        } else {
            focusCount++;
            if (focusCount % 4 == 0) {
                isBreakTime = true; timeLeftInMillis = longBreak;
                tvStatus.setText("长休息");
            } else {
                isBreakTime = true; timeLeftInMillis = shortBreak;
                tvStatus.setText("休息5分钟");
            }
            btnStart.setText("开始休息");
        }
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        updateTimerDisplay();
    }

    private void updateTimerDisplay() {
        int m = (int) (timeLeftInMillis / 1000) / 60;
        int s = (int) (timeLeftInMillis / 1000) % 60;
        tvTimer.setText(String.format("%02d:%02d", m, s));
    }

    private void showGestureFeedback(String text, int color) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private enum GestureType { NONE, OPEN_PALM, THUMBS_UP, FIST }

    private String getGestureName(GestureType g) {
        switch (g) { case OPEN_PALM: return "✋ 手掌"; case THUMBS_UP: return "👍 拇指"; case FIST: return "✊ 握拳"; default: return "无"; }
    }
    private String getGestureAction(GestureType g) {
        switch (g) { case OPEN_PALM: return "暂停"; case THUMBS_UP: return "继续"; case FIST: return "重置"; default: return ""; }
    }

    @Override
    public void onRequestPermissionsResult(int req, @NonNull String[] perms, @NonNull int[] res) {
        super.onRequestPermissionsResult(req, perms, res);
        if (req == CAMERA_PERMISSION_REQUEST && res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            Toast.makeText(this, "需要摄像头权限", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (handLandmarker != null) handLandmarker.close();
        if (cameraExecutor != null) cameraExecutor.shutdown();
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}