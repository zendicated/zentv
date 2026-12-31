package com.app.androidlivetv;

import android.content.DialogInterface;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Window;
import android.content.Intent;
import android.view.WindowManager;

import com.util.Constant;

public class SplashActivity extends AppCompatActivity{

	int width, height;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		this.requestWindowFeature(Window.FEATURE_NO_TITLE);
		super.onCreate(savedInstanceState);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
			Window window = getWindow();
			window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
			window.setStatusBarColor(Color.parseColor("#000000"));
		}

		//Log.e("Log",null);

		DisplayMetrics metrics = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(metrics);
		width = metrics.widthPixels;
		height = metrics.heightPixels;
		if (width == 1920 && height == 1080) {
			Constant.deviceType  = "TV";
			//code for big screen (like big tablet or TV)
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
			setContentView(R.layout.tv_splash);
			Thread splashThread = new Thread() {
				@Override
				public void run() {
					try {
						int waited = 0;
						while (waited < 2000) {
							sleep(100);
							waited += 100;
						}
					} catch (InterruptedException e) {
						// do nothing
					} finally {

						Intent i = new Intent(getApplicationContext(),
								com.corochann.androidtvapptutorial.ui.MainActivity.class);
						startActivity(i);
						finish();

					}
				}
			};
			splashThread.start();

		}
		else if(width == 1280 && height == 720) {


			Constant.deviceType  = "TV";
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
			setContentView(R.layout.tv_splash);
			Thread splashThread = new Thread() {
				@Override
				public void run() {
					try {
						int waited = 0;
						while (waited < 2000) {
							sleep(100);
							waited += 100;
						}
					} catch (InterruptedException e) {
						// do nothing
					} finally {


						Intent i = new Intent(getApplicationContext(),
								com.corochann.androidtvapptutorial.ui.MainActivity.class);
						startActivity(i);
						finish();


					}
				}
			};
			splashThread.start();

		}else if(width>1000) {

			AlertDialog.Builder builder = new AlertDialog.Builder(this);
			builder.setMessage("Let's Choose Your Layout: ")
					.setCancelable(false)
					.setPositiveButton("Mobile", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int id) {

							Constant.deviceType  = "Phone";

							setContentView(R.layout.splash);

							Thread splashThread = new Thread() {
								@Override
								public void run() {
									try {
										int waited = 0;
										while (waited < 2000) {
											sleep(100);
											waited += 100;
										}
									} catch (InterruptedException e) {
										// do nothing
									} finally {

											//code for big screen (like big tablet or TV)
											Intent i = new Intent(getApplicationContext()
													,com.loginWithGoogle.MainActivity.class);
											startActivity(i);
											finish();

									}
								}
							};
							splashThread.start();
						}
					})
					.setNegativeButton("TV", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int id) {
							dialog.cancel();
							setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
							setContentView(R.layout.tv_splash);

							Constant.deviceType  = "TV";

							Thread splashThread = new Thread() {
								@Override
								public void run() {
									try {
										int waited = 0;
										while (waited < 2000) {
											sleep(100);
											waited += 100;
										}
									} catch (InterruptedException e) {
										// do nothing
									} finally {
											Intent i = new Intent(getApplicationContext(),
													com.corochann.androidtvapptutorial.ui.
															MainActivity.class);
											startActivity(i);
											finish();
									}
								}
							};
							splashThread.start();
						}
					});
			AlertDialog alert = builder.create();
			alert.show();
		} else {

			Constant.deviceType  = "Phone";

			setContentView(R.layout.splash);
			Thread splashThread = new Thread() {
				@Override
				public void run() {
					try {
						int waited = 0;
						while (waited < 2000) {
							sleep(100);
							waited += 100;
						}
					} catch (InterruptedException e) {
						// do nothing
					} finally {
						    //code for big screen (like big tablet or TV)
							Log.e("LoginWith", "G");
							Intent i = new Intent(getApplicationContext(), com.loginWithGoogle.MainActivity.class);
							startActivity(i);
							finish();
					}
				}
			};
			splashThread.start();
		}

	}
	
}