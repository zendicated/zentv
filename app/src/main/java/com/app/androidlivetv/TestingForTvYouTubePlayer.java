package com.app.androidlivetv;



import android.annotation.SuppressLint;
import android.arch.lifecycle.Lifecycle;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import com.google.android.youtube.player.YouTubeBaseActivity;
import com.new_youtube_video_player.FullScreenManager;
import com.new_youtube_video_player.YouTubeDataEndpoint;
import com.new_youtube_video_player.player.AbstractYouTubePlayerListener;
import com.new_youtube_video_player.player.PlayerConstants;
import com.new_youtube_video_player.player.YouTubePlayer;
import com.new_youtube_video_player.player.YouTubePlayerFullScreenListener;
import com.new_youtube_video_player.player.YouTubePlayerView;
import com.new_youtube_video_player.ui.PlayerUIController;
import com.new_youtube_video_player.ui.menu.MenuItem;
import com.util.Constant;
import com.vungle.publisher.EventListener;
import com.vungle.publisher.VunglePub;

import java.util.ArrayList;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

import static com.util.Constant.strVideoAdStatusThreeVid;

/**
 * Created by user1 on 11/6/18.
 */

public class TestingForTvYouTubePlayer extends AppCompatActivity {

    private YouTubePlayerView youTubePlayerView;
    private FullScreenManager fullScreenManager = new FullScreenManager(this);

   // private String[] videoIds = {"naW9U8MiUY0", "LvetJ9U_tVY"};
   private String[] videoIds = {};
    private ArrayList<String> selectedVideoUrl;
    private ArrayList<String> fullGetSelectedVideoUrls = new ArrayList<>();
    private String url;
    int currentPosition = 0;
    private String fullUrl = "";
    Boolean youtube = false;
//    VunglePub vunglePub;
    final String app_id = "5ae0780db7c8051f4dbbe725";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#000000"));
        }

//        vunglePub = VunglePub.getInstance();
//        vunglePub.init(this, app_id);

        setContentView(R.layout.for_testing_youtube_video);

        youTubePlayerView = (YouTubePlayerView)findViewById(R.id.youtube_player_view);


        selectedVideoUrl = getIntent().getStringArrayListExtra("selectedVideoUrl");
        url = getIntent().getStringExtra("url");

        fullUrl = url;
        url = getYoutubeVideoId(url);
        Log.e("TestingForTvYouTube", "url222==" +url);
        Log.e("TestingForTvYouTube", "selectedVideoUrl==" +selectedVideoUrl);
        Log.e("strVideoAdStatusTh", "strVideoAdStat==>>" +
                strVideoAdStatusThreeVid);


        if (selectedVideoUrl.size()!=0){
            videoIds = new String[selectedVideoUrl.size()];

            for (int i=0;i<selectedVideoUrl.size();i++){

                fullGetSelectedVideoUrls.add(selectedVideoUrl.get(i));

                videoIds[i] = getYoutubeVideoId(selectedVideoUrl.get(i));
                if (url.equals(getYoutubeVideoId(selectedVideoUrl.get(i)))){
                    currentPosition = i;
                } else {
                }
            }
        } else {

        }

        Log.e("TestingForTvYouTube", "currentPosition11==" +currentPosition);


        initYouTubePlayerView();
    }

    public static String getYoutubeVideoId(String youtubeUrl) {
        String video_id="";
        if (youtubeUrl != null && youtubeUrl.trim().length() > 0 && youtubeUrl.startsWith("http")) {
            String expression = "^.*((youtu.be"+ "\\/)" + "|(v\\/)|(\\/u\\/w\\/)|(embed\\/)|(watch\\?))\\??v?=?([^#\\&\\?]*).*"; // var regExp = /^.*((youtu.be\/)|(v\/)|(\/u\/\w\/)|(embed\/)|(watch\?))\??v?=?([^#\&\?]*).*/;
            CharSequence input = youtubeUrl;
            Pattern pattern = Pattern.compile(expression,Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(input);
            if (matcher.matches()) {
                String groupIndex1 = matcher.group(7);
                if(groupIndex1!=null && groupIndex1.length()==11)
                    video_id = groupIndex1;
            }
        }
        return video_id;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfiguration) {
        super.onConfigurationChanged(newConfiguration);
        youTubePlayerView.getPlayerUIController().getMenu().dismiss();
    }

    @Override
    public void onBackPressed() {
        if (youTubePlayerView.isFullScreen()){
            youTubePlayerView.exitFullScreen();
        } else{
            super.onBackPressed();
            if (Constant.deviceType.equals("Phone")){
                Intent intentOne = new Intent(TestingForTvYouTubePlayer.this,
                        MainActivity.class);
                startActivity(intentOne);
                finish();
            } else {

                Intent intent = new Intent(TestingForTvYouTubePlayer.this,
                        com.corochann.androidtvapptutorial.ui.MainActivity.class);
                startActivity(intent);
                finish();
            }
        }
    }

    private void initYouTubePlayerView() {
        initPlayerMenu();

        getLifecycle().addObserver(youTubePlayerView);

        youTubePlayerView.initialize(youTubePlayer -> {

            youTubePlayer.addListener(new AbstractYouTubePlayerListener() {
                @Override
                public void onReady() {
                    Log.e("TestingForTvYouTube", "currentPosition121=> " +currentPosition);
                    //loadVideo(youTubePlayer, videoIds[0]);
                    loadVideo(youTubePlayer, videoIds[currentPosition]);
                }

                @Override
                public void onStateChange(int state) {
                    super.onStateChange(state);
                    if (state == PlayerConstants.PlayerState.ENDED){
                        getVideoPlayStatus(youTubePlayer);
//                        if (Constant.strVideoAdStatusThreeVid.equals("0")){
//                            Constant.strVideoAdStatusThreeVid = "1";
//                            getVideoPlayStatus(youTubePlayer);
//                        }else if (Constant.strVideoAdStatusThreeVid.equals("1")){
//                            Constant.strVideoAdStatusThreeVid = "2";
//                            getVideoPlayStatus(youTubePlayer);
//                        }else if (Constant.strVideoAdStatusThreeVid.equals("2")){
//                            Constant.strVideoAdStatusThreeVid = "3";
//                            getVideoPlayStatus(youTubePlayer);
//                        }else if (Constant.strVideoAdStatusThreeVid.equals("3")) {
//                            Constant.strVideoAdStatusThreeVid = "0";
//
////                            if(vunglePub.isAdPlayable()){
////                                Toast.makeText(TestingForTvYouTubePlayer.this, "Video Ad is Available",Toast.LENGTH_LONG).show();
////                            } else{
////
////                                Toast.makeText(TestingForTvYouTubePlayer.this, "Video Ad Not Available",Toast.LENGTH_LONG).show();
////                                runOnUiThread(new Runnable() {
////                                    @Override
////                                    public void run() {
////                                        getVideoPlayStatus(youTubePlayer);
////                                    }
////                                });
////                            }
////
////                            vunglePub.playAd();
////
////                            vunglePub.addEventListeners(new EventListener() {
////                                @Override
////                                public void onAdEnd(boolean b, boolean b1) {
////                                    Log.e("onAdUnavailable", "onAdEnd==> " + b +" ==>> " + b1);
////                                    runOnUiThread(new Runnable() {
////                                        @Override
////                                        public void run() {
////                                            getVideoPlayStatus(youTubePlayer);
////                                        }
////                                    });
////                                }
////
////                                @Override
////                                public void onAdStart() {
////                                    Log.e("onAdUnavailable", " onAdStart==> ");
////                                }
////
////                                @Override
////                                public void onAdUnavailable(String s) {
////                                }
////
////                                @Override
////                                public void onAdPlayableChanged(boolean b) {
////                                    Log.e("onAdUnavailable", " onAdPlayableChanged==> " + b);
////                                }
////                            });
//
//                        }
                    }
                }
            });

            addFullScreenListenerToPlayer(youTubePlayer);
          //  setPlayNextVideoButtonClickListener(youTubePlayer);

        }, true);
    }


    public void getVideoPlayStatus(YouTubePlayer youTubePlayer){

        Log.e("TestingForTvYouTube", "ENDED==");

        currentPosition = currentPosition+1;
        // setPlayNextVideoButtonClickListener(youTubePlayer);

        Log.e("TestingForTvYouTube", "currentPosition333=> " +currentPosition);

        for (int a=0;a<videoIds.length;a++){
            if (a==currentPosition){
                fullUrl = fullGetSelectedVideoUrls.get(a);
            } else {
                // fullUrl = fullGetSelectedVideoUrls.get(a);
            }
        }

        Uri uri = Uri.parse(fullUrl);
        if ("www.youtube.com".equals(uri.getHost())){
            youtube = true;
        }else if("youtu.be".equals(uri.getHost())){
            youtube = true;
        }else if("www.youtu.be".equals(uri.getHost())){
            youtube = true;
        }else if("youtube.com".equals(uri.getHost())){
            youtube = true;
        }

        if (youtube){
            // initYouTubePlayerView();
            setPlayNextVideoButtonClickListener(youTubePlayer);

        } else {
            Intent intent = new Intent(TestingForTvYouTubePlayer.this,
                    TvPlay.class);
            intent.putExtra("url",fullUrl);
            intent.putExtra("selectedVideoUrl", fullGetSelectedVideoUrls);
            intent.putExtra("screen_id","");
            startActivity(intent);
            finish();
        }
    }

    private void setPlayNextVideoButtonClickListener(final YouTubePlayer youTubePlayer) {

        Log.e("currentPosition", "currentPosition=> " +currentPosition);
        if (currentPosition == videoIds.length){
            currentPosition = 0;
        } else {

        }
        //String videoId = videoIds[new Random().nextInt(videoIds.length)];
        String videoId = videoIds[currentPosition];
        Log.e("videoId", "videoId==> " +videoId);
        loadVideo(youTubePlayer, videoId);
        youTubePlayer.play();


    }

    private void initPlayerMenu() {
        youTubePlayerView.getPlayerUIController().showMenuButton(true);

        youTubePlayerView.getPlayerUIController().getMenu().addItem(
                new MenuItem("example",
                        R.drawable.ic_settings_24dp,
                        (view) -> Toast.makeText(this,
                                "item clicked", Toast.LENGTH_SHORT).show())
        );
    }

    private void loadVideo(YouTubePlayer youTubePlayer, String videoId) {
        if(getLifecycle().getCurrentState() == Lifecycle.State.RESUMED){
            youTubePlayer.loadVideo(videoId, 0);
        } else{
            youTubePlayer.cueVideo(videoId, 0);
        }

//        setVideoTitle(youTubePlayerView.getPlayerUIController(), videoId);
    }

    private void addFullScreenListenerToPlayer(final YouTubePlayer youTubePlayer) {
        youTubePlayerView.addFullScreenListener(new YouTubePlayerFullScreenListener() {
            @Override
            public void onYouTubePlayerEnterFullScreen() {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                fullScreenManager.enterFullScreen();

                addCustomActionToPlayer(youTubePlayer);
            }

            @Override
            public void onYouTubePlayerExitFullScreen() {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                fullScreenManager.exitFullScreen();

                removeCustomActionFromPlayer();
            }
        });
    }

    private void addCustomActionToPlayer(final YouTubePlayer youTubePlayer) {
        Drawable customActionIcon = ContextCompat.getDrawable(this,
                R.drawable.ic_pause_36dp);


        youTubePlayerView.getPlayerUIController().setCustomAction1(customActionIcon,
                view -> {
            if(youTubePlayer != null) youTubePlayer.pause();
        });
    }

    private void removeCustomActionFromPlayer() {
        youTubePlayerView.getPlayerUIController().showCustomAction1(false);
    }




    @SuppressLint("CheckResult")
    private void setVideoTitle(PlayerUIController playerUIController, String videoId) {

        Single<String> observable = YouTubeDataEndpoint.getVideoTitleFromYouTubeDataAPIs(videoId);

        observable
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        videoTitle -> playerUIController.setVideoTitle(videoTitle),
                        error -> { Log.e(getClass().getSimpleName(), "Can't retrieve video title, are you connected to the internet?"); }
                );
    }




}
