package com.stream;

import android.util.Log;
import com.Player.Source.Date_Time;
import com.Player.Source.TAlarmFrame;
import com.Player.Source.TAlarmSetInfo;
import com.Player.Source.TDeviceInfor_HBGK;
import com.Player.Source.TDeviceInfor_SHTL;
import com.Player.Source.TDvrInfoSetting;
import com.Player.Source.TGprsFrame_SHTL;
import com.Player.Source.TLAlarmInfo;
import com.Player.Source.TLHistoryGPSData_SHTL;
import com.Player.Source.TLWebAlarmInfo;
import com.Player.Source.TMp4FileInfo;
import com.Player.Source.TNetEMailInfo;
import com.Player.Source.TNetworkParmInfo;
import com.Player.Source.TParserurl_HBGK;
import com.Player.Source.TPushSyncResult;
import com.Player.Source.TSDCardStorageInfo;
import com.Player.Source.TSourceFrame;
import com.Player.Source.TStorageSnapInfo;
import com.Player.Source.TStorageSnapItemInfo;
import com.Player.Source.TSystemTime;
import com.Player.Source.TSystermInfo;
import com.Player.Source.TVideoFile;
import com.Player.Source.TWifiParmInfo;
import java.nio.ByteBuffer;

/* JADX INFO: loaded from: classes.dex */
public class AllStreamParser {
    public static boolean isloadAllStreamParser;
    private long allStreamParser;
    public TAlarmFrame tempAlarmFrame;
    public TAlarmSetInfo tempAlarmSetInfo;
    public TSourceFrame tempAudioSourceFrame;
    public TDvrInfoSetting tempDvrInfoSetting;
    public TLHistoryGPSData_SHTL tempHistoryGPSData_SHTL;
    public TMp4FileInfo tempMp4FileInfo;
    public TNetEMailInfo tempNetEMailInfo;
    public TNetworkParmInfo tempNetworkParmInfo;
    public TPushSyncResult tempPushSyncResult;
    public TPushSyncResult tempPushSyncResult2;
    public TSDCardStorageInfo tempSDCardStorageInfo;
    public TStorageSnapInfo tempStorageSnapInfo;
    public TStorageSnapItemInfo tempStorageSnapItemInfo;
    public TStorageSnapInfo tempStorageSnapVideoInfo;
    public TSystemTime tempSystemTime;
    public TSystermInfo tempSystermInfo;
    public TDeviceInfor_SHTL tempTDeviceInfor_SHTL;
    public TDeviceInfor_SHTL tempTDeviceInfor_SHTL2;
    public TDeviceInfor_SHTL tempTDeviceInfor_fxcam;
    public TGprsFrame_SHTL tempTGprsFrame_SHTL;
    public TLAlarmInfo tempTLAlarmInfo;
    public TLWebAlarmInfo tempTLWebAlarmInfo;
    public TVideoFile tempVideoFile;
    public TSourceFrame tempVideoSourceFrame;
    public TWifiParmInfo tempWifiParmInfo;
    public TDeviceInfor_HBGK tmepTDeviceInfor_HBGK;
    public TParserurl_HBGK tmepTParserurl_HBGK;

    private static native int AddDevToServer(long j, TDeviceInfor_HBGK tDeviceInfor_HBGK, String str, int i, int i2);

    private static native int ClearAllSDCard(long j);

    private static native void Close232Comm(long j);

    private static native void Close485Comm(long j);

    private static native void CloseAlarm(long j, int i);

    private static native int CloseAudio(long j);

    private static native int ControlMp4PlaySpeed(long j, int i);

    private static native int DefaultConfig(long j);

    private static native void Destroy(long j);

    private static native TPushSyncResult DoPushDisable(long j, String str, String str2, String str3, String str4, TPushSyncResult tPushSyncResult);

    private static native TPushSyncResult DoPushEnable(long j, String str, String str2, String str3, TPushSyncResult tPushSyncResult);

    private static native int GetAlarmInputStatus(long j, ByteBuffer byteBuffer);

    private static native int GetAlarmOutStatus(long j);

    private static native int GetAlarmServerStatus(long j);

    private static native TAlarmSetInfo GetAlarmSetInfo(long j, int i, int i2, TAlarmSetInfo tAlarmSetInfo);

    private static native int GetAllChannelName(long j);

    private static native int GetAudioFrameLeft(long j);

    private static native int GetCameraListByGroupID(long j, String str);

    private static native int GetChannelNum(long j);

    private static native int GetCheckParser(String str, int i, String str2, String str3);

    private static native int GetCurDevList(long j, String str, int i, String str2, String str3, int i2);

    private static native TParserurl_HBGK GetDealWithURL(long j, String str, TParserurl_HBGK tParserurl_HBGK, int i);

    private static native TWifiParmInfo GetDefaultWifi(long j, TWifiParmInfo tWifiParmInfo);

    private static native int GetDeviceSetting(long j);

    private static native int GetDeviceSettingEx(long j, int i, int i2);

    private static native int GetGPSHistoryInfoCmd(long j, String str, Date_Time date_Time, Date_Time date_Time2, int i, int i2, String str2, int i3);

    private static native String GetLSupportVideoBitrate(int i);

    private static native int GetLoginStatus(long j);

    private static native TMp4FileInfo GetMp4FileInfo(TMp4FileInfo tMp4FileInfo, String str);

    private static native int GetNatNetworkStatus(long j);

    private static native int GetNatProxy(long j);

    private static native TNetEMailInfo GetNetEMailInfo(long j, TNetEMailInfo tNetEMailInfo);

    private static native TNetworkParmInfo GetNetworkParmInfo(long j, TNetworkParmInfo tNetworkParmInfo);

    private static native TLAlarmInfo GetNextAlarmInfor(long j, TLAlarmInfo tLAlarmInfo);

    private static native TDeviceInfor_SHTL GetNextCamera(long j, TDeviceInfor_SHTL tDeviceInfor_SHTL);

    private static native TDeviceInfor_SHTL GetNextDevOnlineInfo(long j, TDeviceInfor_SHTL tDeviceInfor_SHTL);

    private static native TDeviceInfor_SHTL GetNextDevice(long j, TDeviceInfor_SHTL tDeviceInfor_SHTL);

    private static native TGprsFrame_SHTL GetNextGpsInfo(long j, TGprsFrame_SHTL tGprsFrame_SHTL);

    private static native TLHistoryGPSData_SHTL GetNextHistoryGPS(long j, TLHistoryGPSData_SHTL tLHistoryGPSData_SHTL);

    private static native TDeviceInfor_HBGK GetNextStreamDev(long j, TDeviceInfor_HBGK tDeviceInfor_HBGK, int i);

    private static native TLWebAlarmInfo GetNextWebAlarmInfor(long j, TLWebAlarmInfo tLWebAlarmInfo);

    private static native TWifiParmInfo GetNextWifi(long j, TWifiParmInfo tWifiParmInfo);

    private static native TAlarmFrame GetOneAlarm(long j, TAlarmFrame tAlarmFrame);

    private static native TSourceFrame GetOneAudioFrame(long j, ByteBuffer byteBuffer, TSourceFrame tSourceFrame);

    private static native TDvrInfoSetting GetOneChanelInfo(long j, TDvrInfoSetting tDvrInfoSetting);

    private static native String GetOneChannelName(int i);

    private static native TSourceFrame GetOneFrame(long j, ByteBuffer byteBuffer, TSourceFrame tSourceFrame);

    private static native TVideoFile GetOneVideoFile(long j, TVideoFile tVideoFile);

    private static native String GetP2PorDDNSServer(long j, String str);

    private static native int GetPPTStatus(long j);

    private static native String GetRSupportVideoBitrate(int i);

    private static native TSDCardStorageInfo GetSDCardStorageInfo(long j, TSDCardStorageInfo tSDCardStorageInfo);

    private static native int GetSearchWifiList(long j);

    private static native int GetStatus(long j);

    private static native TStorageSnapInfo GetStorRecordInfo(long j, int i, TStorageSnapInfo tStorageSnapInfo);

    private static native TStorageSnapInfo GetStorSnapInfo(long j, int i, TStorageSnapInfo tStorageSnapInfo);

    private static native TStorageSnapItemInfo GetStorageSnapItem(int i, int i2, TStorageSnapItemInfo tStorageSnapItemInfo);

    private static native String GetStreamValue(long j, int i, int i2, int i3, int i4);

    private static native TSystemTime GetSystemTimeInfo(long j, TSystemTime tSystemTime);

    private static native TSystermInfo GetSystermInfo(long j, TSystermInfo tSystermInfo);

    private static native TDeviceInfor_HBGK GetVVGNChannelNum(long j, String str, TDeviceInfor_HBGK tDeviceInfor_HBGK, int i);

    private static native int GetVideoFrameLeft(long j);

    private static native int GetVideoQuarity(long j);

    private static native int GetWebAlarmData(long j, String str, Date_Time date_Time, Date_Time date_Time2, int i, String str2, int i2, int i3, int i4);

    private static native int InitNatClient(long j, String str, int i, String str2);

    private static native long Initialize(int i);

    private static native void Open232Comm(long j);

    private static native void Open485Comm(long j);

    private static native int OpenAudio(long j);

    private static native int Pause(long j);

    private static native int Play(long j);

    private static native int PlayBackByTime(long j, Date_Time date_Time, Date_Time date_Time2);

    private static native int PlayVideoFile(long j, TVideoFile tVideoFile);

    private static native int Prepare(long j, String str, int i, String str2, String str3, int i2, int i3);

    private static native int Preparev2(long j, String str, int i, String str2, String str3, int i2, int i3, String str4);

    private static native int RebootDevice(long j);

    private static native void ReleaseClient();

    private static native int Resume(long j);

    private static native int SearchVideoFile(long j, Date_Time date_Time, Date_Time date_Time2, int i, int i2);

    private static native int Seek(long j, Date_Time date_Time);

    private static native int Send232Data(long j, byte[] bArr, int i);

    private static native int Send232DataEx(long j, byte[] bArr, int i, ByteBuffer byteBuffer);

    private static native int Send485Data(long j, byte[] bArr, int i);

    private static native int SendCmdToGetKeyFrame(long j);

    private static native int SendPPTAudio(long j, byte[] bArr, int i, int i2);

    private static native void Set232Comm(long j, int i, int i2);

    private static native void Set485Comm(long j, int i, int i2);

    private static native int SetAlarmInput(long j, int i, int i2);

    private static native int SetAlarmOut(long j, int i);

    private static native int SetAlarmServer(long j, int i);

    private static native int SetAlarmSetInfo(long j, int i, int i2, TAlarmSetInfo tAlarmSetInfo);

    private static native void SetCompanyIdentity(long j, String str);

    private static native int SetDefaultWifi(long j, TWifiParmInfo tWifiParmInfo);

    private static native int SetDeviceSetting(long j, TDvrInfoSetting tDvrInfoSetting);

    private static native int SetGpsxyData(long j, ByteBuffer byteBuffer, ByteBuffer byteBuffer2);

    private static native int SetNetEMailInfo(long j, TNetEMailInfo tNetEMailInfo);

    private static native int SetNetPPPoE(long j, int i);

    private static native int SetNetworkParmInfo(long j, TNetworkParmInfo tNetworkParmInfo);

    private static native void SetP2PorDDNSServer(long j, String str);

    private static native void SetPackageName(long j, String str);

    private static native void SetPtzCmd(long j, int i, int i2, int i3);

    private static native void SetPtzCmdEx(long j, int i, int i2, int i3);

    private static native int SetSDCardStorageInfo(long j, TSDCardStorageInfo tSDCardStorageInfo);

    private static native int SetStorRecordInfo(long j, int i, TStorageSnapInfo tStorageSnapInfo);

    private static native int SetStorSnapInfo(long j, int i, TStorageSnapInfo tStorageSnapInfo);

    private static native int SetStorageSnapItem(int i, int i2, TStorageSnapItemInfo tStorageSnapItemInfo);

    private static native int SetSystemTimeInfo(long j, TSystemTime tSystemTime);

    private static native int SetVideoQuarity(long j, int i);

    private static native int StartPPtTalk(long j);

    private static native void Stop(long j);

    private static native int StopPPtTalk(long j);

    private static native int SwitchChannel(long j, int i);

    private static native int SynSysTime(long j);

    private static native int SynSysTimeEx(long j, int i, int i2, int i3, int i4, int i5, int i6);

    private static native int isSupportZeroChannel(long j);

    static {
        isloadAllStreamParser = false;
        try {
            if (!isloadAllStreamParser) {
                System.loadLibrary("ffmpeg");
                System.loadLibrary("AllStreamParser");
                Log.e("System.loadLibrary AllStreamParser \n", "System.loadLibrary AllStreamParser \n");
                isloadAllStreamParser = true;
            } else {
                Log.e("have load AllStreamParserlib \n", "have load AllStreamParserlib \n");
            }
        } catch (UnsatisfiedLinkError ulink) {
            System.loadLibrary("AllStreamParser");
            Log.i("HVnative====", "Can not load library");
            ulink.printStackTrace();
        }
    }

    public AllStreamParser(int StreamParserType) {
        this.allStreamParser = 0L;
        this.tempAlarmFrame = null;
        this.tempVideoFile = null;
        this.tempVideoSourceFrame = null;
        this.tempAudioSourceFrame = null;
        this.tempTDeviceInfor_SHTL = null;
        this.tempTDeviceInfor_SHTL2 = null;
        this.tempHistoryGPSData_SHTL = null;
        this.tempTDeviceInfor_fxcam = null;
        this.tempTGprsFrame_SHTL = null;
        this.tempDvrInfoSetting = null;
        this.tempPushSyncResult = null;
        this.tempPushSyncResult2 = null;
        this.tempWifiParmInfo = null;
        this.tempNetworkParmInfo = null;
        this.tempSystermInfo = null;
        this.tempAlarmSetInfo = null;
        this.tempNetEMailInfo = null;
        this.tempStorageSnapInfo = null;
        this.tempStorageSnapVideoInfo = null;
        this.tempSDCardStorageInfo = null;
        this.tempStorageSnapItemInfo = null;
        this.tempMp4FileInfo = null;
        this.tempSystemTime = null;
        this.tmepTDeviceInfor_HBGK = null;
        this.tmepTParserurl_HBGK = null;
        this.tempTLAlarmInfo = null;
        this.tempTLWebAlarmInfo = null;
        this.allStreamParser = Initialize(StreamParserType);
    }

    public AllStreamParser() {
        this.allStreamParser = 0L;
        this.tempAlarmFrame = null;
        this.tempVideoFile = null;
        this.tempVideoSourceFrame = null;
        this.tempAudioSourceFrame = null;
        this.tempTDeviceInfor_SHTL = null;
        this.tempTDeviceInfor_SHTL2 = null;
        this.tempHistoryGPSData_SHTL = null;
        this.tempTDeviceInfor_fxcam = null;
        this.tempTGprsFrame_SHTL = null;
        this.tempDvrInfoSetting = null;
        this.tempPushSyncResult = null;
        this.tempPushSyncResult2 = null;
        this.tempWifiParmInfo = null;
        this.tempNetworkParmInfo = null;
        this.tempSystermInfo = null;
        this.tempAlarmSetInfo = null;
        this.tempNetEMailInfo = null;
        this.tempStorageSnapInfo = null;
        this.tempStorageSnapVideoInfo = null;
        this.tempSDCardStorageInfo = null;
        this.tempStorageSnapItemInfo = null;
        this.tempMp4FileInfo = null;
        this.tempSystemTime = null;
        this.tmepTDeviceInfor_HBGK = null;
        this.tmepTParserurl_HBGK = null;
        this.tempTLAlarmInfo = null;
        this.tempTLWebAlarmInfo = null;
    }

    public void Cleanup() {
        Destroy(this.allStreamParser);
    }

    public void ReleaseIdleClient() {
        ReleaseClient();
    }

    public int Play() {
        return Play(this.allStreamParser);
    }

    public int Play(TVideoFile myVideoFile) {
        return PlayVideoFile(this.allStreamParser, myVideoFile);
    }

    public void Open485Comm() {
        Open485Comm(this.allStreamParser);
    }

    public void Close485Comm() {
        Close485Comm(this.allStreamParser);
    }

    public void Open232Comm() {
        Open232Comm(this.allStreamParser);
    }

    public void Close232Comm() {
        Close232Comm(this.allStreamParser);
    }

    public void Set232Comm(int baudrate, int databit) {
        Set232Comm(this.allStreamParser, baudrate, databit);
    }

    public void Set485Comm(int baudrate, int databit) {
        Set485Comm(this.allStreamParser, baudrate, databit);
    }

    public int Send232Data(ByteBuffer pInBuffer, int length) {
        return Send232Data(this.allStreamParser, pInBuffer.array(), length);
    }

    public int Send232DataEx(ByteBuffer pInBuffer, int length, ByteBuffer pOutBuffer) {
        return Send232DataEx(this.allStreamParser, pInBuffer.array(), length, pOutBuffer);
    }

    public int Send485Data(ByteBuffer pInBuffer, int length) {
        return Send485Data(this.allStreamParser, pInBuffer.array(), length);
    }

    public int SendPPTAudio(ByteBuffer pInBuffer, int length, int isEncode) {
        return SendPPTAudio(this.allStreamParser, pInBuffer.array(), length, isEncode);
    }

    public int StartPPtTalk() {
        return StartPPtTalk(this.allStreamParser);
    }

    public int StopPPtTalk() {
        return StopPPtTalk(this.allStreamParser);
    }

    public int Seek(Date_Time seektime) {
        return Seek(this.allStreamParser, seektime);
    }

    public void Stop() {
        this.tempAlarmFrame = null;
        this.tempVideoFile = null;
        this.tempVideoSourceFrame = null;
        this.tempAudioSourceFrame = null;
        this.tempTDeviceInfor_SHTL = null;
        this.tempTDeviceInfor_SHTL2 = null;
        this.tempHistoryGPSData_SHTL = null;
        this.tempTDeviceInfor_fxcam = null;
        this.tempTGprsFrame_SHTL = null;
        this.tempDvrInfoSetting = null;
        this.tempPushSyncResult = null;
        this.tempPushSyncResult2 = null;
        this.tempWifiParmInfo = null;
        this.tempNetworkParmInfo = null;
        this.tempSystermInfo = null;
        this.tempAlarmSetInfo = null;
        this.tempNetEMailInfo = null;
        this.tempStorageSnapInfo = null;
        this.tempStorageSnapVideoInfo = null;
        this.tempSDCardStorageInfo = null;
        this.tempStorageSnapItemInfo = null;
        this.tempMp4FileInfo = null;
        this.tempSystemTime = null;
        this.tmepTDeviceInfor_HBGK = null;
        this.tmepTParserurl_HBGK = null;
        Stop(this.allStreamParser);
    }

    public int GetCheckParserID(String server, int port, String username, String password) {
        return GetCheckParser(server, port, username, password);
    }

    public int Prepare(String serverip, int port, String username, String password, int channelID, int StreamType) {
        return Prepare(this.allStreamParser, serverip, port, username, password, channelID, StreamType);
    }

    public int Prepare(String serverip, int port, String username, String password, int channelID, int StreamType, String tmpmobileflag) {
        return Preparev2(this.allStreamParser, serverip, port, username, password, channelID, StreamType, tmpmobileflag);
    }

    public int InitNatClient(String serverip, int StreamTpye, String tmpmobileflag) {
        return InitNatClient(this.allStreamParser, serverip, StreamTpye, tmpmobileflag);
    }

    public void SetCompanyIdentity(String companyIdentity) {
        SetCompanyIdentity(this.allStreamParser, companyIdentity);
        SetPackageName(this.allStreamParser, companyIdentity);
    }

    public int GetStatus() {
        return GetStatus(this.allStreamParser);
    }

    public int GetLoginStatus() {
        return GetLoginStatus(this.allStreamParser);
    }

    public int GetPPTStatus() {
        return GetPPTStatus(this.allStreamParser);
    }

    public int RebootDevice() {
        return RebootDevice(this.allStreamParser);
    }

    public int GetVideoFrameLeft() {
        return GetVideoFrameLeft(this.allStreamParser);
    }

    public int GetAudioFrameLeft() {
        return GetAudioFrameLeft(this.allStreamParser);
    }

    public int GetChannelNum() {
        return GetChannelNum(this.allStreamParser);
    }

    public int SwitchChannel(int destchannel) {
        return SwitchChannel(this.allStreamParser, destchannel);
    }

    public int GetDeviceSetting() {
        return GetDeviceSetting(this.allStreamParser);
    }

    public int GetDeviceSettingEx(int Channel, int RecordType) {
        return GetDeviceSettingEx(this.allStreamParser, Channel, RecordType);
    }

    public void SetPtzCmd(int PtzCmd, int PtzData, int ChannelID) {
        SetPtzCmd(this.allStreamParser, PtzCmd, PtzData, ChannelID);
    }

    public void SetPtzCmdEx(int PtzCmd, int PtzData, int ChannelID) {
        SetPtzCmdEx(this.allStreamParser, PtzCmd, PtzData, ChannelID);
    }

    public int SetDeviceSetting(TDvrInfoSetting myDvrInfoSeting) {
        return SetDeviceSetting(this.allStreamParser, myDvrInfoSeting);
    }

    public TDvrInfoSetting GetOneDeviceSetting() {
        if (this.tempDvrInfoSetting == null) {
            this.tempDvrInfoSetting = new TDvrInfoSetting();
        }
        return GetOneChanelInfo(this.allStreamParser, this.tempDvrInfoSetting);
    }

    public String GetSubSupportVideoBitrate(int Supportvidesize) {
        return GetLSupportVideoBitrate(Supportvidesize);
    }

    public String GetMainSupportVideoBitrate(int Supportvidesize) {
        return GetRSupportVideoBitrate(Supportvidesize);
    }

    public TSourceFrame GetNextVideoFrame(ByteBuffer pOutBuffer) {
        if (this.tempVideoSourceFrame == null) {
            this.tempVideoSourceFrame = new TSourceFrame();
        }
        return GetOneFrame(this.allStreamParser, pOutBuffer, this.tempVideoSourceFrame);
    }

    public TSourceFrame GetNextAudioFrame(ByteBuffer pOutBuffer) {
        if (this.tempAudioSourceFrame == null) {
            this.tempAudioSourceFrame = new TSourceFrame();
        }
        return GetOneAudioFrame(this.allStreamParser, pOutBuffer, this.tempAudioSourceFrame);
    }

    public TGprsFrame_SHTL GetNextGpsInfo() {
        if (this.tempTGprsFrame_SHTL == null) {
            this.tempTGprsFrame_SHTL = new TGprsFrame_SHTL();
        }
        return GetNextGpsInfo(this.allStreamParser, this.tempTGprsFrame_SHTL);
    }

    public TDeviceInfor_SHTL GetNextDevice() {
        if (this.tempTDeviceInfor_SHTL == null) {
            this.tempTDeviceInfor_SHTL = new TDeviceInfor_SHTL();
        }
        return GetNextDevice(this.allStreamParser, this.tempTDeviceInfor_SHTL);
    }

    public TDeviceInfor_SHTL GetNextDevOnlineInfo() {
        if (this.tempTDeviceInfor_SHTL2 == null) {
            this.tempTDeviceInfor_SHTL2 = new TDeviceInfor_SHTL();
        }
        return GetNextDevOnlineInfo(this.allStreamParser, this.tempTDeviceInfor_SHTL2);
    }

    public TAlarmFrame GetOneAlarm() {
        if (this.tempAlarmFrame == null) {
            this.tempAlarmFrame = new TAlarmFrame();
        }
        return GetOneAlarm(this.allStreamParser, this.tempAlarmFrame);
    }

    public TVideoFile GetOneVideoFile() {
        if (this.tempVideoFile == null) {
            this.tempVideoFile = new TVideoFile();
        }
        return GetOneVideoFile(this.allStreamParser, this.tempVideoFile);
    }

    public int SearchVideoFile(Date_Time StartTime, Date_Time EndTime, int Channel, int FileType) {
        return SearchVideoFile(this.allStreamParser, StartTime, EndTime, Channel, FileType);
    }

    public int Pause() {
        return Pause(this.allStreamParser);
    }

    public int Resume() {
        return Resume(this.allStreamParser);
    }

    public int SetNetPPPoE(int PortParam) {
        return SetNetPPPoE(this.allStreamParser, PortParam);
    }

    public void SetP2PorDDNSServer(String TempDdnsServer) {
        SetP2PorDDNSServer(this.allStreamParser, TempDdnsServer);
    }

    public String GetP2PorDDNSServer(String TempDeviceudid) {
        return GetP2PorDDNSServer(this.allStreamParser, TempDeviceudid);
    }

    public int SynSysTime() {
        return SynSysTime(this.allStreamParser);
    }

    public int SynSysTimeEx(int nYear, int nMonth, int nDay, int nHour, int Minute, int Second) {
        return SynSysTimeEx(this.allStreamParser, nYear, nMonth, nDay, nHour, Minute, Second);
    }

    public int GetGPSHistoryInfoCmd(String BusNo, Date_Time Starttimeobj, Date_Time Endtimeobj, int pageNum, int count, String MoveIp, int MovePort) {
        return GetGPSHistoryInfoCmd(this.allStreamParser, BusNo, Starttimeobj, Endtimeobj, pageNum, count, MoveIp, MovePort);
    }

    public TLHistoryGPSData_SHTL GetNextHistoryGPS() {
        if (this.tempHistoryGPSData_SHTL == null) {
            this.tempHistoryGPSData_SHTL = new TLHistoryGPSData_SHTL();
        }
        return GetNextHistoryGPS(this.allStreamParser, this.tempHistoryGPSData_SHTL);
    }

    public TLAlarmInfo GetNextAlarmInfor() {
        if (this.tempTLAlarmInfo == null) {
            this.tempTLAlarmInfo = new TLAlarmInfo();
        }
        return GetNextAlarmInfor(this.allStreamParser, this.tempTLAlarmInfo);
    }

    public int GetWebAlarmData(String BusNo, Date_Time Starttimeobj, Date_Time Endtimeobj, int alrameType, String MoveIp, int MovePort, int pageNum, int ct) {
        return GetWebAlarmData(this.allStreamParser, BusNo, Starttimeobj, Endtimeobj, alrameType, MoveIp, MovePort, pageNum, ct);
    }

    public TLWebAlarmInfo GetNextWebAlarmInfor() {
        if (this.tempTLWebAlarmInfo == null) {
            this.tempTLWebAlarmInfo = new TLWebAlarmInfo();
        }
        return GetNextWebAlarmInfor(this.allStreamParser, this.tempTLWebAlarmInfo);
    }

    public TStorageSnapInfo GetStorSnapInfo(int channel) {
        if (this.tempStorageSnapInfo == null) {
            this.tempStorageSnapInfo = new TStorageSnapInfo();
        }
        TStorageSnapInfo m_StorageSnapInfo = GetStorSnapInfo(this.allStreamParser, channel, this.tempStorageSnapInfo);
        if (m_StorageSnapInfo != null) {
            for (int i = 0; i < 7; i++) {
                for (int j = 0; j < 4; j++) {
                    TStorageSnapItemInfo m_StorageSnapItemInfo = GetStorageSnapItem(i, j);
                    m_StorageSnapInfo.m_StorageSnapItem[i][j] = new TStorageSnapItemInfo();
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].starttime = m_StorageSnapItemInfo.starttime;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].endtime = m_StorageSnapItemInfo.endtime;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].bnormal = m_StorageSnapItemInfo.bnormal;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].balarm = m_StorageSnapItemInfo.balarm;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].bdetech = m_StorageSnapItemInfo.bdetech;
                }
            }
        }
        return m_StorageSnapInfo;
    }

    public int SetStorSnapInfo(int channel, TStorageSnapInfo TempStorageSnapInfo) {
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 4; j++) {
                SetStorageSnapItem(i, j, TempStorageSnapInfo.m_StorageSnapItem[i][j]);
            }
        }
        return SetStorSnapInfo(this.allStreamParser, channel, TempStorageSnapInfo);
    }

    public TStorageSnapInfo GetStorRecordInfo(int channel) {
        if (this.tempStorageSnapVideoInfo == null) {
            this.tempStorageSnapVideoInfo = new TStorageSnapInfo();
        }
        TStorageSnapInfo m_StorageSnapInfo = GetStorRecordInfo(this.allStreamParser, channel, this.tempStorageSnapVideoInfo);
        if (m_StorageSnapInfo != null) {
            for (int i = 0; i < 7; i++) {
                for (int j = 0; j < 4; j++) {
                    TStorageSnapItemInfo m_StorageSnapItemInfo = GetStorageSnapItem(i, j);
                    m_StorageSnapInfo.m_StorageSnapItem[i][j] = new TStorageSnapItemInfo();
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].starttime = m_StorageSnapItemInfo.starttime;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].endtime = m_StorageSnapItemInfo.endtime;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].bnormal = m_StorageSnapItemInfo.bnormal;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].balarm = m_StorageSnapItemInfo.balarm;
                    m_StorageSnapInfo.m_StorageSnapItem[i][j].bdetech = m_StorageSnapItemInfo.bdetech;
                }
            }
        }
        return m_StorageSnapInfo;
    }

    public int SetStorRecordInfo(int channel, TStorageSnapInfo TempStorageSnapInfo) {
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 4; j++) {
                SetStorageSnapItem(i, j, TempStorageSnapInfo.m_StorageSnapItem[i][j]);
            }
        }
        return SetStorRecordInfo(this.allStreamParser, channel, TempStorageSnapInfo);
    }

    public TStorageSnapItemInfo GetStorageSnapItem(int dayindex, int itemindex) {
        if (this.tempStorageSnapItemInfo == null) {
            this.tempStorageSnapItemInfo = new TStorageSnapItemInfo();
        }
        return GetStorageSnapItem(dayindex, itemindex, this.tempStorageSnapItemInfo);
    }

    public int GetAlarmServerStatus() {
        return GetAlarmServerStatus(this.allStreamParser);
    }

    public int GetAlarmOutStatus() {
        return GetAlarmOutStatus(this.allStreamParser);
    }

    public int GetAlarmInputStatus(ByteBuffer pOutBuffer) {
        return GetAlarmInputStatus(this.allStreamParser, pOutBuffer);
    }

    public int SetAlarmServer(int enable) {
        return SetAlarmServer(this.allStreamParser, enable);
    }

    public int SetAlarmOut(int enable) {
        return SetAlarmOut(this.allStreamParser, enable);
    }

    public int SetAlarmInput(int channel, int enable) {
        return SetAlarmInput(this.allStreamParser, channel, enable);
    }

    public TWifiParmInfo GetDefaultWifi() {
        if (this.tempWifiParmInfo == null) {
            this.tempWifiParmInfo = new TWifiParmInfo();
        }
        return GetDefaultWifi(this.allStreamParser, this.tempWifiParmInfo);
    }

    public int SetDefaultWifi(TWifiParmInfo TempWifiParmInfo) {
        return SetDefaultWifi(this.allStreamParser, TempWifiParmInfo);
    }

    public int GetSearchWifiList() {
        return GetSearchWifiList(this.allStreamParser);
    }

    public TWifiParmInfo GetNextWifi() {
        if (this.tempWifiParmInfo == null) {
            this.tempWifiParmInfo = new TWifiParmInfo();
        }
        return GetNextWifi(this.allStreamParser, this.tempWifiParmInfo);
    }

    public TNetworkParmInfo GetNetworkParmInfo() {
        if (this.tempNetworkParmInfo == null) {
            this.tempNetworkParmInfo = new TNetworkParmInfo();
        }
        return GetNetworkParmInfo(this.allStreamParser, this.tempNetworkParmInfo);
    }

    public int SetNetworkParmInfo(TNetworkParmInfo TempNetworkParmInfo) {
        return SetNetworkParmInfo(this.allStreamParser, TempNetworkParmInfo);
    }

    public TSystermInfo GetSystermInfo() {
        if (this.tempSystermInfo == null) {
            this.tempSystermInfo = new TSystermInfo();
        }
        return GetSystermInfo(this.allStreamParser, this.tempSystermInfo);
    }

    public int SetDefaultConfig() {
        return DefaultConfig(this.allStreamParser);
    }

    public String GetStreamValue(int resolution, int fps, int iframegop, int videoporn) {
        return GetStreamValue(this.allStreamParser, resolution, fps, iframegop, videoporn);
    }

    public int SetAlarmSetInfo(int motionchannel, int AlarmType, TAlarmSetInfo TempAlarmSetInfo) {
        return SetAlarmSetInfo(this.allStreamParser, motionchannel, AlarmType, TempAlarmSetInfo);
    }

    public TAlarmSetInfo GetAlarmSetInfo(int motionchannel, int AlarmType) {
        if (this.tempAlarmSetInfo == null) {
            this.tempAlarmSetInfo = new TAlarmSetInfo();
        }
        return GetAlarmSetInfo(this.allStreamParser, motionchannel, AlarmType, this.tempAlarmSetInfo);
    }

    public int SetNetEMailInfo(TNetEMailInfo TempNetEMailInfo) {
        return SetNetEMailInfo(this.allStreamParser, TempNetEMailInfo);
    }

    public TNetEMailInfo GetNetEMailInfo() {
        if (this.tempNetEMailInfo == null) {
            this.tempNetEMailInfo = new TNetEMailInfo();
        }
        return GetNetEMailInfo(this.allStreamParser, this.tempNetEMailInfo);
    }

    public TSDCardStorageInfo GetSDCardStorageInfo() {
        if (this.tempSDCardStorageInfo == null) {
            this.tempSDCardStorageInfo = new TSDCardStorageInfo();
        }
        return GetSDCardStorageInfo(this.allStreamParser, this.tempSDCardStorageInfo);
    }

    public int SetSDCardStorageInfo(TSDCardStorageInfo TempStorageSnapInfo) {
        return SetSDCardStorageInfo(this.allStreamParser, TempStorageSnapInfo);
    }

    public TSystemTime GetSystemTimeInfo() {
        if (this.tempSystemTime == null) {
            this.tempSystemTime = new TSystemTime();
        }
        return GetSystemTimeInfo(this.allStreamParser, this.tempSystemTime);
    }

    public int SetSystemTimeInfo(TSystemTime TempSystemTime) {
        return SetSystemTimeInfo(this.allStreamParser, TempSystemTime);
    }

    public int ClearAllSDCard() {
        return ClearAllSDCard(this.allStreamParser);
    }

    public int GetAllChannelName() {
        return GetAllChannelName(this.allStreamParser);
    }

    public String GetAOneChannelName(int channel) {
        return GetOneChannelName(channel);
    }

    public TDeviceInfor_SHTL GetNextCamera() {
        if (this.tempTDeviceInfor_fxcam == null) {
            this.tempTDeviceInfor_fxcam = new TDeviceInfor_SHTL();
        }
        return GetNextCamera(this.allStreamParser, this.tempTDeviceInfor_fxcam);
    }

    public int GetCameraListByGroupID(String groupid) {
        return GetCameraListByGroupID(this.allStreamParser, groupid);
    }

    public TPushSyncResult DoPushEnable(String u_name, String u_psw, String u_asid) {
        if (this.tempPushSyncResult == null) {
            this.tempPushSyncResult = new TPushSyncResult();
        }
        return DoPushEnable(this.allStreamParser, u_name, u_psw, u_asid, this.tempPushSyncResult);
    }

    public TPushSyncResult DoPushDisable(String u_name, String u_psw, String u_boxid, String u_asid) {
        if (this.tempPushSyncResult2 == null) {
            this.tempPushSyncResult2 = new TPushSyncResult();
        }
        return DoPushDisable(this.allStreamParser, u_name, u_psw, u_boxid, u_asid, this.tempPushSyncResult2);
    }

    public int OpenAudio() {
        return OpenAudio(this.allStreamParser);
    }

    public int CloseAudio() {
        return CloseAudio(this.allStreamParser);
    }

    public void SetPackageName(String TempPackageName) {
        SetPackageName(this.allStreamParser, TempPackageName);
    }

    public int GetCurDevList(String serverAddress, int serverPort, String username, String pwd, int listType) {
        return GetCurDevList(this.allStreamParser, serverAddress, serverPort, username, pwd, listType);
    }

    public TDeviceInfor_HBGK GetNextStreamDev(int utf8orgbk) {
        if (this.tmepTDeviceInfor_HBGK == null) {
            this.tmepTDeviceInfor_HBGK = new TDeviceInfor_HBGK();
        }
        return GetNextStreamDev(this.allStreamParser, this.tmepTDeviceInfor_HBGK, utf8orgbk);
    }

    public int AddDevToServer(TDeviceInfor_HBGK TempTDeviceInfor_HBGK, String serverAddress, int serverPort, int utf8orgbk) {
        return AddDevToServer(this.allStreamParser, TempTDeviceInfor_HBGK, serverAddress, serverPort, utf8orgbk);
    }

    public TParserurl_HBGK GetDealWithURL(String strurl, int utf8orgbk) {
        if (this.tmepTParserurl_HBGK == null) {
            this.tmepTParserurl_HBGK = new TParserurl_HBGK();
        }
        return GetDealWithURL(this.allStreamParser, strurl, this.tmepTParserurl_HBGK, utf8orgbk);
    }

    public TDeviceInfor_HBGK GetVVGNChannelNum(String strurl, int utf8orgbk) {
        if (this.tmepTDeviceInfor_HBGK == null) {
            this.tmepTDeviceInfor_HBGK = new TDeviceInfor_HBGK();
        }
        return GetVVGNChannelNum(this.allStreamParser, strurl, this.tmepTDeviceInfor_HBGK, utf8orgbk);
    }

    public int GetSupportZeroChannel() {
        return isSupportZeroChannel(this.allStreamParser);
    }

    public int GetVideoQuarity() {
        return GetVideoQuarity(this.allStreamParser);
    }

    public int SetVideoQuarity(int VideoQuarity) {
        return SetVideoQuarity(this.allStreamParser, VideoQuarity);
    }

    public int SetGpsxyData(ByteBuffer pInBufferx, ByteBuffer pInBuffery) {
        return SetGpsxyData(this.allStreamParser, pInBufferx, pInBuffery);
    }

    public void CloseAlarm(boolean bclose) {
        if (bclose) {
            CloseAlarm(this.allStreamParser, 1);
        } else {
            CloseAlarm(this.allStreamParser, 0);
        }
    }

    public TMp4FileInfo GetMp4FileInfo(String Mp4FileName) {
        if (this.tempMp4FileInfo == null) {
            this.tempMp4FileInfo = new TMp4FileInfo();
        }
        return GetMp4FileInfo(this.tempMp4FileInfo, Mp4FileName);
    }

    public int ControlMp4PlaySpeed(int Speed) {
        return ControlMp4PlaySpeed(this.allStreamParser, Speed);
    }

    public int GetNatProxy() {
        return GetNatProxy(this.allStreamParser);
    }

    public int GetNatNetworkStatus() {
        return GetNatNetworkStatus(this.allStreamParser);
    }

    public int PlayBackByTime(Date_Time Starttime, Date_Time Endtime) {
        return PlayBackByTime(this.allStreamParser, Starttime, Endtime);
    }

    public int SendCmdToGetKeyFrame() {
        return SendCmdToGetKeyFrame(this.allStreamParser);
    }
}
