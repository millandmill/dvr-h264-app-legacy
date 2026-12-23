package com.video.h264;

import android.util.Log;
import com.dvrold.viewer.BuildConfig;
import com.video.VideoFrameInfor;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class LysH264Decode implements H264DecodeInterface {
    public static boolean isloadh264;
    private int H264decode = -1;
    private VideoFrameInfor tmpFrameInfor = new VideoFrameInfor();
    private VideoFrameInfor yuvFrameInfor = new VideoFrameInfor();
    private int cpunum = 0;

    public static final native int GetPictureHeight(int i);

    public static final native int GetPictureNum(int i);

    public static final native int GetPictureType(int i);

    public static final native int GetPictureWidth(int i);

    public static final native int L264Decode_DecodeFrame(int i, byte[] bArr, int i2, byte[] bArr2, int i3, int i4);

    public static final native int L264Decode_DecodeFrameEx(int i, byte[] bArr, int i2);

    public static final native int L264Decode_End(int i);

    public static final native int L264Decode_Init();

    public static final native int L264Decode_InitEx(int i);

    public static final native void L264GetYUV(int i, byte[] bArr);

    public static final native int L264YUV2RGB(int i, byte[] bArr, int i2);

    public static final native void YUV2BGR32(int i, byte[] bArr);

    public static final native void YUV2BGR888(int i, byte[] bArr);

    public static final native void YUV2RGB32(int i, byte[] bArr);

    public static final native void YUV2RGB444(int i, byte[] bArr);

    public static final native void YUV2RGB555(int i, byte[] bArr);

    public static final native void YUV2RGB565(int i, byte[] bArr);

    public static final native void YUV2RGB888(int i, byte[] bArr);

    private int getNumCores() {
        try {
            File dir = new File("/sys/devices/system/cpu/");
            File[] files = dir.listFiles(new FileFilter() { // from class: com.video.h264.LysH264Decode.1CpuFilter
                @Override // java.io.FileFilter
                public boolean accept(File pathname) {
                    return Pattern.matches("cpu[0-9]", pathname.getName());
                }
            });
            Log.d("CPU Count: ", "CPU Count: " + files.length);
            return files.length;
        } catch (Exception e) {
            Log.d("CPU Count: ", "CPU Count: Failed.");
            e.printStackTrace();
            return 1;
        }
    }

    static {
        isloadh264 = false;
        if (!isloadh264) {
            try {
                if (BuildConfig.USE_FAST_H264 || IsArmv6Cpu()) {
                    Log.e("user armv6 old decordlib \n", "user armv6 old decordlib \n");
                    System.loadLibrary("LysFastH264Decode");
                } else {
                    Log.e("user armv7 new decordlib \n", "user armv7 new decordlib \n");
                    System.loadLibrary("ffmpeg");
                    System.loadLibrary("LysH264Decode");
                }
                isloadh264 = true;
            } catch (UnsatisfiedLinkError ulink) {
                ulink.printStackTrace();
                Log.e("have no new decord \n", "have no new decord user old decordlib again \n");
                System.loadLibrary("LysFastH264Decode");
                isloadh264 = true;
            }
        } else {
            Log.e("have load decordlib \n", "have load decordlib \n");
        }
    }

    @Override // com.video.h264.H264DecodeInterface
    public VideoFrameInfor DecodeOneFrame(ByteBuffer pInBuffer, int length, ByteBuffer pOutBuffer, int FMT_RGB) {
        int ret = L264Decode_DecodeFrame(this.H264decode, pInBuffer.array(), length, pOutBuffer.array(), FMT_RGB, 0);
        if (ret > 0) {
            this.tmpFrameInfor.DecodeLength = ret;
            this.tmpFrameInfor.VideoWidth = GetPictureWidth(this.H264decode);
            this.tmpFrameInfor.VideoHeight = GetPictureHeight(this.H264decode);
        } else {
            this.tmpFrameInfor.DecodeLength = 0;
            this.tmpFrameInfor.VideoWidth = 0;
            this.tmpFrameInfor.VideoHeight = 0;
        }
        return this.tmpFrameInfor;
    }

    @Override // com.video.h264.H264DecodeInterface
    public void destroy() {
        L264Decode_End(this.H264decode);
    }

    @Override // com.video.h264.H264DecodeInterface
    public int init() {
        try {
            if (this.cpunum == 0) {
                this.cpunum = getNumCores();
            }
            Log.d("init CPU Count: ", "CPU Count: " + this.cpunum);
            this.H264decode = L264Decode_InitEx(this.cpunum);
            return 0;
        } catch (UnsatisfiedLinkError e) {
            e.printStackTrace();
            this.H264decode = L264Decode_Init();
            return 0;
        }
    }

    public int getNativeHandle() {
        return this.H264decode;
    }

    @Override // com.video.h264.H264DecodeInterface
    public int DecodeOneFrameEx(ByteBuffer pInBuffer, int length) {
        int ret = L264Decode_DecodeFrameEx(this.H264decode, pInBuffer.array(), length);
        return ret;
    }

    @Override // com.video.h264.H264DecodeInterface
    public VideoFrameInfor Yuv2Rgb(ByteBuffer pOutBuffer, int FMT_RGB) {
        if (-1 == this.H264decode) {
            this.tmpFrameInfor.VideoWidth = 0;
            this.tmpFrameInfor.VideoHeight = 0;
            this.tmpFrameInfor.DecodeLength = 0;
            Log.d("DecodeOneFrameEx", "-1 == H264decode ");
            return this.tmpFrameInfor;
        }
        L264YUV2RGB(this.H264decode, pOutBuffer.array(), FMT_RGB);
        this.tmpFrameInfor.VideoWidth = GetPictureWidth();
        this.tmpFrameInfor.VideoHeight = GetPictureHeight();
        this.tmpFrameInfor.DecodeLength = this.tmpFrameInfor.VideoWidth * this.tmpFrameInfor.VideoHeight * 2;
        return this.tmpFrameInfor;
    }

    @Override // com.video.h264.H264DecodeInterface
    public int GetPictureHeight() {
        return GetPictureHeight(this.H264decode);
    }

    @Override // com.video.h264.H264DecodeInterface
    public int GetPictureWidth() {
        return GetPictureWidth(this.H264decode);
    }

    public static boolean IsArmv6Cpu() {
        String cpuname = null;
        int cpuindex = 0;
        try {
            InputStream is = new FileInputStream("/proc/cpuinfo");
            InputStreamReader ir = new InputStreamReader(is);
            BufferedReader br = new BufferedReader(ir);
            while (true) {
                try {
                    String line = br.readLine();
                    if (line == null) {
                        break;
                    }
                    String[] pair = line.split(":");
                    if (pair.length == 2) {
                        String key = pair[0].trim();
                        String val = pair[1].trim();
                        if (key.compareTo("Processor") == 0) {
                            String n = "";
                            for (int i = val.indexOf("ARMv") + 4; i < val.length(); i++) {
                                String temp = new StringBuilder(String.valueOf(val.charAt(i))).toString();
                                if (!temp.matches("\\d")) {
                                    break;
                                }
                                n = String.valueOf(n) + temp;
                            }
                            Log.e("Phone Cpu", "Cpu Name is " + val);
                            cpuname = "ARM";
                            if (n.length() != 0) {
                                cpuindex = Integer.parseInt(n);
                            }
                        } else if (key.compareToIgnoreCase("Features") == 0) {
                            if (val.contains("neon")) {
                            }
                        } else if (key.compareToIgnoreCase("model name") == 0) {
                            if (val.contains("Intel")) {
                                cpuname = "INTEL";
                            }
                        } else if (key.compareToIgnoreCase("cpu family") == 0) {
                            cpuindex = Integer.parseInt(val);
                        }
                    }
                } catch (Throwable th) {
                    br.close();
                    ir.close();
                    is.close();
                    throw th;
                }
            }
            br.close();
            ir.close();
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (cpuname != null) {
            Log.e("cpuname \n", "cpuname is " + cpuname + " NO. is " + cpuindex);
            if ("ARM".equals(cpuname) && cpuindex == 6) {
                return true;
            }
        }
        return false;
    }

    @Override // com.video.h264.H264DecodeInterface
    public VideoFrameInfor GetYuv(ByteBuffer pOutBuffer) {
        if (-1 == this.H264decode) {
            this.yuvFrameInfor.VideoWidth = 0;
            this.yuvFrameInfor.VideoHeight = 0;
            this.yuvFrameInfor.DecodeLength = 0;
            Log.d("DecodeOneFrameEx", "-1 == H264decode ");
            return this.yuvFrameInfor;
        }
        L264GetYUV(this.H264decode, pOutBuffer.array());
        this.yuvFrameInfor.VideoWidth = GetPictureWidth();
        this.yuvFrameInfor.VideoHeight = GetPictureHeight();
        this.yuvFrameInfor.DecodeLength = ((this.yuvFrameInfor.VideoWidth * this.yuvFrameInfor.VideoHeight) * 3) / 2;
        return this.yuvFrameInfor;
    }
}
