package com.app.androidlivetv;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentTransaction;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.com.example.item.ItemHome;
import com.google.android.gms.appindexing.AppIndex;
import com.google.android.gms.common.api.GoogleApiClient;
import com.util.Constant;
import com.util.JsonUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by samosys on 7/5/16.
 */

public class tv_dashboard extends Activity {
    public static LayoutInflater inflater = null;
    public static SharedPreferences prefrance;
    public static SharedPreferences.Editor editprefrance;
    public static JSONObject logoutJSON;
    public static JSONObject json;
    public static GridView grid;
    public static myadapter myadap;
    public static ArrayList<String> screen_id = new ArrayList<String>();
    public static ArrayList<String> screenTitle = new ArrayList<String>();
    public static ArrayList<String> screenImage = new ArrayList<String>();
    public static ArrayList<String> screenURL = new ArrayList<>();
    public static Intent screenView;
    //public static PlayListVideoAsyn getListScreen;
    public static String userID;
    // flag for Internet connection status
    public static Boolean isInternetPresent = false;
    static String[] month = {
            "Logout"};
    private static Context mContext;
    int appStatus = 1;
    JSONObject appSendJSONObject;
    TextView usernametext, companynametext;
    // if run on phone, isSinglePane = true
    // if run on tablet, isSinglePane = false
    boolean isSinglePane;
    String userName, companyName;
    SharedPreferences pref;
    String userid;
    /**
     * ATTENTION: This was auto-generated to implement the App Indexing API.
     * See https://g.co/AppIndexing/AndroidStudio for more information.
     */
    private GoogleApiClient client;
    // Connection detector class
    //public static ConnectionDetector cd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tv_dashboard);

        SharedPreferences pref = getSharedPreferences("AppPref", MODE_PRIVATE);
        userid = pref.getString("id", "").toString();


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = tv_dashboard.this.getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#185FAE"));
        }


        //screenView = new Intent(this, ScreenView_tv.class);

        mContext = this;

        usernametext = (TextView) findViewById(R.id.userName);
        companynametext = (TextView) findViewById(R.id.companyName);


        pref = getSharedPreferences("AppPref", MODE_PRIVATE);
        userID = pref.getString("id", "");

        String username = pref.getString("firstname", "") + " " + pref.getString("lastname", "");
        userName = makeFirstCapital(username);
        companyName = makeFirstCapital(pref.getString("company", ""));

/*        if (companyName.equals("Company Not Available")) {
            companynametext.setText("");
            companynametext.setVisibility(View.GONE);
        } else {
            companynametext.setText(companyName);
        }*/
        //usernametext.setText(userName);


        inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View v = findViewById(R.id.phone_container);

        if (v == null) {
            //it's run on tablet
            isSinglePane = false;
            /*
             * MyListFragment and MyDetailFragment have been loaded in XML,
             * no need load.
             */

        } else {
            //it's run on phone
            //Load MyListFragment programmatically
            isSinglePane = true;

            if (savedInstanceState == null) {
                //if's the first time created
                MyListFragment myListFragment = new MyListFragment();
                FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
                fragmentTransaction.add(R.id.phone_container, myListFragment);
                fragmentTransaction.commit();
            }
        }


        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        client = new GoogleApiClient.Builder(this).addApi(AppIndex.API).build();
    }

    @Override
    public void onStart() {
        super.onStart();

    }

    @Override
    public void onStop() {
        super.onStop();

    }

/*
    @Override
    public void onPause() {
        super.onPause();
        //System.out.println("Bye Bye");
        appStatus = 0;
        new sendAppStatus().execute();
    }

    @Override
    public void onResume() {
        super.onResume();
        //System.out.println("Welcome");
        appStatus = 1;
        new sendAppStatus().execute();
    }
*/

    public String makeFirstCapital(String text) {
        Pattern pattern = Pattern.compile("\\b([a-z])([\\w]*)");
        Matcher matcher = pattern.matcher(text);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buffer, matcher.group(1).toUpperCase() + matcher.group(2));
        }
        return matcher.appendTail(buffer).toString();
    }

    public static class MyDetailFragment extends Fragment {


        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {


            // TODO Auto-generated method stub
            View view = inflater.inflate(R.layout.tv_detail_fragment, null);

            return view;
        }

        @Override
        public void onActivityCreated(Bundle savedInstanceState) {
            super.onActivityCreated(savedInstanceState);


            grid = (GridView) getActivity().findViewById(R.id.screen_grid);
            new MyTask().execute(Constant.LATEST_URL);
            // new PlayListVideoAsyn().execute();

            grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

/*                    System.out.println("Screen id =" + screen_id.get(position).toString());
                    screenView.putExtra("title", screenTitle.get(position).toString());
                    screenView.putExtra("screen_id", screen_id.get(position).toString());
                    screenView.putExtra("pos", "0");
                    startActivity(screenView);*/

                    Intent inttv = new Intent(getActivity(), TvPlay.class);
                    inttv.putExtra("url", screenURL.get(position).toString());
                    inttv.putExtra("screen_id", screen_id.get(position).toString());

                   /* if(screenURL.size()>position)
                    {
                        inttv.putExtra("url",screenURL.get(position).toString());
                    }
                    else{
                        inttv.putExtra("surl", "NOT");

                    }*/
                    startActivity(inttv);


                }
            });

        }

    }

    public static class MyListFragment extends Fragment {

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {
            // TODO Auto-generated method stub
            View view = inflater.inflate(R.layout.tv_menu, null);
            return view;
        }

        @Override
        public void onActivityCreated(Bundle savedInstanceState) {
            super.onActivityCreated(savedInstanceState);

            ListView lst = (ListView) getActivity().findViewById(R.id.listMenu);
            myadapter1 myAdapter1 = new myadapter1();
            lst.setAdapter(myAdapter1);
            myAdapter1.notifyDataSetChanged();


            lst.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


//                    switch (position) {
//                        case 0:
//
//  /*                          prefrance = getActivity().getSharedPreferences("AppPref", MODE_PRIVATE);
//                            editprefrance = prefrance.edit();
//
//                            cd = new ConnectionDetector(getActivity());
//                            isInternetPresent = cd.isConnectingToInternet();
//                            if (isInternetPresent) {
//                                logout();
//                            } else {
//                                AlertDialog alertDialog = new AlertDialog.Builder(getActivity()).create();
//
//                                // Setting Dialog Title
//                                alertDialog.setTitle("Internet connection seems to be unavailable");
//
//                                // Setting Dialog Message
//                                alertDialog.setMessage("You don't have internet connection.");
//
//                                // Setting alert dialog icon
//                                alertDialog.setIcon(R.drawable.error);
//
//                                // Setting OK Button
//                                alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
//                                    public void onClick(DialogInterface dialog, int which) {
//                                    }
//                                });
//
//                                // Showing Alert Message
//                                alertDialog.show();
//                            }
//*/
//                            break;
//                    }
                }
            });


        }
    }

    public static class myadapter extends BaseAdapter {
        Context context;

        int libraryListImage[];
        String library_videos_name[];

        public myadapter() {


        }

        @Override
        public int getCount() {
            return screenTitle.size();
        }

        @Override
        public Object getItem(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Holder holder = new Holder();
            final View rowView;

            rowView = inflater.inflate(R.layout.tv_gridview_layout, null);
            holder.imgVideo = (ImageView) rowView.findViewById(R.id.tv_grid_image);
            holder.txtName = (TextView) rowView.findViewById(R.id.tv_grid_text);

            Log.e("getNameDataTesting", "==>> " + Constant.SERVER_IMAGE_UPFOLDER_THUMB +
                    screenImage.get(position).toString());

            Glide.with(mContext)
                    .load(Constant.SERVER_IMAGE_UPFOLDER_THUMB +
                            screenImage.get(position).toString())
                    .into(holder.imgVideo);

            holder.txtName.setText(screenTitle.get(position).toString());

            return rowView;
        }

        public class Holder {
            TextView txtName;
            ImageView imgVideo;
        }


    }

    //////////////////////////////////

   /* public static class PlayListVideoAsyn extends AsyncTask<Void, Void, Void> {


        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            if (screen_id.size() >= 1) {
                screenImage.clear();
                screenTitle.clear();
                screen_id.clear();
            }

        }

        @Override
        protected Void doInBackground(Void... params) {

            UserFunctions usrFuc = new UserFunctions();
*//*            appSendJSONObject =usrFuc.sendAppStatus(id,""+appStatus);*//*
            ServiceHandler sh = new ServiceHandler();
            String url = usrFuc.getScreenList(userID);
            try {
                json = new JSONObject(sh.makeServiceCall(url, ServiceHandler.GET));
            } catch (JSONException ex) {

            }


            try {

                if (json.getString("success") != null) {

                    String res = json.getString("success");
                    String msg = json.getString("msg");

                    if (Integer.parseInt(res) == 1) {


                        try {

                            JSONArray jsonarray = json.getJSONArray("Screen_Detail");
                            for (int i = 0; i < jsonarray.length(); i++) {
                                screen_id.add(jsonarray.getJSONObject(i).getString("screen_id"));
                                screenTitle.add(jsonarray.getJSONObject(i).getString("title"));
                                screenImage.add(jsonarray.getJSONObject(i).getString("image"));
                            }


                        } catch (Exception e) {
                            Log.e("JSON", "There was an error parsing the JSON", e);
                        }

                    }


                    if (Integer.parseInt(res) == 0) {
                       *//* Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();*//*
                        // pDialog.dismiss();

                    }
                }
            } catch (JSONException s) {
                s.printStackTrace();
            }


            return null;
        }

        @Override
        protected void onPostExecute(Void str) {

            myadap = new myadapter();
            grid.setAdapter(myadap);

            grid.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    for (int i = 0; i < grid.getChildCount(); i++) {
                        if (i == position) {
                            LinearLayout layout = (LinearLayout) grid.getChildAt(i);
                            layout.setBackgroundColor(Color.parseColor("#ffffff"));

                        } else {
                            LinearLayout layout = (LinearLayout) grid.getChildAt(i);
                            layout.setBackgroundColor(Color.parseColor("#0073bc"));

                        }

                    }


                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                    for (int i = 0; i < grid.getChildCount(); i++) {

                        LinearLayout layout = (LinearLayout) grid.getChildAt(i);
                        layout.setBackgroundColor(Color.parseColor("#0073bc"));
                    }

                }
            });


        }
    }*/

    public static class myadapter1 extends BaseAdapter {
        Context context;

        int libraryListImage[];
        String library_videos_name[];

        public myadapter1() {

        }

        @Override
        public int getCount() {
            return 1;
        }

        @Override
        public Object getItem(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Holder holder = new Holder();
            final View rowView;

            rowView = inflater.inflate(R.layout.tv_menu_list_item, null);

            return rowView;
        }

        public class Holder {
            TextView txtName;
            ImageView imgVideo;

        }


    }

    /*public static void logout() {
        new logoutTask().execute();


    }*/

   /* public static class logoutTask extends AsyncTask<Void, Void, Void> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Void doInBackground(Void... params) {

            UserFunctions userf = new UserFunctions();

            ServiceHandler sh = new ServiceHandler();


            String url = userf.logout(userID, "TV");
            try {
                logoutJSON = new JSONObject(sh.makeServiceCall(url, ServiceHandler.GET));
            } catch (JSONException ex) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);


            MyApp myapplication = new MyApp();


            try {

                if (logoutJSON != null) {
                    if (logoutJSON.isNull("success")) {

                    } else {
                        if (logoutJSON.getString("success").toString().equals("0")) {
                            Toast.makeText(mContext, "Error in Logout", Toast.LENGTH_LONG).show();
                        } else if (logoutJSON.getString("success").toString().equals("1")) {
                            editprefrance.clear();
                            editprefrance.commit();
                            Intent i = new Intent(mContext, tv_mainActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            mContext.startActivity(i);
                        }

                    }

                } else {
                    Toast.makeText(myapplication.getApplicationContext(), "Network Error", Toast.LENGTH_LONG).show();
                }

            } catch (JSONException s) {
                s.printStackTrace();
            }

        }
    }
*/

    private static class MyTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            if (screen_id.size() >= 1) {
                screenImage.clear();
                screenTitle.clear();
                screen_id.clear();
                screenURL.clear();
            }


        }

        @Override
        protected String doInBackground(String... params) {
            Log.e("HomeFragment", "FirstURL::" + params[0]);
            return JsonUtils.getJSONString(params[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (null == result || result.length() == 0) {


            } else {

                try {
                    JSONObject mainJson = new JSONObject(result);
                    Log.e("This is", "main json:::" + mainJson);
                    JSONArray jsonArray = mainJson.getJSONArray(Constant.LATEST_ARRAY_NAME);
                    JSONObject objJson = null;
                    for (int i = 0; i < jsonArray.length(); i++) {
                        objJson = jsonArray.getJSONObject(i);

                        ItemHome objItem = new ItemHome();

                        screen_id.add(objJson.getInt(Constant.CHANNEL_ID) + "");
                        screenTitle.add(objJson.getString(Constant.LATEST_CHANNEL_NAME));
                        screenImage.add(objJson.getString(Constant.LATEST_CHANNEL_IMAGE));


                        Log.e("ChannelURL3", objJson.getString(Constant.lATETST_CHANNEL_URL));

                        screenURL.add(objJson.getString(Constant.lATETST_CHANNEL_URL));

//                        objItem.setDescription(objJson.getString(Constant.LATEST_CHANNEL_DESCRIPTION));


                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }

            myadap = new myadapter();
            grid.setAdapter(myadap);

            grid.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    for (int i = 0; i < grid.getChildCount(); i++) {
                        if (i == position) {
                            LinearLayout layout = (LinearLayout) grid.getChildAt(i);
                            layout.setBackgroundColor(Color.parseColor("#ffffff"));
                        } else {
                            LinearLayout layout = (LinearLayout) grid.getChildAt(i);
                            layout.setBackgroundColor(Color.parseColor("#0073bc"));
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    for (int i = 0; i < grid.getChildCount(); i++) {
                        LinearLayout layout = (LinearLayout) grid.getChildAt(i);
                        layout.setBackgroundColor(Color.parseColor("#0073bc"));
                    }
                }
            });
        }
    }


   /* class sendAppStatus extends AsyncTask<Void, Void, Void> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Void doInBackground(Void... params) {


            UserFunctions usrFuc = new UserFunctions();
*//*            appSendJSONObject =usrFuc.sendAppStatus(id,""+appStatus);*//*


            ServiceHandler sh = new ServiceHandler();

            UserFunctions userFunction = new UserFunctions();

            String url = usrFuc.sendAppStatus(userid, "" + appStatus);
            try {
                appSendJSONObject = new JSONObject(sh.makeServiceCall(url, ServiceHandler.GET));
            } catch (JSONException ex) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);

            try {

                System.out.print("Send log JSON " + appSendJSONObject.toString());

                if (appSendJSONObject.has("success")) {
                    if (!(appSendJSONObject.isNull("success"))) {

                        if (appSendJSONObject.getString("success").toString().equals("1")) {
                            System.out.println("Sent The app status");
                        } else {
                            ArrayList<String> runningactivities = new ArrayList<String>();

                            ActivityManager activityManager = (ActivityManager) tv_dashboard.this.getBaseContext().getSystemService(Context.ACTIVITY_SERVICE);

                            List<ActivityManager.RunningTaskInfo> services = activityManager.getRunningTasks(Integer.MAX_VALUE);

                            for (int i1 = 0; i1 < services.size(); i1++) {
                                runningactivities.add(0, services.get(i1).topActivity.toString());
                            }

                            if (runningactivities.contains("ComponentInfo{com.app/com.samosys.hhv_android.tv_dashboard}") == true) {

                                AlertDialog alertDialog = new AlertDialog.Builder(tv_dashboard.this).create();

                                // Setting Dialog Title
                                alertDialog.setTitle("Unable to start app");

                                // Setting Dialog Message
                                alertDialog.setMessage(appSendJSONObject.getString("msg").toString());

                                // Setting alert dialog icon
                                alertDialog.setIcon(R.drawable.error);

                                // Setting OK Button
                                alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {

                                        Intent i = new Intent(tv_dashboard.this, tv_mainActivity.class);
                                        startActivity(i);

                                    }
                                });

                                // Showing Alert Message
                                alertDialog.show();
                            }
                        }
                    }
                } else {

                }
            } catch (JSONException s) {
                s.printStackTrace();
            }


        }
    }*/
}