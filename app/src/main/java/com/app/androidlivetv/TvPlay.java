package com.app.androidlivetv;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.adcolony.sdk.AdColony;
import com.adcolony.sdk.AdColonyAdOptions;
import com.adcolony.sdk.AdColonyInterstitial;
import com.adcolony.sdk.AdColonyInterstitialListener;
import com.adcolony.sdk.AdColonyUserMetadata;
import com.adcolony.sdk.AdColonyZone;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.youtube.player.YouTubeBaseActivity;
import com.google.android.youtube.player.YouTubeInitializationResult;
import com.google.android.youtube.player.YouTubePlayer;
import com.google.android.youtube.player.YouTubePlayer.PlayerStyle;
import com.google.android.youtube.player.YouTubePlayerView;
import com.util.Constant;
import com.util.UserData;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TvPlay extends YouTubeBaseActivity implements
        MediaPlayer.OnCompletionListener,
        MediaPlayer.OnErrorListener, MediaPlayer.OnPreparedListener,
        YouTubePlayer.OnInitializedListener {

    private static final int RECOVERY_DIALOG_REQUEST = 1;
    // adcolony
    final private String APP_ID = "app278d55a2a8144de9af";
    final private String ZONE_ID = "vzb184b71d75bc4baba0";
    final private String TAG = "AdColonyDemo";
    String pattern = "https?:\\/\\/(?:[0-9A-Z-]+\\.)?(?:youtu\\.be\\/|youtube\\.com\\S*[^\\w\\-\\s])([\\w\\-]{11})(?=[^\\w\\-]|$)(?![?=&+%\\w]*(?:['\"][^<>]*>|<\\/a>))[?=&+%\\w]*";
    Boolean youtube = false;
    String surl, screen_id;
    ArrayList<String> urlArrayList;
    String posVideo;
    MediaController mController;
    // get the VunglePub instance
//	VunglePub vunglePub;
    String extension = "";
    private VideoView mVideoView;
    private WebView mWebView;
    private String url;
    private ProgressBar load;
    private TextView empty;
    private YouTubePlayerView youTubeView;
    private SurfaceView mSurface;
    private AdColonyInterstitial ad;
    private AdColonyInterstitialListener listener;

    ///
    private AdColonyAdOptions ad_options;
    private ArrayList<String> selectedVideoUrl;

    public static String getYoutubeVideoId(String youtubeUrl) {
        String video_id = "";
        if (youtubeUrl != null && youtubeUrl.trim().length() > 0 && youtubeUrl.startsWith("http")) {
            String expression = "^.*((youtu.be" + "\\/)" + "|(v\\/)|(\\/u\\/w\\/)|(embed\\/)|(watch\\?))\\??v?=?([^#\\&\\?]*).*"; // var regExp = /^.*((youtu.be\/)|(v\/)|(\/u\/\w\/)|(embed\/)|(watch\?))\??v?=?([^#\&\?]*).*/;
            CharSequence input = youtubeUrl;
            Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(input);
            if (matcher.matches()) {
                String groupIndex1 = matcher.group(7);
                if (groupIndex1 != null && groupIndex1.length() == 11)
                    video_id = groupIndex1;
            }
        }
        return video_id;
    }

    public static String extractYTId(String ytUrl) {
        String vId = null;
        Pattern pattern = Pattern.compile(
                "^https?://.*(?:youtu.be/|v/|u/\\w/|embed/|watch?v=)([^#&?]*).*$",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(ytUrl);
        if (matcher.matches()) {
            vId = matcher.group(1);
        }
        return vId;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        //Vitamio.isInitialized(this);
        //Vitamio.isInitialized(getApplicationContext());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#000000"));
        }

        // get your App ID from the app's main page on the Vungle Dashboard after setting up your app
        final String app_id = "5ae0780db7c8051f4dbbe725";

        // initialize the Publisher SDK
//		vunglePub = VunglePub.getInstance();
//		vunglePub.init(this, app_id);

        urlArrayList = getIntent().getStringArrayListExtra("data");
        posVideo = getIntent().getStringExtra("pos");
        selectedVideoUrl = getIntent().getStringArrayListExtra("selectedVideoUrl");
        screen_id = getIntent().getStringExtra("screen_id");
        url = getIntent().getStringExtra("url");
        extension = url.substring(url.lastIndexOf("."));
        Log.e("Extension", extension + "");
        Log.e("URL", url + "");


        if (Constant.strVideoAdStatusThreeVid.equals("0")) {
            Constant.strVideoAdStatusThreeVid = "1";
            getUrlType();
        } else if (Constant.strVideoAdStatusThreeVid.equals("1")) {
            Constant.strVideoAdStatusThreeVid = "2";
            getUrlType();
        } else if (Constant.strVideoAdStatusThreeVid.equals("2")) {
            Constant.strVideoAdStatusThreeVid = "3";
            getUrlType();
        } else if (Constant.strVideoAdStatusThreeVid.equals("3")) {
            Constant.strVideoAdStatusThreeVid = "0";

//			if(vunglePub.isAdPlayable()){
//				Toast.makeText(TvPlay.this, "Video Ad is Available",Toast.LENGTH_LONG).show();
//			} else{
//				Toast.makeText(TvPlay.this, "Video Ad Not Available",Toast.LENGTH_LONG).show();
//				runOnUiThread(new Runnable() {
//					@Override
//					public void run() {
//						getUrlType();
//					}
//				});
//			}
//
//			vunglePub.playAd();
//
//			vunglePub.addEventListeners(new EventListener() {
//				@Override
//				public void onAdEnd(boolean b, boolean b1) {
//					Log.e("onAdUnavailable", "onAdEnd==> " + b +" ==>> " + b1);
//					runOnUiThread(new Runnable() {
//						@Override
//						public void run() {
//							getUrlType();
//						}
//					});
//				}
//
//				@Override
//				public void onAdStart() {
//					Log.e("onAdUnavailable", " onAdStart==> ");
//				}
//
//				@Override
//				public void onAdUnavailable(String s) {
//				}
//
//				@Override
//				public void onAdPlayableChanged(boolean b) {
//					Log.e("onAdUnavailable", " onAdPlayableChanged==> " + b);
//				}
//			});

        } else {
            getUrlType();
        }


        // ADCOLONY ADS CODE
        /**
         * Configure AdColony in your launching Activity's onCreate() method so that cached ads can
         * be available as soon as possible.
         */
        AdColony.configure(this, APP_ID, ZONE_ID);
        /** Optional user metadata sent with the ad options in each request */
        AdColonyUserMetadata metadata = new AdColonyUserMetadata();
		/*AdColonyUserMetadata metadata = new AdColonyUserMetadata()
				.setUserAge( 50 )
				.setUserEducation( AdColonyUserMetadata.USER_MALE )
				.setUserGender( AdColonyUserMetadata.USER_MALE );*/

        /** Ad specific options to be sent with request */

        ad_options = new AdColonyAdOptions()
                .setUserMetadata(metadata);
        try {
            AdColony.requestInterstitial(ZONE_ID, listener);
        } catch (Exception ex) {
            Log.e("Exception:::", ex.getMessage() + "");
        }
        ////////////////////////////

        //getUrlType();


        /**
         * Set up listener for interstitial ad callbacks. You only need to implement the callbacks
         * that you care about. The only required callback is onRequestFilled, as this is the only
         * way to get an ad object.
         */
        listener = new AdColonyInterstitialListener() {
            /** Ad passed back in request filled callback, ad can now be shown */
            @Override
            public void onRequestFilled(AdColonyInterstitial ads) {

                Log.e("OnRequestFilled", "inside");
                ad.show();
				/*ad = ads;
				ad.show();*/
                Log.e("OnRequestFinish", "onRequestFilled");
            }

            /** Ad request was not filled */
            @Override
            public void onRequestNotFilled(AdColonyZone zone) {
                Log.e("onRequestNotFilled", "onRequestNotFilled");
            }

            /** Ad opened, reset UI to reflect state change */
            @Override
            public void onOpened(AdColonyInterstitial ad) {
                Log.e("onOpened", "onOpened");
            }

            /** Request a new ad if ad is expiring */
            @Override
            public void onExpiring(AdColonyInterstitial ad) {
                AdColony.requestInterstitial(ZONE_ID, this);
                Log.e("onExpiring", "onExpiring");
            }
        };

        Log.e("TvPlay==> ", "Url==> " + url);
    }

    public void getUrlType() {

        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.tvplay);

        sendUserStatics();
        mSurface = (SurfaceView) findViewById(R.id.surface);

        Uri uri = Uri.parse(url);
        if ("www.youtube.com".equals(uri.getHost())) {
            youtube = true;
        } else if ("youtu.be".equals(uri.getHost())) {
            youtube = true;
        } else if ("www.youtu.be".equals(uri.getHost())) {
            youtube = true;
        } else if ("youtube.com".equals(uri.getHost())) {
            youtube = true;
        }

        if (extension.equals(".asx")) {
            initWebView();
        } else if (youtube) {

			/*Intent i = new Intent(TvPlay.this, Act_VideoPlayer.class);
			i.putExtra("vid",getYoutubeVideoId(url));
			finish();
			startActivity(i);*/

			/*i.putExtra("pos",posVideo);
			i.putStringArrayListExtra("data", urlArrayList);*/

            Intent i = new Intent(TvPlay.this, TestingForTvYouTubePlayer.class);
            i.putExtra("url", url);
            i.putExtra("selectedVideoUrl", selectedVideoUrl);
            startActivity(i);
            finish();
        } else if (extension.equals(".m3u8")) {
            init();
        } else {
            if (extension.contains("?")) {
                Log.e("Contain", "? Mark");
                String[] ex = extension.split("\\?");
                Log.e("ex[0] ", ex[0].toString() + "");
                if (ex[0].toString().equals(".m3u8")) {
                    init();
                    Log.e("Load ", "VideoView");
                } else {
                    Log.e("Load ", "OtherFormat");
                    Intent i = new Intent(TvPlay.this, OtherFormat.class);
                    i.putExtra("url", url);
					/*i.putExtra("pos",posVideo);
					i.putStringArrayListExtra("data", urlArrayList);*/
                    startActivity(i);
                    finish();
                    //init();
                }
            } else {
                Log.e("Load ", "OtherFormat");
                Intent i = new Intent(TvPlay.this, OtherFormat.class);
                i.putExtra("url", url);
                i.putExtra("selectedVideoUrl", selectedVideoUrl);
                startActivity(i);
                finish();
                //init();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        //TvPlay.this.ad.show();
    }

    public void initWebView() {

        load = (ProgressBar) this.findViewById(R.id.load);
        mVideoView = (VideoView) this.findViewById(R.id.surface_view);
        mWebView = (WebView) this.findViewById(R.id.webview);
        empty = (TextView) this.findViewById(R.id.empty);
        empty.setText("Loading...");

        mVideoView.setVisibility(View.GONE);
        load.setVisibility(View.GONE);
        mWebView.setVisibility(View.VISIBLE);
        mWebView.getSettings().setPluginState(WebSettings.PluginState.ON);
        mWebView.getSettings().setLoadsImagesAutomatically(true);
        mWebView.getSettings().setAppCacheEnabled(true);
        mWebView.getSettings().setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        mWebView.getSettings().setJavaScriptEnabled(true);

        // Prevent scrolling of the webview
        mWebView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        mWebView.setHorizontalScrollBarEnabled(false);
        mWebView.setVerticalScrollBarEnabled(false);
        mWebView.setWebChromeClient(new WebChromeClient());
        mWebView.setWebViewClient(new WebViewClient());
        mWebView.getSettings().setJavaScriptEnabled(true);
        final ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading...");

        mWebView.setWebViewClient(new WebViewClient() {
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                Toast.makeText(TvPlay.this, description, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                pd.show();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pd.dismiss();
                String webUrl = mWebView.getUrl();
            }
        });

        String html = getHTML(url);
        Log.e("Loading", "WebView");
        final String mimeType = "text/html";
        final String encoding = "UTF-8";
        Log.e("HTML", html + "");
        mWebView.loadDataWithBaseURL("", html, mimeType, encoding, "");
    }

    public void initWebViewRTPS() {
        load = (ProgressBar) this.findViewById(R.id.load);
        mVideoView = (VideoView) this.findViewById(R.id.surface_view);
        mWebView = (WebView) this.findViewById(R.id.webview);
        empty = (TextView) this.findViewById(R.id.empty);
        empty.setText("Loading...");

        mVideoView.setVisibility(View.GONE);
        load.setVisibility(View.GONE);
        mWebView.setVisibility(View.VISIBLE);
        mWebView.getSettings().setPluginState(WebSettings.PluginState.ON);
        mWebView.getSettings().setLoadsImagesAutomatically(true);
        mWebView.getSettings().setAppCacheEnabled(true);
        mWebView.getSettings().setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        mWebView.getSettings().setJavaScriptEnabled(true);

        // Prevent scrolling of the webview
        mWebView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        mWebView.setHorizontalScrollBarEnabled(false);
        mWebView.setVerticalScrollBarEnabled(false);
        mWebView.setWebChromeClient(new WebChromeClient());
        mWebView.setWebViewClient(new WebViewClient());
        mWebView.getSettings().setJavaScriptEnabled(true);
        final ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading...");

        mWebView.setWebViewClient(new WebViewClient() {
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                Toast.makeText(TvPlay.this, description, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                pd.show();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pd.dismiss();
                String webUrl = mWebView.getUrl();
            }
        });

        String html = getHTML(url);
        Log.e("Loading", "WebView");
        final String mimeType = "text/html";
        final String encoding = "UTF-8";
        Log.e("HTML", html + "");
        Log.e("VURL", url + "");
        try {

            mWebView.loadUrl(url);

        } catch (Exception ex) {
            Log.e("ErrrVideoLoad", ex.getMessage());
        }
    }

    public String getHTML(String url) {
        String html = "<iframe class=\"youtube-player\" style=\"border: 0; width: 100%; height: 95%; padding:0px; margin:0px\" id=\"ytplayer\" type=\"text/html\" src=\"" + url + "\""
                + "frameborder=\"0\">\n"
                + "</iframe>\n";
        return html;
    }

    public void init() {
        mController = new MediaController(this);
        mController.setVisibility(View.VISIBLE);
        mController.show();
        load = (ProgressBar) this.findViewById(R.id.load);
        empty = (TextView) this.findViewById(R.id.empty);
        mVideoView = (VideoView) this.findViewById(R.id.surface_view);
        mVideoView.setMediaController(mController);
        mController.setAnchorView(mVideoView);
        mVideoView.setOnCompletionListener(this);
        mVideoView.setOnPreparedListener(this);
        mVideoView.setOnErrorListener(this);
        Uri videoUri = Uri.parse(url);
        mVideoView.setVideoURI(videoUri);
        mVideoView.requestFocus();
        mVideoView.setZOrderOnTop(true);
        loading();
    }

    private void loading() {
        load.setVisibility(View.VISIBLE);
        empty.setVisibility(View.GONE);
    }

    private void loadComplete(MediaPlayer arg0) {
        Log.e("ONLINE TV", "loadComplete");
        load.setVisibility(View.GONE);
        // vv.setVisibility(View.VISIBLE);
        empty.setVisibility(View.GONE);
        try {
            mVideoView.start();
        } catch (Exception ex) {
            Log.e("StartException::::", ex.getMessage() + "");
        }

    }

    private void error(String msg) {
        load.setVisibility(View.GONE);
        mVideoView.setVisibility(View.GONE);
        empty.setVisibility(View.VISIBLE);
        if (msg != null)
            empty.setText(msg);
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        // TODO Auto-generated method stub
        Log.d("ONLINE TV", "Prepared");
        loadComplete(mp);
        mController.show(2000);
    }

    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {
        // TODO Auto-generated method stub
        Log.d("ONLINE TV", "Error");
        error("Unable to play this channel.");
        return false;
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        // TODO Auto-generated method stub
        Log.e("ONLINE TV", "Complete");

		/*Intent inttv=new Intent(TvPlay.this,TvPlay.class);
		int vidPosition = Integer.parseInt(posVideo)+1;

		inttv.putExtra("url",urlArrayList.get(vidPosition).toString());
		*//*inttv.putExtra("pos",vidPosition);
		inttv.putStringArrayListExtra("data",urlArrayList);*//*
		startActivity(inttv);*/

    }

    @Override
    public void onInitializationSuccess(YouTubePlayer.Provider provider,
                                        YouTubePlayer player, boolean wasRestored) {
        Log.d("ONLINE_TV", "Complete==>>>   " + "==");
        //player.cueVideo(url);
        if (!wasRestored) {
            // loadVideo() will auto play video
            // Use cueVideo() method, if you don't want to play it automatically
            player.loadVideo(getYoutubeVideoId(url));

            // Hiding player controls
            player.setPlayerStyle(PlayerStyle.DEFAULT);
        }
    }

    @Override
    public void onInitializationFailure(YouTubePlayer.Provider provider, YouTubeInitializationResult youTubeInitializationResult) {
        if (youTubeInitializationResult.isUserRecoverableError()) {
            youTubeInitializationResult.getErrorDialog(this, RECOVERY_DIALOG_REQUEST).show();
        } else {
            String errorMessage = String.format(
                    getString(R.string.error_player), youTubeInitializationResult.toString());
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
        }
    }

    private void sendUserStatics() {
        RequestQueue queue = Volley.newRequestQueue(this);
        //getting the progressbar

        //final ProgressBar progressBar = (ProgressBar) findViewById(R.id.progressBar);

        //making the progressbar visible
        //progressBar.setVisibility(View.VISIBLE);

        //creating a string request to send request to the url
        StringRequest strRequest = new StringRequest(Request.Method.POST,
                Constant.ADD_USER_STATICS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.e("SendUserStatics.>>>", response);
                        //Toast.makeText(getApplicationContext(), response, Toast.LENGTH_SHORT).show();

                        try {
                            JSONObject JSONresponse = new JSONObject(response);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), error.toString(), Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String currentDateandTime = sdf.format(new Date());

                Map<String, String> params = new HashMap<String, String>();
                params.put("user_id", (UserData.getUserID() != null) ? UserData.getUserID() : "0");
                params.put("video_id", screen_id);
                params.put("device_type", Constant.deviceType);
                params.put("device_id", Settings.Secure.getString(TvPlay.this.getContentResolver(),
                        Settings.Secure.ANDROID_ID));
                params.put("date_time", currentDateandTime + "");
                Log.e("params", params.toString());
                return params;
            }
        };

        //queue.add(strRequest);


        Volley.newRequestQueue(getApplicationContext()).add(strRequest);
        Log.e("LOGIN", strRequest.toString());
        strRequest.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 50000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 50000;
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {

            }
        });
    }


}
