package com.dvrold.viewer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import com.Player.Source.Date_Time;
import com.Player.Source.TSourceFrame;
import com.Player.Source.TVideoFile;
import com.stream.AllStreamParser;
import com.video.VideoFrameInfor;
import com.video.h264.LysH264Decode;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

final class AseeStreamEngine {
    interface Listener {
        void onState(String message);
        void onFrame(Bitmap bitmap);
    }

    private static final int INPUT_CAPACITY = 1024 * 1024;
    private static final int OUTPUT_CAPACITY = 8 * 1024 * 1024;
    private static final byte[] RECORDING_HEADER = {'D', 'V', 'R', 'O', 'L', 'D', '1', 0};
    private final Context context;
    private final DeviceConfig config;
    private final int channel;
    private final TVideoFile playbackFile;
    private final File localPlaybackFile;
    private final Listener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile boolean running;
    private volatile boolean recording;
    private File recordingFile;
    private DataOutputStream recordingStream;
    private Thread worker;
    private AllStreamParser parser;

    AseeStreamEngine(Context context, DeviceConfig config, int channel, TVideoFile playbackFile, Listener listener) {
        this(context, config, channel, playbackFile, null, listener);
    }

    AseeStreamEngine(Context context, DeviceConfig config, int channel, TVideoFile playbackFile, File localPlaybackFile, Listener listener) {
        this.context = context.getApplicationContext();
        this.config = config;
        this.channel = channel;
        this.playbackFile = playbackFile;
        this.localPlaybackFile = localPlaybackFile;
        this.listener = listener;
    }

    void start() {
        if (worker != null) return;
        running = true;
        worker = new Thread(this::runStream, "DVR-old-channel-" + (channel + 1));
        worker.start();
    }

    synchronized File startRecording(File output) throws Exception {
        if (!running) throw new IllegalStateException("กล้องยังไม่ได้เชื่อมต่อ");
        stopRecording();
        File parent = output.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IllegalStateException("สร้างโฟลเดอร์บันทึกไม่ได้");
        }
        recordingFile = output;
        recordingStream = new DataOutputStream(new java.io.BufferedOutputStream(new java.io.FileOutputStream(output, false)));
        recordingStream.write(RECORDING_HEADER);
        recordingStream.flush();
        recording = true;
        return output;
    }

    synchronized void stopRecording() {
        recording = false;
        if (recordingStream != null) {
            try {
                recordingStream.flush();
                recordingStream.close();
            } catch (Exception ignored) {
            }
            recordingStream = null;
        }
    }

    void stop() {
        running = false;
        stopRecording();
        Thread activeWorker = worker;
        if (activeWorker != null) activeWorker.interrupt();
    }

    File getRecordingFile() {
        return recordingFile;
    }

    static List<TVideoFile> search(Context context, DeviceConfig config, int channel, int year, int month, int day) throws Exception {
        List<TVideoFile> results = new ArrayList<>();
        int selectedParser = parserType(config);
        DiagnosticsLog.event(context, "Remote search: initializing parser type=" + selectedParser + "; channel=" + (channel + 1));
        AllStreamParser searchParser = new AllStreamParser(selectedParser);
        try {
            searchParser.SetCompanyIdentity("");
            searchParser.SetPackageName(context.getPackageName());
            int connected = searchParser.Prepare(config.host, config.mediaPort, config.username, config.password, channel, 1);
            DiagnosticsLog.event(context, "Remote search: Prepare returned " + connected);
            if (connected <= 0) throw new IllegalStateException("เชื่อมต่ออุปกรณ์เพื่อค้นหาย้อนหลังไม่สำเร็จ");

            Date_Time start = makeDate(year, month, day, 0);
            Date_Time end = makeDate(year, month, day, 23);
            int found = searchParser.SearchVideoFile(start, end, channel, 0xFF);
            DiagnosticsLog.event(context, "Remote search: SearchVideoFile returned " + found);
            if (found <= 0) return results;

            for (int i = 0; i < Math.min(found, 300); i++) {
                TVideoFile item = searchParser.GetOneVideoFile();
                if (item == null || item.FileName == null || item.FileName.isEmpty()) break;
                results.add(copyVideoFile(item));
            }
            return results;
        } finally {
            try { searchParser.Stop(); } catch (RuntimeException ignored) { }
            try { searchParser.Cleanup(); } catch (RuntimeException ignored) { }
        }
    }

    private void runStream() {
        LysH264Decode decoder = null;
        ByteBuffer encoded = ByteBuffer.allocate(INPUT_CAPACITY);
        ByteBuffer decoded = ByteBuffer.allocate(OUTPUT_CAPACITY);
        try {
            String mode = localPlaybackFile != null ? "local recording" : playbackFile != null ? "remote recording" : "live stream";
            DiagnosticsLog.event(context, "Stream worker started; mode=" + mode + "; channel=" + (channel + 1));
            if (localPlaybackFile != null) {
                postState("Local playback • " + localPlaybackFile.getName());
                decoder = new LysH264Decode();
                int decoderResult = decoder.init();
                DiagnosticsLog.event(context, "Local decoder init returned " + decoderResult
                    + "; nativeHandle=" + decoder.getNativeHandle());
                playLocalRecording(localPlaybackFile, decoder, decoded);
                return;
            }
            postState("Connecting • Camera" + String.format("%02d", channel + 1));
            int selectedParser = parserType(config);
            DiagnosticsLog.event(context, "Initializing ASee parser; parserType=" + selectedParser
                    + "; forcedOldParser=" + config.onlyOldDevice);
            parser = new AllStreamParser(selectedParser);
            parser.SetCompanyIdentity("");
            parser.SetPackageName(context.getPackageName());
            int prepared = parser.Prepare(config.host, config.mediaPort, config.username, config.password, channel, 1);
            DiagnosticsLog.event(context, "ASee Prepare returned " + prepared);
            if (prepared <= 0) throw new IllegalStateException("ASee parser เชื่อมต่อไม่สำเร็จ (Prepare=" + prepared + ")");

            int started = playbackFile == null ? parser.Play() : parser.Play(playbackFile);
            DiagnosticsLog.event(context, "ASee Play returned " + started);
            if (started <= 0) throw new IllegalStateException("เริ่มสตรีมไม่สำเร็จ (Play=" + started + ")");
            DiagnosticsLog.event(context, "H.264 decoder library=" + (BuildConfig.USE_FAST_H264 ? "fast" : "standard"));
            decoder = new LysH264Decode();
            int decoderResult = decoder.init();
            DiagnosticsLog.event(context, "Remote decoder init returned " + decoderResult
                    + "; nativeHandle=" + decoder.getNativeHandle());
            if (decoder.getNativeHandle() == -1) {
                throw new IllegalStateException("H.264 decoder initialization failed (native handle=-1)");
            }
            postState(playbackFile == null ? "Playing • Camera" + String.format("%02d", channel + 1) : "Playback • Camera" + String.format("%02d", channel + 1));

            int receivedFrames = 0;
            long lastNoFrameLog = System.currentTimeMillis();
            while (running && !Thread.currentThread().isInterrupted()) {
                encoded.clear();
                TSourceFrame frame = parser.GetNextVideoFrame(encoded);
                if (frame == null || frame.iLen <= 0) {
                    long now = System.currentTimeMillis();
                    if (now - lastNoFrameLog >= 10000L) {
                        DiagnosticsLog.event(context, "No encoded video frame received for 10 seconds");
                        lastNoFrameLog = now;
                    }
                    Thread.sleep(8L);
                    continue;
                }
                int length = Math.min(frame.iLen, encoded.capacity());
                if (receivedFrames == 0) {
                    DiagnosticsLog.event(context, "First encoded frame received; encoding=" + frame.EncodeType
                            + "; frameKind=" + frame.Framekind + "; param1=" + frame.nParam1
                            + "; param2=" + frame.nParam2 + "; bytes=" + length
                            + "; reportedLength=" + frame.iLen + "; prefix=" + hexPrefix(encoded, length));
                }
                receivedFrames++;
                byte[] frameData = new byte[length];
                encoded.position(0);
                encoded.get(frameData, 0, length);
                frame.iData = frameData;
                writeRecordingFrame(frameData, frame.EncodeType);

                Bitmap bitmap = decodeFrame(frameData, length, frame.EncodeType, decoder, decoded);
                if (bitmap != null) {
                    postFrame(bitmap);
                } else if (receivedFrames == 1) {
                    DiagnosticsLog.event(context, "First encoded frame produced no decoded bitmap");
                }
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (Throwable error) {
            DiagnosticsLog.error(context, "Stream worker", error, config);
            if (running) postState(error.getMessage() == null ? "Parser/decoder error" : error.getMessage());
        } finally {
            running = false;
            DiagnosticsLog.event(context, "Stream worker stopped");
            stopRecording();
            if (decoder != null) {
                try { decoder.destroy(); } catch (Throwable ignored) { }
            }
            if (parser != null) {
                try { parser.Stop(); } catch (Throwable ignored) { }
                try { parser.Cleanup(); } catch (Throwable ignored) { }
                parser = null;
            }
            worker = null;
        }
    }

    private void playLocalRecording(File file, LysH264Decode decoder, ByteBuffer decoded) throws Exception {
        try (DataInputStream input = new DataInputStream(new java.io.BufferedInputStream(new FileInputStream(file)))) {
            byte[] header = new byte[RECORDING_HEADER.length];
            input.readFully(header);
            if (!java.util.Arrays.equals(header, RECORDING_HEADER)) {
                throw new IllegalStateException("ไฟล์ DVR-old ไม่รู้จัก");
            }
            long previousTimestamp = -1;
            while (running && !Thread.currentThread().isInterrupted()) {
                int length;
                try {
                    length = input.readInt();
                } catch (EOFException done) {
                    break;
                }
                int encoding = input.readInt();
                long timestamp = input.readLong();
                if (length <= 0 || length > INPUT_CAPACITY) throw new IllegalStateException("ข้อมูลเฟรมในไฟล์เสียหาย");
                byte[] frame = new byte[length];
                input.readFully(frame);
                Bitmap bitmap = decodeFrame(frame, length, encoding, decoder, decoded);
                if (bitmap != null) postFrame(bitmap);
                if (previousTimestamp >= 0) {
                    long delay = Math.max(0, Math.min(150, timestamp - previousTimestamp));
                    if (delay > 0) Thread.sleep(delay);
                }
                previousTimestamp = timestamp;
            }
        }
        postState("Local playback ended");
    }

    private Bitmap decodeFrame(byte[] frame, int length, int encoding, LysH264Decode decoder, ByteBuffer decoded) {
        if (encoding == 2 || encoding == 3) {
            return BitmapFactory.decodeByteArray(frame, 0, length);
        }
        decoded.clear();
        VideoFrameInfor info = decoder.DecodeOneFrame(ByteBuffer.wrap(frame), length, decoded, 1);
        if (info == null || info.DecodeLength <= 0 || info.VideoWidth <= 0 || info.VideoHeight <= 0) return null;
        int required = info.VideoWidth * info.VideoHeight * 2;
        if (required > decoded.capacity()) return null;
        decoded.position(0);
        Bitmap bitmap = Bitmap.createBitmap(info.VideoWidth, info.VideoHeight, Bitmap.Config.RGB_565);
        decoded.limit(required);
        bitmap.copyPixelsFromBuffer(decoded);
        return bitmap;
    }

    private static String hexPrefix(ByteBuffer buffer, int length) {
        StringBuilder result = new StringBuilder();
        int count = Math.min(length, 16);
        for (int i = 0; i < count; i++) {
            if (i > 0) result.append(' ');
            result.append(String.format(java.util.Locale.US, "%02X", buffer.get(i)));
        }
        return result.toString();
    }

    private synchronized void writeRecordingFrame(byte[] frame, int encoding) {
        if (!recording || recordingStream == null) return;
        try {
            recordingStream.writeInt(frame.length);
            recordingStream.writeInt(encoding);
            recordingStream.writeLong(System.currentTimeMillis());
            recordingStream.write(frame);
        } catch (Exception error) {
            stopRecording();
            postState("หยุดบันทึก: " + error.getMessage());
        }
    }

    private void postState(String message) {
        mainHandler.post(() -> listener.onState(message));
    }

    private void postFrame(Bitmap bitmap) {
        mainHandler.post(() -> listener.onFrame(bitmap));
    }

    private static Date_Time makeDate(int year, int month, int day, int hour) {
        Date_Time value = new Date_Time();
        value.year = (short) year;
        value.month = (short) month;
        value.day = (byte) day;
        value.hour = (byte) hour;
        value.minute = 0;
        value.second = 0;
        value.minsecond = 0;
        return value;
    }

    private static int parserType(DeviceConfig config) {
        if (config.onlyOldDevice) return 0;
        switch (config.mediaPort) {
            case 34567: return 4;
            case 37777: return 7;
            case 8000: return 8;
            case 8101: return 2;
            case 5800: return 29;
            default: return 0;
        }
    }

    private static TVideoFile copyVideoFile(TVideoFile source) {
        TVideoFile copy = new TVideoFile();
        copy.Channel = source.Channel;
        copy.FileName = source.FileName;
        copy.eday = source.eday;
        copy.ehour = source.ehour;
        copy.eminute = source.eminute;
        copy.emonth = source.emonth;
        copy.esecond = source.esecond;
        copy.eyear = source.eyear;
        copy.nFileSize = source.nFileSize;
        copy.nFileType = source.nFileType;
        copy.nParam1 = source.nParam1;
        copy.nParam2 = source.nParam2;
        copy.sday = source.sday;
        copy.shour = source.shour;
        copy.sminute = source.sminute;
        copy.smonth = source.smonth;
        copy.ssecond = source.ssecond;
        copy.syear = source.syear;
        return copy;
    }
}
