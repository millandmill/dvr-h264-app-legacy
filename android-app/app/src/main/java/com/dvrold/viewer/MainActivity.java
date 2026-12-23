package com.dvrold.viewer;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.Player.Source.TVideoFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int[] CHANNEL_OPTIONS = {1, 4, 8, 16};
    private static final int BLUE = Color.rgb(38, 139, 231);
    private static final int TEAL = Color.rgb(8, 119, 150);
    private static final int DARK = Color.rgb(24, 25, 29);

    private final ConfigStore configStore = new ConfigStore();
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable clockUpdater = new Runnable() {
        @Override
        public void run() {
            if (timestampView == null) return;
            timestampView.setText(currentTimestamp());
            uiHandler.postDelayed(this, 1000);
        }
    };
    private DeviceConfig config;
    private LinearLayout root;
    private ImageView videoView;
    private TextView timestampView;
    private TextView statusView;
    private TextView cameraTitle;
    private GridLayout channelGrid;
    private Button previousPageButton;
    private Button nextPageButton;
    private TextView pageHint;
    private Button recordButton;
    private int currentChannel;
    private int channelPage;
    private boolean isRecording;
    private boolean firstFrameLogged;
    private boolean showSettingsOnBack;
    private boolean showingLiveScreen;
    private AseeStreamEngine streamEngine;
    private Bitmap lastFrame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.AppTheme);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(Color.rgb(13, 104, 139));
        getWindow().setNavigationBarColor(Color.BLACK);
        config = configStore.load(this);
        currentChannel = Math.min(1, Math.max(0, config.maxChannels - 1));
        DiagnosticsLog.initialize(this, config);
        showLiveScreen();
        if (config.host.trim().isEmpty()) showDeviceSettings(true);
        else startCurrentChannel();
    }

    private void showLiveScreen() {
        showingLiveScreen = true;
        uiHandler.removeCallbacks(clockUpdater);
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            FrameLayout fullScreen = new FrameLayout(this);
            fullScreen.setBackgroundColor(Color.BLACK);
            videoView = new ImageView(this);
            videoView.setBackgroundColor(Color.BLACK);
            videoView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            fullScreen.addView(videoView, new FrameLayout.LayoutParams(-1, -1));

            if (lastFrame != null && !lastFrame.isRecycled()) videoView.setImageBitmap(lastFrame);
            timestampView = createTimestampView();
            FrameLayout.LayoutParams stampParams = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT);
            stampParams.setMargins(0, dp(10), dp(10), 0);
            fullScreen.addView(timestampView, stampParams);

            TextView landscapeCameraTitle = new TextView(this);
            landscapeCameraTitle.setText(cameraName(currentChannel));
            landscapeCameraTitle.setTextColor(Color.WHITE);
            landscapeCameraTitle.setTextSize(14);
            landscapeCameraTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            landscapeCameraTitle.setPadding(dp(8), dp(5), dp(8), dp(5));
            landscapeCameraTitle.setBackgroundColor(0x88000000);
            FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT);
            titleParams.setMargins(dp(10), dp(10), 0, 0);
            fullScreen.addView(landscapeCameraTitle, titleParams);
            setContentView(fullScreen);
            uiHandler.post(clockUpdater);
            return;
        }

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), 0, dp(12), 0);
        header.setBackground(gradient(Color.rgb(151, 213, 255), BLUE));
        Button back = headerButton("‹");
        back.setOnClickListener(v -> showDeviceSettings(false));
        header.addView(back, new LinearLayout.LayoutParams(dp(54), dp(44)));
        cameraTitle = new TextView(this);
        cameraTitle.setText(cameraName(currentChannel));
        cameraTitle.setTextColor(Color.WHITE);
        cameraTitle.setTextSize(21);
        cameraTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        cameraTitle.setGravity(Gravity.CENTER);
        header.addView(cameraTitle, new LinearLayout.LayoutParams(0, dp(54), 1));
        Button home = headerButton("⌂");
        home.setOnClickListener(v -> showDeviceSettings(false));
        header.addView(home, new LinearLayout.LayoutParams(dp(56), dp(44)));
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(56)));

        FrameLayout pictureFrame = new FrameLayout(this);
        pictureFrame.setBackgroundColor(Color.BLACK);
        videoView = new ImageView(this);
        videoView.setBackgroundColor(Color.BLACK);
        videoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pictureFrame.addView(videoView, new FrameLayout.LayoutParams(-1, -1));
        timestampView = createTimestampView();
        FrameLayout.LayoutParams stampParams = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT);
        stampParams.setMargins(0, dp(6), dp(6), 0);
        pictureFrame.addView(timestampView, stampParams);
        LinearLayout.LayoutParams pictureParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        root.addView(pictureFrame, pictureParams);

        statusView = new TextView(this);
        statusView.setText("Stopped");
        statusView.setTextColor(DARK);
        statusView.setTextSize(17);
        statusView.setPadding(dp(10), dp(4), dp(10), dp(4));
        statusView.setBackgroundColor(Color.WHITE);
        root.addView(statusView, new LinearLayout.LayoutParams(-1, dp(36)));

        LinearLayout channelPanel = new LinearLayout(this);
        channelPanel.setOrientation(LinearLayout.VERTICAL);
        channelPanel.setPadding(dp(18), dp(12), dp(18), dp(6));
        channelPanel.setBackgroundColor(Color.rgb(31, 31, 33));
        channelGrid = new GridLayout(this);
        channelGrid.setColumnCount(4);
        channelGrid.setRowCount(2);
        channelPanel.addView(channelGrid, new LinearLayout.LayoutParams(-1, dp(94)));
        pageHint = new TextView(this);
        pageHint.setTextColor(Color.LTGRAY);
        pageHint.setTextSize(12);
        pageHint.setGravity(Gravity.CENTER);
        channelPanel.addView(pageHint, new LinearLayout.LayoutParams(-1, dp(18)));
        LinearLayout pageControls = new LinearLayout(this);
        pageControls.setGravity(Gravity.CENTER);
        previousPageButton = smallNavButton("‹");
        previousPageButton.setOnClickListener(v -> changePage(-1));
        nextPageButton = smallNavButton("›");
        nextPageButton.setOnClickListener(v -> changePage(1));
        TextView pageDots = new TextView(this);
        pageDots.setTag("pageDots");
        pageDots.setTextColor(Color.WHITE);
        pageDots.setTextSize(16);
        pageDots.setGravity(Gravity.CENTER);
        pageControls.addView(previousPageButton);
        pageControls.addView(pageDots, new LinearLayout.LayoutParams(dp(70), dp(34)));
        pageControls.addView(nextPageButton);
        channelPanel.addView(pageControls);
        root.addView(channelPanel, new LinearLayout.LayoutParams(-1, dp(170)));
        refreshChannels();

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setBackgroundColor(Color.rgb(38, 39, 42));
        toolbar.setGravity(Gravity.CENTER);
        toolbar.addView(toolButton("■", "หยุด", v -> stopPlayer()), weightedButtonParams());
        toolbar.addView(toolButton("▣", "ภาพนิ่ง", v -> takeSnapshot()), weightedButtonParams());
        recordButton = toolButton("●", "บันทึก", v -> toggleRecording());
        toolbar.addView(recordButton, weightedButtonParams());
        toolbar.addView(toolButton("▤", "ย้อนหลัง", v -> searchPlayback()), weightedButtonParams());
        toolbar.addView(toolButton("⚙", "ตั้งค่า", v -> showDeviceSettings(false)), weightedButtonParams());
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(68)));
        setContentView(root);
        uiHandler.post(clockUpdater);
        updatePageControls();
        updateDeviceStatus();
    }

    private void showDeviceSettings(boolean firstRun) {
        showingLiveScreen = false;
        uiHandler.removeCallbacks(clockUpdater);
        timestampView = null;
        showSettingsOnBack = firstRun;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(TEAL);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(10), 0, dp(12), 0);
        header.setBackground(gradient(Color.rgb(151, 213, 255), BLUE));
        Button back = headerButton("‹  Back");
        back.setOnClickListener(v -> {
            if (showSettingsOnBack && config.host.trim().isEmpty()) return;
            showLiveScreen();
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(90), dp(44)));
        TextView title = new TextView(this);
        title.setText("Device Detail");
        title.setTextColor(Color.WHITE);
        title.setTextSize(23);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(56), 1));
        Button edit = headerButton("Edit");
        header.addView(edit, new LinearLayout.LayoutParams(dp(80), dp(44)));
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(58)));

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setPadding(dp(16), dp(18), dp(16), dp(24));
        body.setOrientation(LinearLayout.VERTICAL);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(20), dp(18), dp(20));
        card.setBackground(round(Color.WHITE, dp(18)));

        EditText nameInput = addField(card, "DeviceName", config.deviceName, false);
        EditText hostInput = addField(card, "IP/Domain", config.host, false);
        EditText portInput = addField(card, "Media Port", String.valueOf(config.mediaPort), false);
        EditText userInput = addField(card, "User Name", config.username, false);
        EditText passwordInput = addField(card, "Password", config.password, true);

        TextView maxLabel = label("Max Channel");
        maxLabel.setPadding(0, dp(4), 0, dp(8));
        card.addView(maxLabel);
        RadioGroup channelOptions = new RadioGroup(this);
        channelOptions.setOrientation(RadioGroup.HORIZONTAL);
        int selectedId = -1;
        for (int count : CHANNEL_OPTIONS) {
            RadioButton radio = new RadioButton(this);
            radio.setId(View.generateViewId());
            radio.setText(String.valueOf(count));
            radio.setTextSize(16);
            radio.setPadding(dp(3), 0, dp(8), 0);
            channelOptions.addView(radio, new RadioGroup.LayoutParams(0, dp(42), 1));
            if (count == config.maxChannels) selectedId = radio.getId();
        }
        if (selectedId != -1) channelOptions.check(selectedId);
        card.addView(channelOptions);
        CheckBox oldDeviceOnly = new CheckBox(this);
        oldDeviceOnly.setText("Only Support old device");
        oldDeviceOnly.setTextColor(Color.rgb(45, 45, 45));
        oldDeviceOnly.setTextSize(15);
        oldDeviceOnly.setChecked(config.onlyOldDevice);
        card.addView(oldDeviceOnly);
        body.addView(card);

        TextView note = new TextView(this);
        note.setText("NVR / DVRรองรับสูงสุด 16 ช่อง");
        note.setTextColor(Color.WHITE);
        note.setTextSize(13);
        note.setPadding(dp(4), dp(14), dp(4), dp(8));
        body.addView(note);
        TextView buildNotice = new TextView(this);
        buildNotice.setText("parser ที่แนบมาเป็น native ARM 32-bit; ต้องใช้โทรศัพท์/แท็บเล็ต ARM ที่รองรับแอป 32-bit");
        buildNotice.setTextColor(0xFFE7F8FF);
        buildNotice.setTextSize(12);
        buildNotice.setPadding(dp(4), 0, dp(4), dp(8));
        body.addView(buildNotice);

        TextView diagnosticsPrivacy = new TextView(this);
        diagnosticsPrivacy.setText("เปิด task Capture DVR-old logs to PC over ADB ก่อนทดสอบ เพื่อบันทึก Log ลงคอมพิวเตอร์อัตโนมัติ");
        diagnosticsPrivacy.setTextColor(0xFFE7F8FF);
        diagnosticsPrivacy.setTextSize(12);
        diagnosticsPrivacy.setPadding(dp(4), dp(6), dp(4), 0);
        body.addView(diagnosticsPrivacy);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        View[] inputs = {nameInput, hostInput, portInput, userInput, passwordInput, oldDeviceOnly};
        setInputsEnabled(inputs, false);
        setRadioEnabled(channelOptions, false);
        edit.setOnClickListener(v -> {
            if (!Boolean.TRUE.equals(edit.getTag())) {
                edit.setTag(true);
                edit.setText("Save");
                setInputsEnabled(inputs, true);
                setRadioEnabled(channelOptions, true);
                return;
            }
            String host = hostInput.getText().toString().trim();
            int port;
            try {
                port = Integer.parseInt(portInput.getText().toString().trim());
            } catch (NumberFormatException ex) {
                showToast("กรุณากรอก Media Port เป็นตัวเลข");
                return;
            }
            int selected = selectedChannelCount(channelOptions);
            if (nameInput.getText().toString().trim().isEmpty() || host.isEmpty() || port < 1 || port > 65535 || selected == 0) {
                showToast("ตรวจสอบชื่ออุปกรณ์, IP/Domain, Media Port และจำนวนช่อง");
                return;
            }
            config.deviceName = nameInput.getText().toString().trim();
            config.host = host;
            config.mediaPort = port;
            config.username = userInput.getText().toString().trim();
            config.password = passwordInput.getText().toString();
            config.maxChannels = selected;
            config.onlyOldDevice = oldDeviceOnly.isChecked();
            configStore.save(this, config);
                DiagnosticsLog.setSensitiveValues(config);
                DiagnosticsLog.event(this, "Device settings saved; channels=" + config.maxChannels
                    + "; forcedOldParser=" + config.onlyOldDevice);
            currentChannel = Math.min(currentChannel, config.maxChannels - 1);
            showLiveScreen();
            if (!config.host.isEmpty()) startCurrentChannel();
        });
    }

    private EditText addField(LinearLayout parent, String caption, String value, boolean password) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 0, 0, dp(10));
        TextView text = label(caption);
        row.addView(text, new LinearLayout.LayoutParams(dp(112), -2));
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(value);
        input.setTextSize(16);
        input.setPadding(dp(10), dp(3), dp(10), dp(3));
        input.setBackground(round(Color.rgb(250, 250, 250), dp(4)));
        input.setInputType(password ? 129 : caption.equals("Media Port") ? 2 : 1);
        if (password) input.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
        row.addView(input, new LinearLayout.LayoutParams(0, dp(52), 1));
        parent.addView(row);
        return input;
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(Color.rgb(45, 45, 45));
        view.setTextSize(15);
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private void setInputsEnabled(View[] inputs, boolean enabled) {
        for (View input : inputs) {
            input.setEnabled(enabled);
            input.setFocusable(enabled);
            input.setFocusableInTouchMode(enabled);
            input.setAlpha(enabled ? 1f : 0.78f);
        }
    }

    private void setRadioEnabled(RadioGroup group, boolean enabled) {
        for (int i = 0; i < group.getChildCount(); i++) group.getChildAt(i).setEnabled(enabled);
    }

    private int selectedChannelCount(RadioGroup group) {
        int id = group.getCheckedRadioButtonId();
        if (id == -1) return 0;
        return Integer.parseInt(((RadioButton) group.findViewById(id)).getText().toString());
    }

    private void refreshChannels() {
        channelGrid.removeAllViews();
        for (int i = channelPage * 8; i < Math.min(config.maxChannels, channelPage * 8 + 8); i++) {
            final int channel = i;
            Button button = new Button(this);
            button.setText(String.valueOf(i + 1));
            button.setTextColor(Color.WHITE);
            button.setTextSize(18);
            button.setAllCaps(false);
            button.setPadding(0, 0, 0, 0);
            button.setBackground(round(i == currentChannel ? BLUE : Color.rgb(54, 54, 57), dp(7)));
            button.setOnClickListener(v -> {
                currentChannel = channel;
                cameraTitle.setText(cameraName(channel));
                refreshChannels();
                startCurrentChannel();
            });
            attachChannelSwipe(button);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dp(42);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(dp(4), dp(3), dp(4), dp(3));
            channelGrid.addView(button, params);
        }
    }

    private void attachChannelSwipe(Button button) {
        int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        button.setOnTouchListener(new View.OnTouchListener() {
            private float downX;
            private float downY;
            private boolean horizontalSwipe;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getX();
                        downY = event.getY();
                        horizontalSwipe = false;
                        button.setPressed(true);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float deltaX = event.getX() - downX;
                        float deltaY = event.getY() - downY;
                        if (Math.abs(deltaX) > touchSlop && Math.abs(deltaX) > Math.abs(deltaY)) {
                            horizontalSwipe = true;
                        }
                        button.setPressed(!horizontalSwipe && isTouchInside(button, event));
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (horizontalSwipe) {
                            float swipeDistance = event.getX() - downX;
                            changePage(swipeDistance < 0 ? 1 : -1);
                        } else if (isTouchInside(button, event)) {
                            button.performClick();
                        }
                        button.setPressed(false);
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        horizontalSwipe = false;
                        button.setPressed(false);
                        return true;
                    default:
                        return true;
                }
            }
        });
    }

    private boolean isTouchInside(View view, MotionEvent event) {
        return event.getX() >= 0 && event.getX() < view.getWidth()
                && event.getY() >= 0 && event.getY() < view.getHeight();
    }

    private void changePage(int delta) {
        int pageCount = Math.max(1, (config.maxChannels + 7) / 8);
        channelPage = Math.max(0, Math.min(pageCount - 1, channelPage + delta));
        refreshChannels();
        updatePageControls();
    }

    private void updatePageControls() {
        if (previousPageButton == null || nextPageButton == null) return;
        int pageCount = Math.max(1, (config.maxChannels + 7) / 8);
        previousPageButton.setEnabled(channelPage > 0);
        nextPageButton.setEnabled(channelPage + 1 < pageCount);
        LinearLayout controls = (LinearLayout) previousPageButton.getParent();
        TextView dots = (TextView) controls.getChildAt(1);
        dots.setText(pageCount == 1 ? "•" : channelPage == 0 ? "•  ○" : "○  •");
        if (pageHint != null) {
            pageHint.setVisibility(pageCount > 1 ? View.VISIBLE : View.GONE);
            pageHint.setText(channelPage == 0
                ? "ปัดซ้ายหรือกด › เพื่อเลือกกล้อง 9–16"
                : "ปัดขวาหรือกด ‹ เพื่อกลับไปกล้อง 1–8");
        }
    }

    private void startCurrentChannel() {
        if (config.host.trim().isEmpty()) {
            showDeviceSettings(true);
            return;
        }
        if (!supportsAseeAbi()) {
            DiagnosticsLog.event(this, "Stream blocked: device has no supported 32-bit ARM ABI");
            setStatus("Parser นี้รองรับ native ARM 32-bit เท่านั้น");
            showToast("เครื่องนี้ไม่พบ ABI ARM 32-bit ที่ parser ASee ต้องใช้");
            return;
        }
        startStream(null);
    }

    private boolean supportsAseeAbi() {
        if (Build.VERSION.SDK_INT >= 23) {
            for (String abi : Build.SUPPORTED_32_BIT_ABIS) {
                if (abi.equals("armeabi") || abi.equals("armeabi-v7a")) return true;
            }
            return false;
        }
        return Build.CPU_ABI.startsWith("arm");
    }

    private void stopPlayer() {
        if (streamEngine != null) {
            streamEngine.stop();
            streamEngine = null;
        }
        if (lastFrame != null && !lastFrame.isRecycled()) {
            lastFrame.recycle();
            lastFrame = null;
        }
        if (videoView != null) videoView.setImageDrawable(null);
        isRecording = false;
        if (recordButton != null) recordButton.setText("●\nบันทึก");
        if (statusView != null) setStatus("Stopped");
    }

    private void toggleRecording() {
        if (streamEngine == null) {
            showToast("เริ่มดูกล้องก่อนบันทึก");
            return;
        }
        try {
            if (isRecording) {
                streamEngine.stopRecording();
                isRecording = false;
                recordButton.setText("●\nบันทึก");
                setStatus("Stopped recording");
            } else {
                File folder = new File(getExternalFilesDir(Environment.DIRECTORY_MOVIES), "DVR-old");
                String filename = "CAM" + String.format(Locale.US, "%02d", currentChannel + 1) + "_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".dvr";
                streamEngine.startRecording(new File(folder, filename));
                isRecording = true;
                recordButton.setText("■\nหยุดบันทึก");
                setStatus("Recording • " + cameraName(currentChannel));
            }
        } catch (Exception error) {
            showToast(error.getMessage() == null ? "เริ่มบันทึกไม่ได้" : error.getMessage());
        }
    }

    private void takeSnapshot() {
        if (lastFrame == null || lastFrame.isRecycled()) {
            showToast("เริ่มดูกล้องก่อนถ่ายภาพ");
            return;
        }
        String filename = "CAM" + String.format(Locale.US, "%02d", currentChannel + 1) + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveSnapshotToMediaStore(filename);
            } else {
                saveSnapshotToPublicPictures(filename);
            }
            showToast("บันทึกภาพลงคลังภาพแล้ว: " + filename);
        } catch (Exception error) {
            DiagnosticsLog.event(this, "Snapshot save failed: " + error.getClass().getSimpleName());
            showToast("บันทึกภาพไม่สำเร็จ");
        }
    }

    private void saveSnapshotToMediaStore(String filename) throws IOException {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DVR-old");
        values.put(MediaStore.Images.Media.IS_PENDING, 1);

        Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (imageUri == null) throw new IOException("Could not create gallery image");

        boolean published = false;
        try {
            try (OutputStream stream = getContentResolver().openOutputStream(imageUri)) {
                if (stream == null || !lastFrame.compress(Bitmap.CompressFormat.JPEG, 92, stream)) {
                    throw new IOException("Could not encode gallery image");
                }
            }

            ContentValues publishValues = new ContentValues();
            publishValues.put(MediaStore.Images.Media.IS_PENDING, 0);
            if (getContentResolver().update(imageUri, publishValues, null, null) <= 0) {
                throw new IOException("Could not publish gallery image");
            }
            published = true;
        } finally {
            if (!published) getContentResolver().delete(imageUri, null, null);
        }
    }

    @SuppressWarnings("deprecation")
    private void saveSnapshotToPublicPictures(String filename) throws IOException {
        File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "DVR-old");
        if (!folder.exists() && !folder.mkdirs()) throw new IOException("Could not create Pictures/DVR-old");

        File output = new File(folder, filename);
        try (FileOutputStream stream = new FileOutputStream(output)) {
            if (!lastFrame.compress(Bitmap.CompressFormat.JPEG, 92, stream)) {
                throw new IOException("Could not encode gallery image");
            }
        } catch (IOException error) {
            if (output.exists()) output.delete();
            throw error;
        }
        MediaScannerConnection.scanFile(this, new String[]{output.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
    }

    private void searchPlayback() {
        new AlertDialog.Builder(this).setTitle("ย้อนหลัง")
                .setItems(new String[]{"ค้นหาจาก DVR", "เปิดไฟล์ที่บันทึกในเครื่อง"}, (dialog, selected) -> {
                    if (selected == 0) {
                        if (config.host.trim().isEmpty()) showDeviceSettings(true);
                        else searchRemotePlayback();
                    } else {
                        searchLocalPlayback();
                    }
                }).show();
    }

    private void searchRemotePlayback() {
        java.util.Calendar now = java.util.Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> runPlaybackSearch(year, month + 1, day),
                now.get(java.util.Calendar.YEAR), now.get(java.util.Calendar.MONTH), now.get(java.util.Calendar.DAY_OF_MONTH)).show();
    }

    private void searchLocalPlayback() {
        File folder = new File(getExternalFilesDir(Environment.DIRECTORY_MOVIES), "DVR-old");
        File[] recordings = folder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".dvr"));
        if (recordings == null || recordings.length == 0) {
            showToast("ยังไม่มีไฟล์บันทึกในเครื่อง");
            return;
        }
        java.util.Arrays.sort(recordings, (left, right) -> Long.compare(right.lastModified(), left.lastModified()));
        String[] names = new String[recordings.length];
        for (int i = 0; i < recordings.length; i++) names[i] = recordings[i].getName();
        new AlertDialog.Builder(this).setTitle("ไฟล์บันทึกในเครื่อง")
                .setItems(names, (dialog, selected) -> startStream(null, recordings[selected])).show();
    }

    private void runPlaybackSearch(int year, int month, int day) {
        DiagnosticsLog.event(this, "Remote recording search requested; channel=" + (currentChannel + 1));
        setStatus("Searching recordings…");
        new Thread(() -> {
            List<TVideoFile> searchResults;
            try {
                searchResults = AseeStreamEngine.search(this, config, currentChannel, year, month, day);
            } catch (Exception error) {
                DiagnosticsLog.error(this, "Remote recording search", error, config);
                searchResults = new ArrayList<>();
            }
            List<TVideoFile> files = searchResults;
            runOnUiThread(() -> showPlaybackResults(files));
        }, "DVR-old-search").start();
    }

    private void showPlaybackResults(List<TVideoFile> files) {
        if (files.isEmpty()) {
            DiagnosticsLog.event(this, "Remote recording search returned no files");
            setStatus("No recordings found");
            showToast("ไม่พบไฟล์ย้อนหลัง หรืออุปกรณ์ไม่ตอบสนอง");
            return;
        }
        DiagnosticsLog.event(this, "Remote recording search returned " + files.size() + " files");
        String[] names = new String[files.size()];
        for (int i = 0; i < files.size(); i++) {
            TVideoFile item = files.get(i);
            names[i] = item.FileName == null ? "Recording " + (i + 1) : item.FileName;
        }
        new AlertDialog.Builder(this).setTitle("เลือกไฟล์ย้อนหลัง")
                .setItems(names, (dialog, which) -> {
                    startStream(files.get(which));
                }).show();
    }

    private void startStream(TVideoFile playbackFile) {
        startStream(playbackFile, null);
    }

    private void startStream(TVideoFile playbackFile, File localRecordingFile) {
        String source = localRecordingFile != null ? "local recording" : playbackFile != null ? "remote recording" : "live stream";
        DiagnosticsLog.event(this, "Playback requested; source=" + source + "; channel=" + (currentChannel + 1));
        firstFrameLogged = false;
        stopPlayer();
        setStatus(localRecordingFile == null ? "Connecting • " + cameraName(currentChannel) : "Opening local recording…");
        streamEngine = new AseeStreamEngine(this, config, currentChannel, playbackFile, localRecordingFile, new AseeStreamEngine.Listener() {
            @Override
            public void onState(String message) {
                setStatus(message);
            }

            @Override
            public void onFrame(Bitmap bitmap) {
                if (videoView == null || isFinishing()) {
                    bitmap.recycle();
                    return;
                }
                if (!firstFrameLogged) {
                    firstFrameLogged = true;
                    DiagnosticsLog.event(MainActivity.this, "First decoded video frame displayed");
                }
                Bitmap previous = lastFrame;
                lastFrame = bitmap;
                videoView.setImageBitmap(bitmap);
                if (previous != null && !previous.isRecycled()) previous.recycle();
            }
        });
        streamEngine.start();
    }

    private void updateDeviceStatus() {
        if (config.host.isEmpty()) setStatus("Device not configured");
        else setStatus("Ready • " + config.deviceName + " • " + config.maxChannels + " channels");
    }

    private void setStatus(String text) {
        if (statusView != null) statusView.setText(text);
    }

    private String cameraName(int channel) {
        return "Camera" + String.format(Locale.US, "%02d", channel + 1);
    }

    private TextView createTimestampView() {
        TextView timestamp = new TextView(this);
        timestamp.setText(currentTimestamp());
        timestamp.setTextColor(Color.WHITE);
        timestamp.setTextSize(12);
        timestamp.setPadding(dp(7), dp(4), dp(7), dp(4));
        timestamp.setBackgroundColor(0x88000000);
        return timestamp;
    }

    private String currentTimestamp() {
        return new SimpleDateFormat("dd-MM-yyyy  HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    private Button headerButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setBackground(round(BLUE, dp(8)));
        return button;
    }

    private Button smallNavButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(18);
        button.setPadding(0, 0, 0, 0);
        button.setBackgroundColor(Color.TRANSPARENT);
        return button;
    }

    private Button toolButton(String icon, String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(icon + "\n" + label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setPadding(dp(2), dp(3), dp(2), dp(3));
        button.setBackground(round(Color.rgb(47, 48, 51), dp(4)));
        button.setOnClickListener(listener);
        return button;
    }

    private LinearLayout.LayoutParams weightedButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(58), 1);
        params.setMargins(dp(2), dp(4), dp(2), dp(4));
        return params;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private GradientDrawable gradient(int start, int end) {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{start, end});
        drawable.setCornerRadius(dp(2));
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        uiHandler.removeCallbacks(clockUpdater);
        stopPlayer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (showingLiveScreen && timestampView != null) {
            uiHandler.removeCallbacks(clockUpdater);
            uiHandler.post(clockUpdater);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (showingLiveScreen) showLiveScreen();
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacks(clockUpdater);
        stopPlayer();
        super.onDestroy();
    }
}
