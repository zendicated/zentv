package com.app.androidlivetv;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Toast;

import com.util.Constant;

import org.videolan.libvlc.IVLCVout;
import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

/**
 * Created by samosys on 10/8/17.
 */

public class OtherFormat extends AppCompatActivity implements IVLCVout.Callback {
    public final static String TAG = "OtherFormat";
    private String mFilePath;
    private SurfaceView mSurface;
    private SurfaceHolder holder;
    private LibVLC libvlc;
    public static MediaPlayer mMediaPlayer = null;
    private int mVideoWidth;
    private int mVideoHeight;
    Intent intent;
    private static ProgressBar load;
    public static MediaController mController;
    Handler handler ;
    public static SeekBar seekBar1;
    Boolean mDragging;
    int amoungToupdate;


    public static String pos;
    public static ArrayList<String> selectedVideoUrl;

    public static Boolean timerPaused = true;
    public static Timer newTimer;

    ImageView btn_play,btn_next, btn_previous;

    Boolean play = true;
    static Intent inttv;
    int currentPosition = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.otherformat);

        load = (ProgressBar) this.findViewById(R.id.load);
        btn_play = (ImageView) this.findViewById(R.id.btn_play);
        btn_next = (ImageView) this.findViewById(R.id.btn_next);
        btn_previous = (ImageView) this.findViewById(R.id.btn_prev);

        /*pos = getIntent().getStringExtra("pos");
        data = getIntent().getStringArrayListExtra("data");*/

        intent = getIntent();
        load.setVisibility(View.VISIBLE);
        handler = new Handler();

        selectedVideoUrl = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#000000"));
        }


        seekBar1=(SeekBar)findViewById(R.id.seekBar1);
        seekBar1.setFocusable(false);
        seekBar1.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                //int val = (progress * (seekBar.getWidth() - 2 * seekBar.getThumbOffset())) / seekBar.getMax();
                //mMediaPlayer.setPosition(seekBar.getX() + val + seekBar.getThumbOffset() / 2);
                //seekBar1.setProgress((int)seekBar.getX() + val + seekBar.getThumbOffset() / 2);

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

                /*
                mDragging = true;
                if (mInstantSeeking)
                    mAM.setStreamMute(AudioManager.STREAM_MUSIC, true);
                if (mInfoView != null) {
                    mInfoView.setText("");
                    mInfoView.setVisibility(View.VISIBLE);

                }*/

                if (mMediaPlayer.isPlaying()){
                    mMediaPlayer.pause();
                    Log.e("Start",seekBar.getProgress()+"");
                }
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

                mMediaPlayer.setTime(TimeUnit.SECONDS.toMillis(seekBar.getProgress()));
                mMediaPlayer.play();
                //mMediaPlayer.setSpuTrack((int)TimeUnit.SECONDS.toMillis(seekBar.getProgress()));
                Log.e("Seekable",mMediaPlayer.isSeekable()+"");


                //mMediaPlayer.setVideoTrackEnabled(true);
                /*Log.e("Stop",seekBar.getProgress()+"");
                mMediaPlayer.setTime(10*seekBar.getProgress());
                amoungToupdate = 100*seekBar.getProgress();*/

            }
        });


        seekBar1.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {

                return false;
            }
        });

        btn_play.setFocusable(true);

        btn_play.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(play==true){
                    play = false;
                    btn_play.setImageResource(R.drawable.play_icon);
                    if (mMediaPlayer.isPlaying()){
                        mMediaPlayer.pause();
                    } else {
                    }
                }else{
                    play = true;
                    btn_play.setImageResource(R.drawable.pause_icon);
                    mMediaPlayer.play();
                }
            }
        });

        mFilePath = intent.getStringExtra("url");
        selectedVideoUrl = getIntent().getStringArrayListExtra("selectedVideoUrl");
        Log.e(TAG, "Playing: => " + mFilePath +
        "==>> " +selectedVideoUrl);
        mSurface = (SurfaceView) findViewById(R.id.surface);
        holder = mSurface.getHolder();

        if (selectedVideoUrl.size()>0){
            for (int i=0;i<selectedVideoUrl.size();i++){
                if (mFilePath.equals(selectedVideoUrl.get(i))){
                    currentPosition = i;
                } else {
                }
            }
        } else {

        }

        Log.e("currentPosition", "currentPosition==> " +currentPosition);

    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setSize(mVideoWidth, mVideoHeight);
    }

    @Override
    protected void onResume() {
        super.onResume();
        createPlayer(mFilePath);
    }

    @Override
    protected void onPause() {
        super.onPause();
        releasePlayer();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (Constant.deviceType.equals("Phone")){
            Intent intentOne = new Intent(OtherFormat.this,
                    MainActivity.class);
            startActivity(intentOne);
            finish();
        } else {
            Intent intent = new Intent(OtherFormat.this,
                    com.corochann.androidtvapptutorial.ui.MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    /**
     * Used to set size for SurfaceView
     *
     * @param width
     * @param height
     */
    private void setSize(int width, int height) {
        mVideoWidth = width;
        mVideoHeight = height;
        if (mVideoWidth * mVideoHeight <= 1)
            return;

        if (holder == null || mSurface == null)
            return;

        int w = getWindow().getDecorView().getWidth();
        int h = getWindow().getDecorView().getHeight();
        boolean isPortrait = getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
        if (w > h && isPortrait || w < h && !isPortrait) {
            int i = w;
            w = h;
            h = i;
        }

        float videoAR = (float) mVideoWidth / (float) mVideoHeight;
        float screenAR = (float) w / (float) h;

        if (screenAR < videoAR)
            h = (int) (w / videoAR);
        else
            w = (int) (h * videoAR);

        holder.setFixedSize(mVideoWidth, mVideoHeight);
        ViewGroup.LayoutParams lp = mSurface.getLayoutParams();
        lp.width = w;
        lp.height = h;
        mSurface.setLayoutParams(lp);
        mSurface.invalidate();
    }

    /**
     * Creates MediaPlayer and plays video
     *
     * @param media
     */
    private void createPlayer(String media) {
        releasePlayer();
        try {
            if (media.length() > 0) {
                Toast toast = Toast.makeText(this, media, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0,
                        0);
                //toast.show();
            }
            // Create LibVLC
            // TODO: make this more robust, and sync with audio demo
            ArrayList<String> options = new ArrayList<String>();
            //options.add("--subsdec-encoding <encoding>");
            options.add("--aout=opensles");
            options.add("--audio-time-stretch"); // time stretching
            options.add("-vvv"); // verbosity
            libvlc = new LibVLC(this, options);
            holder.setKeepScreenOn(true);
            // Creating media player
            mMediaPlayer = new MediaPlayer(libvlc);
            mMediaPlayer.setEventListener(mPlayerListener);
            mMediaPlayer.setVideoTrackEnabled(true);
            mMediaPlayer.isSeekable();



           /* final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    //Do something after 100ms
                    mMediaPlayer.getPosition();
                    Toast.makeText(OtherFormat.this, "Pos:::"+mMediaPlayer.getPosition(), Toast.LENGTH_LONG).show();

                }
            }, 1000);*/

            // Seting up video output
            final IVLCVout vout = mMediaPlayer.getVLCVout();
            vout.setVideoView(mSurface);
            vout.attachViews();
            vout.addCallback(this);
            Media m = new Media(libvlc, Uri.parse(media));
            mMediaPlayer.setMedia(m);
            mMediaPlayer.play();



            /*seekBar1.setMax(100) ;
            new Timer().scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    Log.e("Position::", mMediaPlayer.getPosition()+"");
                    Log.e("Total::", mMediaPlayer.getLength()+"");
                    seekBar1.setProgress((int)mMediaPlayer.getPosition());
                    mMediaPlayer.play();
                }
            }, 0, 100);//put here time 1000 milliseconds=1 second*/



/*
            final int duration = (int)mMediaPlayer.getLength();
            Log.e("Duration","::"+duration);
            amoungToupdate = duration / 100;
            Timer mTimer = new Timer();
            mTimer.schedule(new TimerTask() {

                @Override
                public void run() {
                    runOnUiThread(new Runnable() {

                        @Override
                        public void run() {
                            if (!(amoungToupdate * seekBar1.getProgress() >= duration)) {
                                int p = seekBar1.getProgress();
                                p += 1;
                                seekBar1.setProgress(p);
                                mMediaPlayer.setPosition(amoungToupdate);
                                Log.e("SeekBarProgress:::", seekBar1.getProgress()+"");
                            }
                        }
                    });
                };
            }, amoungToupdate);
*/




            /*mMediaPlayer.getPosition();
            mMediaPlayer.getLength();*/

            ////////////////////////////////////////////////
           /*  //mController = new MediaController(this);
            mController = (MediaController)findViewById(R.id.mediaController);
            mController.setVisibility(View.VISIBLE);
            mController.setAnchorView(mSurface);
            mController.show(0);*/


            /*mController = new MediaController(this);
            mController.setAnchorView(mSurface);
            handler.post(new Runnable() {

                public void run() {
                    mController.show();
                }
            });*/


        } catch (Exception e) {

            Log.e("Err", e.getMessage()+"");

            Toast.makeText(this, "Error in creating player!"+e.getMessage(), Toast
                    .LENGTH_LONG).show();
        }
    }

    private void releasePlayer() {
        if (libvlc == null)
            return;
        mMediaPlayer.stop();
        final IVLCVout vout = mMediaPlayer.getVLCVout();
        vout.removeCallback(this);
        vout.detachViews();
        holder = null;
        libvlc.release();
        libvlc = null;
        mVideoWidth = 0;
        mVideoHeight = 0;

    }

    /**
     * Registering callbacks
     */

    private MediaPlayer.EventListener mPlayerListener = new MyPlayerListener(this);

    @Override
    public void onNewLayout(IVLCVout vout, int width, int height, int visibleWidth, int visibleHeight, int sarNum, int sarDen) {
        if (width * height == 0)
            return;
        // store video size
        mVideoWidth = width;
        mVideoHeight = height;
        setSize(mVideoWidth, mVideoHeight);
    }

    @Override
    public void onSurfacesCreated(IVLCVout vout) {


    }

    @Override
    public void onSurfacesDestroyed(IVLCVout vout) {

    }

    @Override
    public void onHardwareAccelerationError(IVLCVout vlcVout) {
        Log.e(TAG, "Error with hardware acceleration");
        this.releasePlayer();
        Toast.makeText(this, "Error with hardware acceleration", Toast.LENGTH_LONG).show();
    }

    private  class MyPlayerListener implements MediaPlayer.EventListener {
        private WeakReference<OtherFormat> mOwner;
        int totalLenght = 999999;
        public MyPlayerListener(OtherFormat owner) {
            mOwner = new WeakReference<OtherFormat>(owner);
        }

        @Override
        public void onEvent(MediaPlayer.Event event) {
            OtherFormat player = mOwner.get();

            newTimer = new Timer();
            Log.e("OnEvent","Handle");
            switch (event.type) {
                case MediaPlayer.Event.EndReached:
                    Log.d(TAG, "MediaPlayerEndReached");
                    player.releasePlayer();

                    currentPosition = currentPosition+1;


                    for (int a=0;a<selectedVideoUrl.size();a++){
                        if (a==currentPosition){
                            mFilePath = selectedVideoUrl.get(a);
                        } else {
                            mFilePath = selectedVideoUrl.get(a);
                        }
                    }

                    Intent intent = new Intent(OtherFormat.this,
                            TvPlay.class);
                    intent.putExtra("url",mFilePath);
                    intent.putExtra("selectedVideoUrl", selectedVideoUrl);
                    intent.putExtra("screen_id","");
                    startActivity(intent);
                    finish();


                    //newTimer.cancel();
                    //timerPaused = true;

                   /* inttv =new Intent(OtherFormat.this,TvPlay.class);
                    int vidPosition = Integer.parseInt(pos)+1;
                    inttv.putExtra("url",data.get(vidPosition).toString());
                    *//*inttv.putExtra("pos",vidPosition);
                    inttv.putStringArrayListExtra("data",data);*//*
                    startActivity(inttv);
                    finish();*/


                    break;
                case MediaPlayer.Event.Playing:

                    //timerPaused = false;

                    load.setVisibility(View.GONE);
                    timerPaused = false;

                    if(totalLenght==999999)
                    {
                        Log.d(TAG, "Playing:"+timerPaused);
                        totalLenght = (int)mMediaPlayer.getLength();
                        int TotalMinute = (int)TimeUnit.MILLISECONDS.toMinutes(totalLenght);
                        int TotalSeconds = (int)TimeUnit.MILLISECONDS.toSeconds(totalLenght);

                        Log.e("TotalMinute", TotalMinute+"");
                        Log.e("TotalSeconds", TotalSeconds+"");


                        seekBar1.setMax(TotalSeconds) ;
                        newTimer.scheduleAtFixedRate(new TimerTask() {
                            @Override
                            public void run() {

                                if(timerPaused==false)
                                {
                                    Log.e("Position::", mMediaPlayer.getPosition()+"");
                                    Log.e("Total::", mMediaPlayer.getLength()+"");
                                    seekBar1.setProgress(seekBar1.getProgress()+1);
                                    Log.e("Increase","Value");
                                    //mMediaPlayer.play();
                                }



                            }
                        }, 0, 1000);//put here time 1000 milliseconds=1 second*/
                    }

                    break;
                case MediaPlayer.Event.Paused:
                    timerPaused = true;
                case MediaPlayer.Event.Buffering:
                    //load.setVisibility(View.VISIBLE);
                    //timerPaused = true;
                    float percent = event.getBuffering(); /* from 0.0f to 100f */
                    Log.e("Percent><><",""+percent);
                   break;
                case MediaPlayer.Event.Stopped:
                    timerPaused = true;
                    default:
                    break;
            }
        }
    }



  /*  public void startPlayProgressUpdater(final MediaPlayer mp) {

        //seekBar.setProgress(mp.getCurrentPosition());

        if (mp.isPlaying()) {





        } else {

            mp.pause();


        }

    }*/
}
